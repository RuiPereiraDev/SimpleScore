package com.r4g3baby.simplescore.api.scoreboard.data

import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import java.lang.ref.WeakReference

/**
 * Tracks scoreboard assignments and visibility state for an individual player.
 *
 * Multiple [Provider] instances can independently register scoreboards with [Priority] levels or
 * request to hide the scoreboard without interfering with one another.
 *
 * @param V The platform-specific player type.
 */
public interface Viewer<V : Any> {
    /**
     * Represents a scoreboard assignment registered by a [Provider] with a specific [Priority].
     *
     * @param V The platform-specific player type.
     * @property provider The [Provider] that owns this scoreboard entry.
     * @property scoreboard The [Scoreboard] to display, or `null` if this entry explicitly hides
     * lower-priority scoreboards.
     * @property priority The [Priority] level assigned to this entry.
     */
    public data class ScoreboardEntry<V : Any>(
        val provider: Provider, val scoreboard: Scoreboard<V>?, val priority: Priority
    )

    /**
     * A [WeakReference] to the underlying player instance of type [V], allowing garbage collection
     * once no strong references remain.
     */
    public val playerRef: WeakReference<V>

    /**
     * A [WeakReference] to the underlying player instance of type [V], allowing garbage collection
     * once no strong references remain.
     */
    @Deprecated("Use playerRef instead.", ReplaceWith("playerRef"))
    public val reference: WeakReference<V>
        get() = playerRef

    /**
     * The currently winning [ScoreboardEntry] selected from the highest-[Priority] [Provider]
     * entry (with ties broken by the most recently set entry), or `null` if no entries exist.
     *
     * Note that [ScoreboardEntry.scoreboard] may still be `null` when the winning [Provider]
     * explicitly registered a `null` scoreboard to hide lower-priority entries.
     */
    public val scoreboardEntry: ScoreboardEntry<V>?

    /**
     * The currently active [Scoreboard] selected from the highest-priority [Provider] entry, or `null`
     * if no entries exist or the winning entry explicitly hides the scoreboard.
     */
    public val scoreboard: Scoreboard<V>?
        get() = scoreboardEntry?.scoreboard

    /**
     * An immutable snapshot of all [Provider] instances currently hiding the scoreboard for this viewer.
     */
    public val hidingProviders: Set<Provider>

    /**
     * Whether the scoreboard is currently hidden for this viewer by at least one active [hideScoreboard]
     * request.
     */
    public val isScoreboardHidden: Boolean
        get() = hidingProviders.isNotEmpty()

    /**
     * Registers or updates the scoreboard entry for [provider] using [Priority.Normal].
     * Delegates to the priority-aware [setScoreboard] overload.
     *
     * @param scoreboard The [Scoreboard] to display when this entry is selected, or `null` to explicitly
     * hide the scoreboard even if lower-priority entries exist. Use [removeScoreboard] to clear the entry.
     * @param provider The [Provider] owning this scoreboard entry.
     */
    public fun setScoreboard(scoreboard: Scoreboard<V>?, provider: Provider): Unit = setScoreboard(
        scoreboard, provider, Priority.Normal
    )

    /**
     * Registers or updates the scoreboard entry for [provider] with the given [priority].
     *
     * When multiple entries exist, the highest-[Priority] entry wins; ties are broken by the most
     * recently set entry.
     *
     * @param scoreboard The [Scoreboard] to display when this entry is selected, or `null` to explicitly
     * hide the scoreboard even if lower-priority entries exist. Use [removeScoreboard] to clear the entry.
     * @param provider The [Provider] owning this scoreboard entry.
     * @param priority The [Priority] level assigned to this entry.
     */
    public fun setScoreboard(scoreboard: Scoreboard<V>?, provider: Provider, priority: Priority)

    /**
     * Retrieves the [Scoreboard] currently registered for [provider].
     *
     * @param provider The [Provider] whose entry to inspect.
     * @return The [Scoreboard] set for [provider], or `null` if no entry exists or the entry explicitly
     * hides the scoreboard.
     */
    public fun getScoreboard(provider: Provider): Scoreboard<V>?

    /**
     * Removes the scoreboard entry and associated priority registered for [provider].
     *
     * @param provider The [Provider] whose entry to remove.
     * @return The removed [Scoreboard], or `null` if no entry existed or the entry explicitly hid the
     * scoreboard.
     */
    public fun removeScoreboard(provider: Provider): Scoreboard<V>?

    /**
     * Updates the [Priority] of an existing scoreboard entry for [provider]. Has no effect if [provider]
     * has no registered entry.
     *
     * @param priority The new [Priority] to assign, or `null` to reset the entry to [Priority.Normal].
     * @param provider The [Provider] whose entry priority to update.
     */
    public fun setPriority(priority: Priority?, provider: Provider)

    /**
     * Retrieves the [Priority] of the scoreboard entry registered for [provider].
     *
     * @param provider The [Provider] whose entry priority to retrieve.
     * @return The entry's [Priority], or `null` if [provider] has no registered entry.
     */
    public fun getPriority(provider: Provider): Priority?

    /**
     * Adds a hide request for [provider]. Hide requests are tracked per provider, so the scoreboard
     * remains hidden until every hiding provider calls [showScoreboard].
     *
     * @param provider The [Provider] requesting to hide the scoreboard.
     * @return `true` if a new hide request was added, `false` if [provider] was already hiding the scoreboard.
     */
    public fun hideScoreboard(provider: Provider): Boolean

    /**
     * Removes the hide request previously registered by [provider]. The scoreboard becomes visible again
     * only once no hide requests remain.
     *
     * @param provider The [Provider] clearing its hide request.
     * @return `true` if [provider] had an active hide request that was removed, `false` otherwise.
     */
    public fun showScoreboard(provider: Provider): Boolean

    /**
     * Checks whether [provider] currently has an active hide request on this viewer.
     *
     * @param provider The [Provider] to check.
     * @return `true` if [provider] is currently hiding the scoreboard, `false` otherwise.
     */
    public fun isHidingScoreboard(provider: Provider): Boolean
}
