package com.r4g3baby.simplescore.api

import com.r4g3baby.simplescore.api.config.MainConfig
import com.r4g3baby.simplescore.api.i18n.I18n
import com.r4g3baby.simplescore.api.scoreboard.VarReplacer
import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import java.util.*

/**
 * Central coordinator managing platform resources, configuration, localization, placeholders,
 * scoreboards, and tracked viewers.
 *
 * @param V The platform-specific player type.
 */
public interface Manager<V : Any> {
    /**
     * Provides static access to register and retrieve the active [Manager] singleton.
     */
    public companion object {
        @Volatile
        private var instance: Manager<*>? = null

        /**
         * Registers the active [Manager] singleton. Can only be called once.
         *
         * @param V The platform-specific player type.
         * @param instance The [Manager] instance to register.
         * @throws IllegalStateException If a [Manager] instance has already been set.
         */
        @JvmStatic
        public fun <V : Any> setInstance(instance: Manager<V>) {
            check(this.instance == null) { "Manager instance has already been set." }
            this.instance = instance
        }

        /**
         * Retrieves the registered [Manager] singleton.
         *
         * @param V The platform-specific player type.
         * @return The active [Manager] instance.
         * @throws IllegalStateException If no [Manager] instance has been set yet.
         */
        @JvmStatic
        public fun <V : Any> getInstance(): Manager<V> {
            check(instance != null) { "Manager instance has not been set yet." }
            @Suppress("UNCHECKED_CAST")
            return instance as Manager<V>
        }
    }

    /**
     * The [Platform] instance hosting this manager.
     */
    public val platform: Platform<V>

    /**
     * The loaded [MainConfig] containing plugin settings, conditions, and scoreboards.
     */
    public val config: MainConfig<V>

    /**
     * The [I18n] instance used to translate localized plugin messages.
     */
    public val i18n: I18n

    /**
     * The [VarReplacer] used to resolve placeholders for a player.
     */
    public val varReplacer: VarReplacer<V>

    /**
     * Loads or reloads the plugin configuration and translations, refreshing managed scoreboard state.
     */
    public fun loadConfiguration()

    /**
     * All [Scoreboard] instances currently available, including configured and dynamically added scoreboards.
     */
    public val scoreboards: List<Scoreboard<V>>

    /**
     * Retrieves a [Scoreboard] by its name, checking configured scoreboards before dynamically added ones.
     *
     * @param name The unique name of the scoreboard.
     * @return The matching [Scoreboard], or `null` if no scoreboard with that name exists.
     */
    public fun getScoreboard(name: String): Scoreboard<V>?

    /**
     * Registers a dynamic [Scoreboard] by its [Scoreboard.name], replacing any previously added dynamic
     * scoreboard with the same name. Configured scoreboards with the same name take precedence in
     * [getScoreboard].
     *
     * @param scoreboard The [Scoreboard] to register.
     * @return The previously registered dynamic [Scoreboard] with the same name, or `null` if none existed.
     */
    public fun addScoreboard(scoreboard: Scoreboard<V>): Scoreboard<V>?

    /**
     * Removes a dynamically added [Scoreboard] matching the given scoreboard's [Scoreboard.name].
     * Configured scoreboards are not affected.
     *
     * @param scoreboard The [Scoreboard] to remove.
     * @return The removed [Scoreboard], or `null` if no matching dynamic scoreboard was registered.
     */
    public fun removeScoreboard(scoreboard: Scoreboard<V>): Scoreboard<V>?

    /**
     * All [Viewer] instances currently tracked by this manager.
     */
    public val viewers: List<Viewer<V>>

    /**
     * Retrieves the tracked [Viewer] for the given player [UUID].
     *
     * @param uniqueID The player's unique identifier.
     * @return The tracked [Viewer], or `null` if no viewer is registered for that identifier.
     */
    public fun getViewer(uniqueID: UUID): Viewer<V>?
}
