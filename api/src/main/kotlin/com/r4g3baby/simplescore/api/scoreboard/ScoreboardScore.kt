package com.r4g3baby.simplescore.api.scoreboard

import com.r4g3baby.simplescore.api.scoreboard.condition.Conditional

/**
 * Represents a score entry within a scoreboard, pairing a numeric [value] with candidate [lines]
 * and visibility conditions.
 *
 * @param V The platform-specific player type.
 */
public interface ScoreboardScore<V : Any> : Conditional<V> {
    /**
     * The unique identifier distinguishing this score entry across scoreboard updates.
     */
    public val uid: String

    /**
     * The raw score value as a string, which may be a literal integer or contain placeholders resolved
     * at runtime.
     */
    public val value: String

    /**
     * The candidate [ScoreboardLine] entries for this score, evaluated in order.
     */
    public val lines: List<ScoreboardLine<V>>

    /**
     * Whether the numeric score value is hidden on supported clients so only the line text is shown.
     */
    public val hideNumber: Boolean

    /**
     * Resolves [value] for the given player and parses it as an integer.
     *
     * @param viewer The player to resolve placeholders for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders in [value].
     * @return The parsed integer score value, or `null` if it cannot be parsed as an [Int].
     */
    public fun getValueAsInteger(viewer: V, varReplacer: VarReplacer<V>): Int?

    /**
     * Retrieves the first visible [ScoreboardLine] for this score entry and player.
     *
     * @param viewer The player to evaluate line visibility for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders when evaluating line conditions.
     * @return The first visible [ScoreboardLine], or `null` if none match.
     */
    public fun getLine(viewer: V, varReplacer: VarReplacer<V>): ScoreboardLine<V>?
}
