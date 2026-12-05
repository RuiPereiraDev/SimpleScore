package com.r4g3baby.simplescore.bukkit.scoreboard.data

import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.data.Priority
import com.r4g3baby.simplescore.api.scoreboard.data.Provider
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer.ScoreboardEntry
import org.bukkit.entity.Player
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.atomic.AtomicLong

data class Viewer(
    override val reference: WeakReference<Player>,
) : Viewer<Player> {
    constructor(player: Player) : this(WeakReference(player))

    private data class StoredEntry(
        val entry: ScoreboardEntry<Player>, val order: Long
    )

    private class CachedEntry(
        val version: Long, val entry: ScoreboardEntry<Player>?
    )

    private val entries = ConcurrentHashMap<Provider, StoredEntry>()
    private val hiding = CopyOnWriteArraySet<Provider>()
    private val orderCounter = AtomicLong()
    private val cacheVersion = AtomicLong()

    @Volatile
    private var cachedEntry: CachedEntry? = null

    override val scoreboardEntry: ScoreboardEntry<Player>?
        get() {
            val currentVersion = cacheVersion.get()
            val cached = cachedEntry
            if (cached != null && cached.version == currentVersion) {
                return cached.entry
            }

            val winning = entries.values.maxWithOrNull(compareBy({ it.entry.priority }, { it.order }))?.entry
            if (cacheVersion.get() == currentVersion) {
                cachedEntry = CachedEntry(currentVersion, winning)
            }
            return winning
        }

    override val scoreboard: Scoreboard<Player>?
        get() = scoreboardEntry?.scoreboard

    override val hidingProviders: Set<Provider>
        get() = hiding.toSet()

    override val isScoreboardHidden: Boolean
        get() = hiding.isNotEmpty()

    override fun setScoreboard(scoreboard: Scoreboard<Player>?, provider: Provider, priority: Priority) {
        entries[provider] = StoredEntry(
            ScoreboardEntry(provider, scoreboard, priority), orderCounter.incrementAndGet()
        )
        invalidateCache()
    }

    override fun getScoreboard(provider: Provider): Scoreboard<Player>? {
        return entries[provider]?.entry?.scoreboard
    }

    override fun removeScoreboard(provider: Provider): Scoreboard<Player>? {
        val removed = entries.remove(provider)
        if (removed != null) invalidateCache()
        return removed?.entry?.scoreboard
    }

    override fun setPriority(priority: Priority?, provider: Provider) {
        val updated = entries.computeIfPresent(provider) { _, stored ->
            stored.copy(entry = stored.entry.copy(priority = priority ?: Priority.Normal))
        }
        if (updated != null) invalidateCache()
    }

    override fun getPriority(provider: Provider): Priority? {
        return entries[provider]?.entry?.priority
    }

    override fun hideScoreboard(provider: Provider): Boolean {
        return hiding.add(provider)
    }

    override fun showScoreboard(provider: Provider): Boolean {
        return hiding.remove(provider)
    }

    override fun isHidingScoreboard(provider: Provider): Boolean {
        return hiding.contains(provider)
    }

    private fun invalidateCache() {
        cacheVersion.incrementAndGet()
    }
}
