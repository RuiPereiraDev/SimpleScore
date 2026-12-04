package com.r4g3baby.simplescore.api

import com.r4g3baby.simplescore.api.i18n.I18n
import com.r4g3baby.simplescore.api.scoreboard.data.Provider
import java.io.File
import java.util.logging.Logger

/**
 * Represents the host platform running the plugin and exposes its core runtime resources.
 *
 * @param V The platform-specific player type.
 */
public interface Platform<V : Any> {
    /**
     * The default [Provider] identifying the plugin on this platform.
     */
    public val provider: Provider

    /**
     * The [Manager] coordinating configurations, scoreboards, and viewers on this platform.
     */
    public val manager: Manager<V>

    /**
     * The [I18n] instance used to translate localized messages. Delegates to [Manager.i18n].
     */
    public val i18n: I18n get() = manager.i18n

    /**
     * Retrieves the [Logger] used to output platform messages.
     *
     * @return The platform [Logger].
     */
    public fun getLogger(): Logger

    /**
     * Retrieves the plugin's data directory for storing configuration and resource files.
     *
     * @return The [File] pointing to the plugin's data folder.
     */
    public fun getDataFolder(): File
}
