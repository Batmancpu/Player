package com.mangoloads.player.ui.player

/** A texture window in GL's bottom-left coordinates; source aspect is preserved. */
internal data class LetterboxViewport private constructor(
    val left: Float, val bottom: Float, val width: Float, val height: Float,
) {
    fun adjustAspect(original: Float): Float = original * width / height

    companion object {
        val ORIGINAL = LetterboxViewport(0f, 0f, 1f, 1f)

        fun from(insets: LetterboxInsets): LetterboxViewport? {
            if (insets.width !in 48..128 || insets.height !in 32..96 ||
                insets.left !in 0..insets.width / 5 || insets.right !in 0..insets.width / 5 ||
                insets.top !in 0..insets.height / 5 || insets.bottom !in 0..insets.height / 5
            ) return null
            val horizontal = insets.top > 0 && insets.bottom > 0 && insets.left == 0 && insets.right == 0
            val vertical = insets.left > 0 && insets.right > 0 && insets.top == 0 && insets.bottom == 0
            if (!horizontal && !vertical) return null
            return LetterboxViewport(
                insets.left.toFloat() / insets.width,
                insets.bottom.toFloat() / insets.height,
                (insets.width - insets.left - insets.right).toFloat() / insets.width,
                (insets.height - insets.top - insets.bottom).toFloat() / insets.height,
            )
        }
    }
}

internal fun LetterboxInsets.toViewport(): LetterboxViewport? = LetterboxViewport.from(this)
