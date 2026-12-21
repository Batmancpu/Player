package com.mangoloads.player.ui.player

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Rect
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mangoloads.player.ui.privacy.PreviewEvidence
import com.mangoloads.player.ui.privacy.PreviewPhase
import com.mangoloads.player.ui.privacy.PreviewIncident
import com.mangoloads.player.R
import com.mangoloads.player.ui.cinema.cinemaGlass
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalLiquidGlassEnabled
import com.mangoloads.player.ui.glass.glassJelly
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import com.mangoloads.player.ui.library.KinoCheckTrailer
import com.mangoloads.player.ui.library.KinoCheckTrailerCatalogue
import com.mangoloads.player.ui.library.OnlineTrailerTitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import org.json.JSONObject

// The WebView checks both the CSS viewport and the native visible-area ratio.
internal fun youtubePreviewCanAutoplay(width: Int, height: Int, visibleWidth: Int, visibleHeight: Int): Boolean {
    if (width < 200 || height < 200 || visibleWidth !in 1..width || visibleHeight !in 1..height) return false
    return visibleWidth.toLong() * visibleHeight * 2L > width.toLong() * height
}

@Composable
internal fun rememberOnlineTrailer(imdbId: String?, series: Boolean, eligible: Boolean): KinoCheckTrailer? {
    val context = LocalContext.current.applicationContext
    LaunchedEffect(context) { PreviewEvidence.initialize(context) }
    val protection by PreviewEvidence.state.collectAsState()
    val permitted = protection.ready && (!protection.suspended || protection.retry)
    var trailer by remember(imdbId, series, eligible, permitted) { mutableStateOf<KinoCheckTrailer?>(null) }
    LaunchedEffect(imdbId, series, eligible, permitted) {
        if (!eligible || !permitted || imdbId == null) return@LaunchedEffect
        delay(800L)
        trailer = KinoCheckTrailerCatalogue.find(OnlineTrailerTitle(imdbId, series))
    }
    return trailer
}

@Composable
internal fun TrailerSoundControl(muted: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, sampleBackdrop: Boolean = true) {
    val backdrop = LocalAppBackdrop.current
    val label = stringResource(if (muted) R.string.player_trailer_unmute else R.string.player_trailer_mute)
    // A local hero can be inside the catalogue backdrop recording. Never sample
    // that recording from a child of itself; use a bounded contrasting circle.
    val material = if (sampleBackdrop) Modifier.cinemaGlass(backdrop, LocalLiquidGlassEnabled.current, CircleShape)
        else Modifier.background(Color.Black.copy(alpha = .36f), CircleShape)
    IconButton(onClick, modifier.size(48.dp).glassJelly().then(material)) {
        PlayerGlyphIcon(if (muted) PlayerGlyph.TRAILER_MUTED else PlayerGlyph.TRAILER_SOUND,
            label, tint = Color.White, size = 21.dp)
    }
}

private val OnlineTrailerViewportHeight = 200.dp
private val OnlineTrailerAttributionHeight = 48.dp
private val OnlineTrailerGap = 3.dp

/** A refused upload stays refused. Only a different provider-supplied public upload may be tried. */
internal fun canTryDifferentOfficialUpload(providerCode: Int?): Boolean =
    providerCode == 100 || providerCode == 101 || providerCode == 150

private const val TrailerRecoveryDelayMs = 1_500L
private const val TrailerStartupBudgetMs = 4_000L
internal fun onlineTrailerBufferExpired(started: Boolean, status: Int, quietMs: Long): Boolean =
    started && status == 3 && quietMs >= 9_000L

internal fun onlineTrailerShouldRetryBuffer(previousRecovery: Boolean, foreground: Boolean, connected: Boolean): Boolean =
    !previousRecovery && foreground && connected

internal val OnlineTrailerSlotHeight = OnlineTrailerViewportHeight + OnlineTrailerGap + OnlineTrailerAttributionHeight

/** The player gets its own unobscured area. Poster effects never sample or cover YouTube. */
@Composable
internal fun OnlineTrailerPanel(trailer: KinoCheckTrailer, modifier: Modifier = Modifier) {
    val ids = remember(trailer) { trailer.orderedIds.filter(Regex("[A-Za-z0-9_-]{11}")::matches).distinct().take(3) }
    if (ids.isEmpty()) return
    var attempt by remember(trailer) { mutableIntStateOf(0) }
    val activeId = ids[attempt]
    val foreground = rememberTrailerHeroForeground()
    val context = LocalContext.current.applicationContext
    LaunchedEffect(context) { PreviewEvidence.initialize(context) }
    var coolingDown by remember(trailer) { mutableStateOf(false) }
    var recoveryUsed by remember(trailer) { mutableStateOf(false) }
    var hosted by remember(trailer) { mutableStateOf<OfficialTrailerWebView?>(null) }
    var unavailable by remember(trailer) { mutableStateOf(false) }
    var muted by remember(trailer) { mutableStateOf(true) }
    var lease by remember(activeId) { mutableStateOf<Long?>(null) }
    var terminalIncident by remember(activeId) { mutableStateOf<PreviewIncident?>(null) }
    LaunchedEffect(activeId, foreground, unavailable, coolingDown) {
        if (!foreground || unavailable || coolingDown) return@LaunchedEffect
        val coordinator = PreviewCoordinator.shared
        val reservation = coordinator.reserveOnline() ?: run { unavailable = true; return@LaunchedEffect }
        var owner: PreviewLease? = null
        var granted: Long? = null
        try {
            coordinator.owner.first { it == null }
            owner = coordinator.acquire(PreviewOwnerKey("", "online", activeId))
            if (owner == null) { unavailable = true; return@LaunchedEffect }
            coordinator.present(owner, PreviewPresentation.Preparing)
            granted = PreviewEvidence.arm() ?: run { unavailable = true; return@LaunchedEffect }
            lease = granted
            awaitCancellation()
        } finally {
            lease = null
            granted?.let { PreviewEvidence.release(it, terminalIncident) }
            owner?.let(coordinator::release)
            coordinator.releaseOnline(reservation)
        }
    }
    val view = hosted?.takeIf { it.videoId == activeId && !it.released }
    LaunchedEffect(coolingDown, foreground, activeId) {
        if (!coolingDown || !foreground) return@LaunchedEffect
        // The prior WebView is already disposed. No hidden web playback, network
        // polling, or background queue while the poster is visible.
        delay(TrailerRecoveryDelayMs)
        val validated = try {
            context.getSystemService(ConnectivityManager::class.java)?.let { manager ->
                manager.activeNetwork?.let(manager::getNetworkCapabilities)
                    ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } == true
        } catch (_: SecurityException) { false }
        if (onlineTrailerShouldRetryBuffer(recoveryUsed, foreground, validated)) {
            recoveryUsed = true
            muted = true
            coolingDown = false
        } else unavailable = true
    }
    LaunchedEffect(view, foreground) {
        if (view == null) return@LaunchedEffect
        lease?.let { PreviewEvidence.phase(it, PreviewPhase.ATTACHED) }
        var requestAt = 0L
        var started = false
        var lastMovingAt = 0L
        var markedHealthy = false
        if (!foreground) { view.pauseAndMute(); return@LaunchedEffect }
        while (isActive && !unavailable && !view.released) {
            val now = SystemClock.elapsedRealtime()
            if (!view.eligible()) {
                if (requestAt != 0L) {
                    view.pauseAndMute()
                    muted = true
                    requestAt = 0L
                    started = false
                }
            } else {
                if (requestAt == 0L) {
                    requestAt = now
                    lastMovingAt = now
                }
                when (view.status) {
                    -5 -> {
                        terminalIncident = PreviewIncident.PROVIDER_REJECTED
                        lease?.let { PreviewEvidence.phase(it, PreviewPhase.PROVIDER_DENIED) }
                        // A listing match is not a grant to embed a particular upload.
                        if (canTryDifferentOfficialUpload(view.rejection) && attempt < ids.lastIndex) {
                            if (com.mangoloads.player.BuildConfig.DEBUG) {
                                android.util.Log.i("CinemaUiTest", "Official trailer advancing to candidate ${attempt + 2}/${ids.size}")
                            }
                            muted = true
                            terminalIncident = null
                            attempt++
                            return@LaunchedEffect
                        }
                        unavailable = true
                    }
                    1 -> {
                        if (view.moving) {
                            started = true
                            lastMovingAt = now
                        }
                    }
                    2, 0 -> {
                        // Keep the native controls available on return after an explicit
                        // pause or a natural finish; this is not a stalled startup.
                        if (view.preservesProviderStop) started = true
                        lastMovingAt = now
                    }
                }
                if (!markedHealthy && view.moving && now - requestAt >= 10_000L) {
                    lease?.let { PreviewEvidence.progress(it, true) }
                    markedHealthy = true
                }
                if (!started && now - requestAt >= TrailerStartupBudgetMs) {
                    if (com.mangoloads.player.BuildConfig.DEBUG) {
                        android.util.Log.i("CinemaUiTest", "Official trailer startup timed out at candidate ${attempt + 1}/${ids.size}, stage=${view.startupStage}")
                    }
                    terminalIncident = PreviewIncident.TIMEOUT
                    lease?.let { PreviewEvidence.phase(it, PreviewPhase.START_TIMEOUT) }
                    unavailable = true
                }
                if (started && !view.preservesProviderStop && view.status != 2 && view.status != 0 &&
                    now - lastMovingAt >= 1_200L) {
                    view.pauseAndMute()
                    muted = true
                    if (recoveryUsed) unavailable = true else coolingDown = true
                    return@LaunchedEffect
                }
                if (!unavailable) view.step(lease) { muted = it }
            }
            delay(350L)
        }
    }
    if (unavailable || coolingDown || !foreground || lease == null) return
    val playbackEvidence = if (com.mangoloads.player.BuildConfig.DEBUG && view?.status == 1) Modifier.semantics {
        testTagsAsResourceId = true
        testTag = "online-trailer-playing"
    } else Modifier
    Column(modifier.then(playbackEvidence), verticalArrangement = Arrangement.spacedBy(OnlineTrailerGap)) {
        key(activeId) {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(OnlineTrailerViewportHeight),
                factory = { context ->
                    FrameLayout(context).apply {
                        val host = try {
                            OfficialTrailerWebView(context, activeId) { failedHost, didCrash ->
                                if (hosted === failedHost) {
                                    val incident = if (didCrash) PreviewIncident.RENDERER_GONE else PreviewIncident.RENDERER_RECLAIMED
                                    lease?.let { PreviewEvidence.release(it, incident) }
                                    unavailable = true
                                }
                            }
                        } catch (_: RuntimeException) {
                            unavailable = true
                            null
                        }
                        if (host != null) {
                            addView(host, FrameLayout.LayoutParams(-1, -1))
                            hosted = host
                            try {
                                host.prepare()
                            } catch (_: RuntimeException) {
                                host.release()
                                unavailable = true
                            }
                        }
                    }
                },
                onRelease = { container ->
                    val released = container.getChildAt(0) as? OfficialTrailerWebView
                    released?.release()
                    if (hosted === released || hosted?.released == true) hosted = null
                },
            )
        }
        Row(Modifier.fillMaxWidth().height(OnlineTrailerAttributionHeight),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.player_trailer_youtube_credit), Modifier.weight(1f), color = Color.White,
                style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val links = androidx.compose.ui.platform.LocalUriHandler.current
            androidx.compose.material3.TextButton(onClick = { links.openUri("https://kinocheck.com/") }) { Text("KinoCheck") }
            if (view != null && view.status in 0..3) TrailerSoundControl(muted, {
                view.changeMuted(!muted)
            })
        }
    }
}

@Suppress("SetJavaScriptEnabled")
private class OfficialTrailerWebView(
    context: android.content.Context, val videoId: String, val failed: (OfficialTrailerWebView, Boolean) -> Unit,
) : WebView(context) {
    private val bounds = Rect()
    private var acknowledged = false
    private var pollSequence = 0L
    private var pendingPollAt = 0L
    var startupStage = "wrapper-not-ready"
        private set
    var rejection: Int? = null
        private set
    var released: Boolean = false
        private set
    var preservesProviderStop = false
        private set
    private var lastSampleMs: Long? = null
    private var lastSampleAt = 0L
    private var advancingSamples = 0
    private var advancedMs = 0L
    var moving = false
        private set
    var status: Int by mutableStateOf(-1)
        private set

    init {
        settings.javaScriptEnabled = true // Bundled wrapper and the official IFrame, no native bridge.
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        setBackgroundColor(android.graphics.Color.BLACK)
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                val safeLink = request.url.scheme == "https" &&
                    request.url.host in setOf("www.youtube.com", "m.youtube.com", "youtu.be")
                if (request.hasGesture() && safeLink) {
                    pauseAndMute()
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                    } catch (_: ActivityNotFoundException) {
                        // Stay in the app; the official inline player remains available.
                    }
                }
                return true // Never replace the bundled top-level HTML.
            }
            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                // Invalidate synchronously. No further JS or focus operations may touch this renderer.
                release()
                failed(this@OfficialTrailerWebView, detail.didCrash())
                return true
            }
        }
    }

    fun prepare() {
        check(Regex("[A-Za-z0-9_-]{11}").matches(videoId))
        val origin = "https://${context.packageName}"
        // App ID origin supplies the documented Referer for an APK distributed outside Play.
        loadDataWithBaseURL("$origin/", html(origin, videoId), "text/html", "UTF-8", null)
    }

    fun eligible(): Boolean = !released && isAttachedToWindow && isShown && windowVisibility == View.VISIBLE &&
        hasWindowFocus() && getGlobalVisibleRect(bounds) &&
        width / resources.displayMetrics.density >= 200f && height / resources.displayMetrics.density >= 200f &&
        youtubePreviewCanAutoplay(width, height, bounds.width(), bounds.height())

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (!hasWindowFocus && acknowledged) pauseAndMute()
    }

    fun step(currentLease: Long?, onMuted: (Boolean) -> Unit) {
        if (!eligible()) return
        val now = SystemClock.elapsedRealtime()
        if (pendingPollAt != 0L && now - pendingPollAt < 900L) return
        // Expire a lost callback before issuing another request. Late replies carry an obsolete sequence.
        val sequence = ++pollSequence
        pendingPollAt = now
        evaluateJavascript("window.brrEnsureVisible ? window.brrEnsureVisible(1) : false") { ack ->
            if (released || sequence != pollSequence) return@evaluateJavascript
            acknowledged = ack == "true"
            evaluateJavascript("window.brrSample ? window.brrSample() : null") { value ->
                if (released || sequence != pollSequence) return@evaluateJavascript
                pendingPollAt = 0L
                val sample = try { JSONObject(value ?: "") } catch (_: org.json.JSONException) {
                    return@evaluateJavascript
                }
                if (sample.optInt("v", 0) != 1) return@evaluateJavascript
                val number = sample.optInt("status", -200)
                val time = sample.optLong("ms", -1L)
                val sampleAt = SystemClock.elapsedRealtime()
                val prior = lastSampleMs
                val elapsed = sampleAt - lastSampleAt
                if (number / 10 == 1 && time >= 0 && prior != null &&
                    time > prior && time - prior <= elapsed * 2 + 100) {
                    advancingSamples++
                    advancedMs += time - prior
                    moving = advancingSamples >= 2 && advancedMs >= 100
                } else if (number / 10 != 1 || time < 0 || prior == null ||
                    time < prior || time - prior > elapsed * 2 + 100) {
                    advancingSamples = 0
                    advancedMs = 0
                    moving = false
                } else if (time == prior) {
                    moving = false
                }
                lastSampleMs = time.takeIf { it >= 0 }
                lastSampleAt = sampleAt
                // Report only generic startup phases for debug verification; no URLs or IDs.
                startupStage = when (number) {
                    -200 -> "wrapper-not-ready"
                    -201 -> "awaiting-provider-ready"
                    else -> if (number <= -999) "provider-declined" else "player-ready-state-${number / 10}"
                }
                if (number != -200 && number != -201) {
                    if (number <= -999) {
                        // Provider code only, never browsing data, URLs or movie identities.
                        val code = -1000 - number
                        if (rejection != code && com.mangoloads.player.BuildConfig.DEBUG) {
                            android.util.Log.i("CinemaUiTest", "Official trailer provider result=$code")
                        }
                        rejection = code
                        status = -5
                        return@evaluateJavascript
                    }
                    // The low digit carries mute and deliberate-stop state independently
                    // from the signed IFrame state in the tens position.
                    val flags = kotlin.math.abs(number % 10)
                    preservesProviderStop = flags == 3 || flags == 4
                    status = number / 10
                    val phase = when {
                        moving -> PreviewPhase.CLOCK_MOVING
                        status == 3 -> PreviewPhase.BUFFERING
                        status == 2 -> PreviewPhase.PAUSED
                        status == 0 -> PreviewPhase.ENDED
                        status == 5 -> PreviewPhase.CUED
                        status == 1 -> PreviewPhase.PROVIDER_READY
                        else -> if (acknowledged) PreviewPhase.WRAPPER_ACK else null
                    }
                    phase?.let { current -> currentLease?.let { PreviewEvidence.phase(it, current) } }
                    onMuted(flags != 2 && flags != 4)
                }
            }
        }
    }

    fun changeMuted(muted: Boolean) {
        if (eligible()) evaluateJavascript("window.brrSound && window.brrSound(${if (muted) 0 else 1})", null)
    }

    fun pauseAndMute() {
        if (released) return
        acknowledged = false
        moving = false
        lastSampleMs = null
        advancingSamples = 0
        advancedMs = 0
        pollSequence++
        pendingPollAt = 0L
        evaluateJavascript("window.brrPause && window.brrPause()", null)
    }

    fun release() {
        if (released) return
        released = true
        pollSequence++
        pendingPollAt = 0L
        (parent as? android.view.ViewGroup)?.removeView(this)
        destroy()
    }

    private fun html(origin: String, id: String) = """
        <!doctype html><html><head>
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>html,body,iframe{width:100%;height:100%;margin:0;border:0;display:block;background:#000}</style>
        </head><body>
        <iframe id="trailer" title="YouTube trailer" allow="autoplay; encrypted-media; fullscreen"
          src="https://www.youtube.com/embed/$id?enablejsapi=1&amp;origin=$origin&amp;autoplay=0&amp;playsinline=1&amp;controls=1"></iframe>
        <script>
        let player, ready = false, visibleRequest = false, failed = false, started = false, errorCode = 0;
        let initialCueTimer = 0, preserveProviderStop = false;
        function requestPlay(allowUncued = false) {
          if (!ready || !visibleRequest || started || failed || preserveProviderStop) return;
          // onReady can precede the initial cue. Wait briefly for the actual
          // cued state so the later cue cannot swallow an early play request.
          if (!allowUncued && player.getPlayerState() === -1) {
            if (!initialCueTimer) initialCueTimer = setTimeout(() => {
              initialCueTimer = 0; requestPlay(true);
            }, 1500);
            return;
          }
          clearTimeout(initialCueTimer);
          initialCueTimer = 0;
          started = true; player.mute(); player.playVideo();
        }
        function onYouTubeIframeAPIReady() {
          player = new YT.Player('trailer', {events: {
            onReady: (event) => { player = event.target; ready = true; player.mute(); requestPlay(); },
            onStateChange: (event) => {
              if (event.data === 1 && visibleRequest) {
                // The user can still explicitly resume with the native controls.
                preserveProviderStop = false; started = true;
              }
              if (event.data === 5) requestPlay();
            },
            onError: (event) => { errorCode = Number(event.data) || 0; failed = true; },
            onAutoplayBlocked: () => { errorCode = -1; failed = true; }
          }});
        }
        window.brrEnsureVisible = (lease) => {
          if (lease !== 1 || failed) return false;
          visibleRequest = true; requestPlay(); return true;
        };
        window.brrInitialPlay = () => window.brrEnsureVisible(1);
        window.brrPause = () => {
          if (visibleRequest && ready && started) {
            const state = player.getPlayerState();
            preserveProviderStop = state === 2 || state === 0;
          }
          visibleRequest = false; started = false;
          clearTimeout(initialCueTimer); initialCueTimer = 0;
          if (ready) { player.mute(); player.pauseVideo(); }
        };
        window.brrSound = (sound) => {
          if (ready && visibleRequest) { if (sound) player.unMute(); else player.mute(); }
        };
        window.brrStatus = () => {
          if (failed) return -1000 - errorCode;
          if (!ready) return -201;
          let state = player.getPlayerState();
          if (state === 1 && !(player.getCurrentTime() > .03)) state = 3;
          const flag = (player.isMuted() ? 1 : 2) + (preserveProviderStop ? 2 : 0);
          return state < 0 ? state * 10 - flag : state * 10 + flag;
        };
        window.brrSample = () => {
          const status = window.brrStatus();
          const time = ready && !failed ? Number(player.getCurrentTime()) : -1;
          return {v: 1, status, ms: Number.isFinite(time) && time >= 0 ? Math.floor(time * 1000) : -1};
        };
        </script><script src="https://www.youtube.com/iframe_api"></script></body></html>
    """.trimIndent()
}
