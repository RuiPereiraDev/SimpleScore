package com.r4g3baby.simplescore.api.scoreboard.condition

import com.r4g3baby.simplescore.api.scoreboard.VarReplacer

/**
 * Represents a scoreboard element whose visibility is controlled by a list of [Condition] checks.
 *
 * @param V The platform-specific player type.
 */
public interface Conditional<V : Any> {
    /**
     * The [Condition] instances that must all be satisfied for this element to be visible.
     */
    public val conditions: List<Condition<V>>

    /**
     * Checks whether this element is visible to the given player by evaluating all [conditions].
     *
     * @param viewer The player to check visibility for.
     * @param varReplacer The [VarReplacer] used to resolve placeholders during condition evaluation.
     * @return `true` if all [conditions] are satisfied (or if [conditions] is empty), `false` otherwise.
     */
    public fun canSee(viewer: V, varReplacer: VarReplacer<V>): Boolean {
        return conditions.all { it.check(viewer, varReplacer) }
    }
}
