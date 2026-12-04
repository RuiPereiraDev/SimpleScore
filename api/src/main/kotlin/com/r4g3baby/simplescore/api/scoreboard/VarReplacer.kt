package com.r4g3baby.simplescore.api.scoreboard

/**
 * Functional interface that resolves placeholders in text for a specific player.
 *
 * @param V The platform-specific player type.
 */
public fun interface VarReplacer<V : Any> {
    /**
     * Replaces placeholders in [text] using values from the given player.
     *
     * @param text The input text containing placeholders to resolve.
     * @param viewer The player used to resolve placeholder values.
     * @return The text with resolved placeholder values.
     */
    public fun replace(text: String, viewer: V): String
}
