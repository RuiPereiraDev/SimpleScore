package com.r4g3baby.simplescore.api.config

import com.r4g3baby.simplescore.api.scoreboard.Scoreboard

/**
 * Represents the configuration defining [Scoreboard] entries.
 *
 * @param V The platform-specific player type.
 */
public interface ScoreboardsConfig<V : Any> {
    /**
     * All configured [Scoreboard] instances mapped by their unique name.
     */
    public val scoreboards: Map<String, Scoreboard<V>>
}
