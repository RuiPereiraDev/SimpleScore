package com.r4g3baby.simplescore.bukkit.protocol

import com.r4g3baby.simplescore.bukkit.protocol.ChannelInjector.writePackets
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveScore
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveTitle
import com.r4g3baby.simplescore.bukkit.protocol.model.PlayerObjective
import org.bukkit.ChatColor
import org.bukkit.ChatColor.COLOR_CHAR
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ConcurrentHashMap

abstract class ProtocolHandler {
    protected val playerObjectives = ConcurrentHashMap<UUID, PlayerObjective>()

    fun getObjective(player: Player): PlayerObjective? {
        return playerObjectives[player.uniqueId]
    }

    fun syncScoreboard(player: Player, title: ObjectiveTitle, scores: Map<String, ObjectiveScore>, shouldApply: () -> Boolean = { true }) {
        playerObjectives.compute(player.uniqueId) { _, existing ->
            if (!shouldApply()) return@compute existing

            val channel = ChannelInjector.getChannel(player)
            if (channel === null || !channel.isActive) return@compute existing

            val packets = if (existing == null) {
                buildCreateObjectivePackets(player, title) + buildUpdateScoreboardPackets(player, null, title, scores)
            } else buildUpdateScoreboardPackets(player, existing, title, scores)

            if (packets.isEmpty()) {
                return@compute if (existing == null || (existing.title == title && existing.scores == scores)) {
                    existing
                } else PlayerObjective(title, scores.toMap())
            }

            if (!channel.writePackets(packets)) return@compute existing

            PlayerObjective(title, scores.toMap())
        }
    }

    fun removeObjective(player: Player): PlayerObjective? {
        var removed: PlayerObjective? = null
        var failure: Throwable? = null
        playerObjectives.compute(player.uniqueId) { _, existing ->
            removed = existing
            if (existing != null && player.isOnline) {
                val channel = ChannelInjector.getChannel(player)
                if (channel != null && channel.isActive) {
                    try {
                        channel.writePackets(buildRemoveObjectivePackets(player, existing))
                    } catch (ex: Throwable) {
                        failure = ex
                    }
                }
            }
            null
        }
        failure?.let { throw it }
        return removed
    }

    fun clearObjective(uniqueID: UUID): PlayerObjective? {
        var removed: PlayerObjective? = null
        playerObjectives.compute(uniqueID) { _, existing ->
            removed = existing
            null
        }
        return removed
    }

    fun clearObjectives() {
        playerObjectives.clear()
    }

    protected abstract fun buildCreateObjectivePackets(player: Player, title: ObjectiveTitle): List<WrappedPacket>

    protected abstract fun buildRemoveObjectivePackets(player: Player, playerObjective: PlayerObjective): List<WrappedPacket>

    protected abstract fun buildUpdateScoreboardPackets(
        player: Player, existing: PlayerObjective?, title: ObjectiveTitle, scores: Map<String, ObjectiveScore>
    ): List<WrappedPacket>

    protected fun getObjectiveName(player: Player): String {
        return "sb${player.uniqueId.toString().replace("-", "")}".substring(0..15)
    }

    protected fun identifierToName(identifier: String): String {
        return identifier.toCharArray().joinToString(COLOR_CHAR.toString(), COLOR_CHAR.toString(), "${COLOR_CHAR}r")
    }

    protected fun splitScoreLine(text: String, cutSuffix: Boolean = false): Pair<String, String> {
        var index = 16
        if (text.length > index) {
            // Prevent splitting normal color codes
            if (text.elementAt(index - 1) == COLOR_CHAR) index--

            // Prevent splitting hex color codes
            for (i in 1..6) {
                val newIndex = index - (i * 2)

                // This isn't a hex color code
                if (text.elementAt(newIndex) != COLOR_CHAR) break

                // Found start of hex color code
                if (text.elementAt(newIndex + 1) == 'x') {
                    index = newIndex
                    break
                }
            }

            val prefix = text.take(index)
            val lastColors = ChatColor.getLastColors(prefix)

            var suffix = lastColors + text.substring(index)
            if (cutSuffix && suffix.length > 16) {
                suffix = suffix.take(16)
            }

            return prefix to suffix
        }
        return text to ""
    }
}
