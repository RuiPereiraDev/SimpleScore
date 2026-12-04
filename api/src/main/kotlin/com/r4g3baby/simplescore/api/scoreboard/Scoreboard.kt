package com.r4g3baby.simplescore.api.scoreboard

import com.r4g3baby.simplescore.api.scoreboard.condition.Conditional

/**
 * Represents a displayable scoreboard composed of [titles], [scores], and visibility conditions.
 *
 * @param V The platform-specific player type.
 */
public interface Scoreboard<V : Any> : Conditional<V> {
    /**
     * The unique name identifying this scoreboard.
     */
    public val name: String

    /**
     * The candidate [ScoreboardLine] entries for the scoreboard title, evaluated in order.
     */
    public val titles: List<ScoreboardLine<V>>

    /**
     * The [ScoreboardScore] entries belonging to this scoreboard.
     */
    public val scores: List<ScoreboardScore<V>>

    /**
     * Advances the internal animation and render state of all [titles] and [scores] by one tick.
     */
    public fun tick()

    /**
     * Retrieves the first visible title [ScoreboardLine] for the given player.
     *
     * @param viewer The player to evaluate title visibility for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders when evaluating title conditions.
     * @return The first visible title [ScoreboardLine], or `null` if none match.
     */
    public fun getTitle(viewer: V, varReplacer: VarReplacer<V>): ScoreboardLine<V>?

    /**
     * Retrieves all [ScoreboardScore] entries visible to the given player.
     *
     * @param viewer The player to evaluate score visibility for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders when evaluating score conditions.
     * @return The list of visible [ScoreboardScore] entries.
     */
    public fun getScores(viewer: V, varReplacer: VarReplacer<V>): List<ScoreboardScore<V>>
}
