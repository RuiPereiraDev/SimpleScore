package com.r4g3baby.simplescore.api.config

import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.condition.Condition

/**
 * Represents the plugin's main configuration, exposing global settings and sub-configurations.
 *
 * @param V The platform-specific player type.
 */
public interface MainConfig<V : Any> {
    /**
     * The configuration schema version used to track format changes and migrations.
     */
    public val version: Int

    /**
     * The locale code identifying which translation bundle is loaded for localization.
     */
    public val language: String

    /**
     * Whether the plugin should check for newer releases on startup.
     */
    public val checkForUpdates: Boolean

    /**
     * The [ConditionsConfig] holding all configured condition definitions.
     */
    public val conditionsConfig: ConditionsConfig<V>

    /**
     * All configured [Condition] instances mapped by name. Delegates to [ConditionsConfig.conditions].
     */
    public val conditions: Map<String, Condition<V>> get() = conditionsConfig.conditions

    /**
     * The [ScoreboardsConfig] holding all configured scoreboard definitions.
     */
    public val scoreboardsConfig: ScoreboardsConfig<V>

    /**
     * All configured [Scoreboard] instances mapped by name. Delegates to [ScoreboardsConfig.scoreboards].
     */
    public val scoreboards: Map<String, Scoreboard<V>> get() = scoreboardsConfig.scoreboards
}
