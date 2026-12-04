package com.r4g3baby.simplescore.api.scoreboard.effect

/**
 * Functional interface that transforms scoreboard line text to apply visual styling or effects.
 */
public fun interface TextEffect {
    /**
     * Applies this effect to the given text.
     *
     * @param text The input text to transform.
     * @return The resulting text with the effect applied.
     */
    public fun apply(text: String): String
}
