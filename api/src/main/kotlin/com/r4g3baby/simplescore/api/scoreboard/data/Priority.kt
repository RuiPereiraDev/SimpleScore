package com.r4g3baby.simplescore.api.scoreboard.data

/**
 * Defines precedence levels for scoreboard entries registered on a [Viewer].
 *
 * Higher-priority entries take precedence over lower-priority entries; ties are broken by the most
 * recently set entry.
 */
public enum class Priority {
    /**
     * The lowest precedence level, overridden by all other priorities.
     */
    Lowest,

    /**
     * Low precedence, typically used for fallback or world-level scoreboards.
     */
    Low,

    /**
     * The default precedence level when no explicit priority is specified.
     */
    Normal,

    /**
     * High precedence, overriding default and lower-priority scoreboards.
     */
    High,

    /**
     * The highest precedence level, typically reserved for forced or critical scoreboards.
     */
    Highest
}
