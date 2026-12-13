package com.mangoloads.player.ui.player

import com.mangoloads.player.data.backup.PortableCaptionStyle
import com.mangoloads.player.data.backup.PortableCaptions
import org.junit.Assert.assertEquals
import org.junit.Test

class ScopedCaptionAppearanceTest {
    private val app = PortableCaptions(.0533f, .08f, 500, PortableCaptionStyle.OUTLINE)

    @Test fun picksEachFieldIndependentlyAndAcceptsExplicitZeroAndSystem() {
        val title = ScopedCaptionAppearance(textSize = .068f, style = PortableCaptionStyle.BOXED, delayMs = 200)
        val file = ScopedCaptionAppearance(style = PortableCaptionStyle.SYSTEM, delayMs = 0)
        val session = ScopedCaptionAppearance(bottomPadding = .10f)
        assertEquals(PortableCaptions(.068f, .10f, 0, PortableCaptionStyle.SYSTEM),
            resolveCaptionAppearance(app, title, file, session))
        assertEquals(PortableCaptions(.068f, .08f, 0, PortableCaptionStyle.SYSTEM),
            resolveCaptionAppearance(app, title, file))
    }

    @Test fun badOrMissingFieldFallsBackWithoutDiscardingAValidSibling() {
        val title = ScopedCaptionAppearance(delayMs = -300)
        val file = ScopedCaptionAppearance(textSize = Float.NaN, bottomPadding = .12f, delayMs = 3)
        assertEquals(PortableCaptions(.0533f, .12f, -300, PortableCaptionStyle.OUTLINE),
            resolveCaptionAppearance(app, title, file))
        assertEquals(app, resolveCaptionAppearance(app))
    }
    @Test fun storedPartialChangesKeepExplicitZeroAndDoNotReplaceUneditedFields() {
        val previous = ScopedCaptionAppearance(style = PortableCaptionStyle.BOXED, delayMs = 0)
        val saved = previous.mergeEdited(ScopedCaptionAppearance(textSize = .071f))
        assertEquals(ScopedCaptionAppearance(PortableCaptionStyle.BOXED, .071f, delayMs = 0), saved)
        assertEquals(saved, ScopedCaptionAppearance.decode(saved.encode()))
        assertEquals(ScopedCaptionAppearance(bottomPadding = .12f),
            ScopedCaptionAppearance.decode("9|NaN|0.12|999999"))
        assertEquals(ScopedCaptionAppearance(), ScopedCaptionAppearance.decode("too-short"))
    }
}
