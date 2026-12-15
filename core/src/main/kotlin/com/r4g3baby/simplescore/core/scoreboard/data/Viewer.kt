package com.r4g3baby.simplescore.core.scoreboard.data

import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.data.Priority
import com.r4g3baby.simplescore.api.scoreboard.data.Provider
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer.ScoreboardEntry
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.atomic.AtomicLong

class Viewer<V : Any>(
    override val reference: WeakReference<V>
) : Viewer<V> {
    constructor(viewer: V) : this(WeakReference(viewer))

    private companion object {
        private val ENTRY_COMPARATOR = Comparator<StoredEntry<*>> { a, b ->
            a.entry.priority.compareTo(b.entry.priority).takeIf { it != 0 } ?: a.order.compareTo(b.order)
        }
    }

    private data class StoredEntry<V : Any>(
        val entry: ScoreboardEntry<V>, val order: Long
    )

    private class CachedEntry<V : Any>(
        val version: Long, val entry: ScoreboardEntry<V>?
    )

    private val entries = ConcurrentHashMap<Provider, StoredEntry<V>>()
    private val hiding = CopyOnWriteArraySet<Provider>()
    private val orderCounter = AtomicLong()
    private val cacheVersion = AtomicLong()

    @Volatile
    private var cachedEntry: CachedEntry<V>? = null

    override val scoreboardEntry: ScoreboardEntry<V>?
        get() {
            val currentVersion = cacheVersion.get()
            val cached = cachedEntry
            if (cached != null && cached.version == currentVersion) {
                return cached.entry
            }

            val winning = entries.values.maxWithOrNull(ENTRY_COMPARATOR)?.entry
            if (cacheVersion.get() == currentVersion) {
                cachedEntry = CachedEntry(currentVersion, winning)
            }
            return winning
        }

    override val scoreboard: Scoreboard<V>?
        get() = scoreboardEntry?.scoreboard

    override val hidingProviders: Set<Provider>
        get() = hiding.toSet()

    override val isScoreboardHidden: Boolean
        get() = hiding.isNotEmpty()

    override fun setScoreboard(scoreboard: Scoreboard<V>?, provider: Provider, priority: Priority) {
        entries[provider] = StoredEntry(
            ScoreboardEntry(provider, scoreboard, priority), orderCounter.incrementAndGet()
        )
        invalidateCache()
    }

    override fun getScoreboard(provider: Provider): Scoreboard<V>? {
        return entries[provider]?.entry?.scoreboard
    }

    override fun removeScoreboard(provider: Provider): Scoreboard<V>? {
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

    override fun toString(): String {
        return "Viewer(reference=${reference.get()}, scoreboardEntry=$scoreboardEntry, hidingProviders=$hidingProviders)"
    }
}
