package com.r4g3baby.simplescore.bukkit.protocol.modern

import com.r4g3baby.simplescore.bukkit.protocol.ProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.WrappedPacket
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveScore
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveTitle
import com.r4g3baby.simplescore.bukkit.protocol.model.PlayerObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.chat.WrappedChatComponent.Companion.fromString
import com.r4g3baby.simplescore.bukkit.protocol.modern.chat.numbers.WrappedNumberFormat
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedDisplayObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedDisplayObjective.Position
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedResetScore
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective.Mode
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective.Type
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateScore
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateScore.Action
import org.bukkit.entity.Player

class ModernProtocolHandler : ProtocolHandler() {
    override fun buildCreateObjectivePackets(player: Player, title: ObjectiveTitle): List<WrappedPacket> {
        val objectiveName = getObjectiveName(player)
        return listOf(
            WrappedUpdateObjective(objectiveName, Mode.CREATE, Type.INTEGER, fromString(title.text)),
            WrappedDisplayObjective(objectiveName, Position.SIDEBAR)
        )
    }

    override fun buildRemoveObjectivePackets(player: Player, playerObjective: PlayerObjective): List<WrappedPacket> {
        return listOf(WrappedUpdateObjective(getObjectiveName(player), Mode.REMOVE))
    }

    override fun buildUpdateScoreboardPackets(
        player: Player, existing: PlayerObjective?, title: ObjectiveTitle, scores: Map<String, ObjectiveScore>
    ): List<WrappedPacket> {
        return buildList {
            val objectiveName = getObjectiveName(player)

            if (existing != null && existing.title.text != title.text) {
                add(WrappedUpdateObjective(objectiveName, Mode.UPDATE, Type.INTEGER, fromString(title.text)))
            }

            scores.forEach { [identifier, newScore] ->
                val [_, text, value, hideNumber] = newScore

                val currentScore = existing?.scores?.get(identifier)
                if (currentScore == newScore) {
                    return@forEach
                }

                val displayName = fromString(text)
                val numberFormat = if (hideNumber) WrappedNumberFormat.blankFormat else null

                add(
                    WrappedUpdateScore(identifier, objectiveName, Action.UPDATE, value, displayName, numberFormat)
                )
            }

            existing?.scores?.forEach { [identifier, _] ->
                if (scores.containsKey(identifier)) return@forEach
                add(WrappedResetScore(identifier, objectiveName))
            }
        }
    }
}
