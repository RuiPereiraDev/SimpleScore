package com.r4g3baby.simplescore.core

import com.r4g3baby.simplescore.api.Manager
import com.r4g3baby.simplescore.api.Platform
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

    private val viewersMap: MutableMap<UUID, Viewer<V>> = ConcurrentHashMap()

    open fun onLoad() {
        loadConfiguration()
    }

    open fun onEnable() {}

    open fun onDisable() {
        clearViewers()
    }

    override fun loadConfiguration() {
        config.loadConfig()
        i18n.loadTranslations(config.language)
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
