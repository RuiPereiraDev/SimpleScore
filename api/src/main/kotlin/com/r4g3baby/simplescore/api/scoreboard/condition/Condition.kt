package com.r4g3baby.simplescore.api.scoreboard.condition

import com.r4g3baby.simplescore.api.scoreboard.VarReplacer

/**
 * Represents a named predicate evaluated against a player to control scoreboard visibility.
 *
 * @param V The platform-specific player type.
 */
public interface Condition<V : Any> {
    /**
     * The unique name identifying this condition.
     */
    public val name: String

    /**
     * Evaluates whether this condition is satisfied for the given player.
     *
     * @param viewer The player to evaluate this condition for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders during evaluation.
     * @return `true` if the condition is satisfied, `false` otherwise.
     */
    public fun check(viewer: V, varReplacer: VarReplacer<V>): Boolean
}
