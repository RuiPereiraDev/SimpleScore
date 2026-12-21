package com.r4g3baby.simplescore.core

import com.r4g3baby.simplescore.api.Manager
import com.r4g3baby.simplescore.api.Platform
import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import com.r4g3baby.simplescore.core.config.BaseMainConfig
import com.r4g3baby.simplescore.core.i18n.I18n
import com.r4g3baby.simplescore.core.scoreboard.data.Viewer as CoreViewer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

abstract class BaseManager<V : Any, T : Any>(
    final override val platform: Platform<V>
) : Manager<V> {
    abstract override val config: BaseMainConfig<V, T>
    override val i18n = I18n(platform)

    private val scoreboardsMap: MutableMap<String, Scoreboard<V>> = ConcurrentHashMap()
    private val viewersMap: MutableMap<UUID, Viewer<V>> = ConcurrentHashMap()

    open fun onLoad() {
        loadConfiguration()
    }

    open fun onEnable() {}

    open fun onDisable() {
        clearViewers()
        clearScoreboards()
    }

    override fun loadConfiguration() {
        config.loadConfig()
        i18n.loadTranslations(config.language)

        // Make sure there are no conflicting scoreboards
        config.scoreboards.keys.forEach(scoreboardsMap::remove)
    }

    override val scoreboards: List<Scoreboard<V>>
        get() = (scoreboardsMap + config.scoreboards).values.toList()

    override fun getScoreboard(name: String): Scoreboard<V>? {
        return config.scoreboards[name] ?: scoreboardsMap[name]
    }

    override fun addScoreboard(scoreboard: Scoreboard<V>): Scoreboard<V>? {
        return scoreboardsMap.put(scoreboard.name, scoreboard)
    }

    override fun removeScoreboard(scoreboard: Scoreboard<V>): Scoreboard<V>? {
        return scoreboardsMap.remove(scoreboard.name)
    }

    protected fun clearScoreboards() {
        scoreboardsMap.values.toList().forEach(::removeScoreboard)
        scoreboardsMap.clear()
    }

    override val viewers: List<Viewer<V>>
        get() = viewersMap.values.toList()

    override fun getViewer(uniqueID: UUID): Viewer<V>? {
        return viewersMap[uniqueID]
    }

    protected open fun createViewer(viewer: V): Viewer<V> {
        return CoreViewer(viewer)
    }

    protected open fun getOrCreateViewer(uniqueID: UUID, viewer: V): Viewer<V> {
        val existing = viewersMap[uniqueID]
        if (existing != null) {
            if (existing.playerRef.get() === viewer) return existing
            else removeViewer(uniqueID)
        }

        return viewersMap.computeIfAbsent(uniqueID) {
            createViewer(viewer)
        }
    }

    protected open fun removeViewer(uniqueID: UUID): Viewer<V>? {
        return viewersMap.remove(uniqueID)
    }

    protected fun clearViewers() {
        viewersMap.keys.toList().forEach(::removeViewer)
        viewersMap.clear()
    }
}
