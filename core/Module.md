# Module simplescore-core

Built-in platform-agnostic implementations for SimpleScore's API contracts.

> **Note:** `simplescore-core` is an internal implementation module without public API stability
> guarantees. Prefer depending only on `simplescore-api` unless you specifically want to reuse
> SimpleScore's built-in scoreboard, viewer, line, condition, or text effect classes. Because SimpleScore
> relocates `kotlin.*` in its shaded plugin JAR, Kotlin callers should pass constructor arguments
> explicitly rather than relying on Kotlin default parameters.

# Package com.r4g3baby.simplescore.core

Base manager implementation ([BaseManager][com.r4g3baby.simplescore.core.BaseManager]) shared
across server platforms.

# Package com.r4g3baby.simplescore.core.config

Abstract configuration file loaders ([ConfigFile][com.r4g3baby.simplescore.core.config.ConfigFile],
[BaseMainConfig][com.r4g3baby.simplescore.core.config.BaseMainConfig],
[BaseConditionsConfig][com.r4g3baby.simplescore.core.config.BaseConditionsConfig], and
[BaseScoreboardsConfig][com.r4g3baby.simplescore.core.config.BaseScoreboardsConfig]) backing
loaded plugin settings, conditions, and scoreboards.

# Package com.r4g3baby.simplescore.core.i18n

Default internationalization implementation ([I18n][com.r4g3baby.simplescore.core.i18n.I18n])
loading localized resource bundles and custom message overrides.

# Package com.r4g3baby.simplescore.core.scoreboard

Default [Scoreboard][com.r4g3baby.simplescore.core.scoreboard.Scoreboard] and
[ScoreboardScore][com.r4g3baby.simplescore.core.scoreboard.ScoreboardScore] implementations.

# Package com.r4g3baby.simplescore.core.scoreboard.condition

Built-in visibility condition implementations
([Equals][com.r4g3baby.simplescore.core.scoreboard.condition.Equals],
[Contains][com.r4g3baby.simplescore.core.scoreboard.condition.Contains],
[StartsWith][com.r4g3baby.simplescore.core.scoreboard.condition.StartsWith],
[EndsWith][com.r4g3baby.simplescore.core.scoreboard.condition.EndsWith],
[GreaterThan][com.r4g3baby.simplescore.core.scoreboard.condition.GreaterThan],
[LessThan][com.r4g3baby.simplescore.core.scoreboard.condition.LessThan], and
[Negate][com.r4g3baby.simplescore.core.scoreboard.condition.Negate]).

# Package com.r4g3baby.simplescore.core.scoreboard.data

Default per-player viewer state implementation
([Viewer][com.r4g3baby.simplescore.core.scoreboard.data.Viewer]) managing multi-provider
scoreboard entries, priority resolution, and hide requests.

# Package com.r4g3baby.simplescore.core.scoreboard.effect

Built-in text effect implementations
([FillEffect][com.r4g3baby.simplescore.core.scoreboard.effect.FillEffect] and
[RainbowEffect][com.r4g3baby.simplescore.core.scoreboard.effect.RainbowEffect]).

# Package com.r4g3baby.simplescore.core.scoreboard.line

Built-in scoreboard line implementations
([ScoreboardLine][com.r4g3baby.simplescore.core.scoreboard.line.ScoreboardLine],
[StaticLine][com.r4g3baby.simplescore.core.scoreboard.line.StaticLine],
[AnimatedLine][com.r4g3baby.simplescore.core.scoreboard.line.AnimatedLine], and
[BlankLine][com.r4g3baby.simplescore.core.scoreboard.line.BlankLine]).
