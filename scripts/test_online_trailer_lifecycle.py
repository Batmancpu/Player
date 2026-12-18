"""Execute the production IFrame wrapper with a deterministic fake player.

This is a lifecycle regression test, not live YouTube or Android WebView evidence.
"""
from pathlib import Path
import re
import shutil
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[1]
PANEL = ROOT / "app/src/main/java/com/mangoloads/player/ui/player/OnlineTrailerPanel.kt"
HARNESS = r"""
const assert = require('node:assert/strict');
const vm = require('node:vm');
const source = require('node:fs').readFileSync(0, 'utf8');

function launch(initialState = 5) {
  let state = initialState, muted = false, plays = 0, time = 0, events;
  const timers = new Map();
  let nextTimer = 0;
  const player = {
    getPlayerState: () => state,
    getCurrentTime: () => time,
    isMuted: () => muted,
    mute: () => { muted = true; },
    unMute: () => { muted = false; },
    pauseVideo: () => { if (state === 1 || state === 3) state = 2; },
    playVideo: () => { ++plays; state = 1; time = 0.5; },
  };
  const window = {};
  const stateChange = value => { state = value; events.onStateChange({data: value}); };
  const ctx = {
    window,
    setTimeout: run => { timers.set(++nextTimer, run); return nextTimer; },
    clearTimeout: id => { timers.delete(id); },
    YT: {Player: function (_, callbacks) { events = callbacks.events; return player; }},
  };
  vm.runInNewContext(source, ctx);
  ctx.onYouTubeIframeAPIReady();
  events.onReady({target: player});
  return {window, stateChange, plays: () => plays, muted: () => muted, timers, events};
}

// A native poll before the wrapper exists must leave intent unconsumed.
{
  const h = launch();
  assert.equal(h.window.brrEnsureVisible(0), false);
  assert.equal(h.plays(), 0);
  assert.equal(h.window.brrEnsureVisible(1), true);
  assert.equal(h.window.brrEnsureVisible(1), true); // Lost ACK, repeated poll.
  assert.equal(h.plays(), 1);
  assert.equal(h.window.brrSample().v, 1);
  assert.equal(h.window.brrSample().ms, 500);
}
for (const [label, state] of [['manual pause', 2], ['natural end', 0]]) {
  const h = launch();
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 1);
  h.stateChange(state);
  h.window.brrPause();
  h.window.brrPause();  // Both native focus loss and Compose visibility may signal.
  h.window.brrInitialPlay();
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 1, label + ' must not restart on return');
  assert.equal(Math.trunc(h.window.brrStatus() / 10), state);
  assert.equal(h.muted(), true);
  assert.equal(h.window.brrStatus() % 10, 3, 'native host must see the retained muted stop');

  h.stateChange(1);  // Explicit Play in the provider's controls remains available.
  assert.equal(h.window.brrStatus() % 10, 1, 'manual Play clears the stop marker');
  h.window.brrPause();
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 2, 'later app suspension still permits one muted resume');
}
for (const state of [1, 3]) {
  const h = launch();
  h.window.brrInitialPlay();
  h.window.brrSound(1);
  assert.equal(h.muted(), false);
  h.stateChange(state);
  h.window.brrPause();
  h.window.brrPause();
  assert.equal(h.muted(), true);
  assert.equal(h.plays(), 1);
  h.window.brrInitialPlay();
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 2, 'app suspension should allow exactly one muted resume');
  assert.equal(h.muted(), true);
}
{
  const h = launch(-1);
  h.window.brrInitialPlay();
  assert.equal(h.timers.size, 1);
  h.window.brrPause();
  assert.equal(h.timers.size, 0);
  h.stateChange(5);
  assert.equal(h.plays(), 0, 'late cue while hidden must not start playback');
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 1);
}
{
  const h = launch();
  h.events.onAutoplayBlocked();
  h.window.brrInitialPlay();
  h.window.brrPause();
  h.window.brrInitialPlay();
  assert.equal(h.plays(), 0, 'explicit provider denial must remain final');
}
"""


class OnlineTrailerLifecycleTest(unittest.TestCase):
    def test_online_host_requires_explicit_consent_and_protection(self):
        ui = PANEL.parents[1]
        action = ui / "cinema/OnlinePreviewAction.kt"
        source = action.read_text()
        self.assertIn("onClick = { confirm = true }", source)
        self.assertIn("if (confirm) AlertDialog", source)
        self.assertIn("protection.ready && !protection.suspended", source)
        self.assertLess(source.index("confirmButton"), source.index("KinoCheckTrailerCatalogue.find("))
        self.assertIn("OnlineTrailerPanel(trailer!!", source)
        for file in ui.rglob("*.kt"):
            if file in (PANEL, action):
                continue  # The explicit, consent-gated action is the sole production caller.
            with self.subTest(path=file.name):
                source = file.read_text()
                for token in ("OnlineTrailerPanel(", "rememberOnlineTrailer(", "OnlineTrailerSlotHeight"):
                    self.assertNotIn(token, source)
        cinema = (ui / "cinema/Cinema.kt").read_text()
        self.assertIn("externalCatalogueTrailer(listing?.id, listing?.trailerId)", cinema)
        self.assertIn("Intent(Intent.ACTION_VIEW, Uri.parse(trailer.url))", cinema)
        self.assertNotIn("PreviewEvidence.tryOnce()", cinema)

    def test_native_retries_wrapper_ack_instead_of_latching_before_install(self):
        source = PANEL.read_text()
        self.assertIn("window.brrEnsureVisible ? window.brrEnsureVisible(1) : false", source)
        self.assertNotIn("startedOrRequested = true", source)
        self.assertIn("sequence != pollSequence", source)
        self.assertIn("if (released || sequence != pollSequence)", source)

    @unittest.skipUnless(shutil.which("node"), "requires the GitHub runner's Node.js")
    def test_official_wrapper_does_not_override_pause_end_or_provider_denial(self):
        script = re.search(r"<script>\s*(let player,.*?)</script>", PANEL.read_text(), re.S)
        self.assertIsNotNone(script, "official inline IFrame script not found")
        result = subprocess.run(
            ["node", "-e", HARNESS], input=script.group(1), text=True,
            capture_output=True, timeout=10, check=False,
        )
        self.assertEqual(result.returncode, 0, result.stderr)


if __name__ == "__main__":
    unittest.main()
