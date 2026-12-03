package com.r4g3baby.simplescore.api.config

import com.r4g3baby.simplescore.api.scoreboard.condition.Condition

/**
 * Represents the configuration defining reusable [Condition] entries.
 *
 * @param V The platform-specific player type.
 */
public interface ConditionsConfig<V : Any> {
    /**
     * All configured [Condition] instances mapped by their unique name.
     */
    public val conditions: Map<String, Condition<V>>
}
