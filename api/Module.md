# Module simplescore-api

Platform-agnostic public API for SimpleScore.

Use [Manager][com.r4g3baby.simplescore.api.Manager] as the primary entry point to access the active
[Platform][com.r4g3baby.simplescore.api.Platform], loaded configuration, managed
[Scoreboard][com.r4g3baby.simplescore.api.scoreboard.Scoreboard] instances, and per-player
[Viewer][com.r4g3baby.simplescore.api.scoreboard.data.Viewer] state.

# Package com.r4g3baby.simplescore.api

Core API entry points ([Manager][com.r4g3baby.simplescore.api.Manager] and
[Platform][com.r4g3baby.simplescore.api.Platform]) for accessing plugin state, scoreboards, viewers,
and platform runtime resources.

# Package com.r4g3baby.simplescore.api.config

Configuration interfaces ([MainConfig][com.r4g3baby.simplescore.api.config.MainConfig],
[ConditionsConfig][com.r4g3baby.simplescore.api.config.ConditionsConfig], and
[ScoreboardsConfig][com.r4g3baby.simplescore.api.config.ScoreboardsConfig]) exposing loaded plugin
settings, condition definitions, and scoreboard definitions.

# Package com.r4g3baby.simplescore.api.i18n

Internationalization contract ([I18n][com.r4g3baby.simplescore.api.i18n.I18n]) for translating and
formatting localized plugin messages.

# Package com.r4g3baby.simplescore.api.scoreboard

Core scoreboard abstractions ([Scoreboard][com.r4g3baby.simplescore.api.scoreboard.Scoreboard],
[ScoreboardScore][com.r4g3baby.simplescore.api.scoreboard.ScoreboardScore],
[ScoreboardLine][com.r4g3baby.simplescore.api.scoreboard.ScoreboardLine], and
[VarReplacer][com.r4g3baby.simplescore.api.scoreboard.VarReplacer]) for defining and rendering
scoreboards.

# Package com.r4g3baby.simplescore.api.scoreboard.condition

Visibility predicate contracts ([Condition][com.r4g3baby.simplescore.api.scoreboard.condition.Condition]
and [Conditional][com.r4g3baby.simplescore.api.scoreboard.condition.Conditional]) evaluated per player.

# Package com.r4g3baby.simplescore.api.scoreboard.data

Per-player scoreboard state models ([Viewer][com.r4g3baby.simplescore.api.scoreboard.data.Viewer],
[Provider][com.r4g3baby.simplescore.api.scoreboard.data.Provider], and
[Priority][com.r4g3baby.simplescore.api.scoreboard.data.Priority]) managing multi-provider precedence
and visibility.

# Package com.r4g3baby.simplescore.api.scoreboard.effect

Visual text transformation contract ([TextEffect][com.r4g3baby.simplescore.api.scoreboard.effect.TextEffect])
applied to rendered scoreboard line text.
