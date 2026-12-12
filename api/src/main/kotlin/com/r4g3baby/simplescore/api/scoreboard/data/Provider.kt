package com.r4g3baby.simplescore.api.scoreboard.data

/**
 * Identifies the owner of a scoreboard entry or hide request registered on a [Viewer].
 *
 * Each provider combines a [plugin] name with an optional [context] to isolate independent features
 * within the same plugin.
 *
 * @property plugin The name of the plugin that owns this provider.
 * @property context An optional context subdividing entries within the plugin's namespace.
 */
public data class Provider(
    val plugin: String,
    val context: String?
) {
    /**
     * Creates a [Provider] for [plugin] with no context (`context = null`).
     *
     * @param plugin The name of the plugin that owns this provider.
     */
    public constructor(plugin: String) : this(plugin, null)

    /**
     * The unique formatted identifier for this provider: `"plugin"` when [context] is `null`, or
     * `"plugin/context"` otherwise.
     */
    public val name: String = if (context != null) "$plugin/$context" else plugin

    /**
     * Creates a copy of this [Provider] with the same [plugin] and the given [context].
     *
     * @param context The context identifier for the new provider.
     * @return A new [Provider] instance with the specified [context].
     */
    public fun withContext(context: String): Provider {
        return Provider(plugin, context)
    }
}
