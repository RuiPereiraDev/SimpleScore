package com.r4g3baby.simplescore.bukkit.protocol.modern

import com.r4g3baby.simplescore.bukkit.protocol.ProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.WrappedPacket
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveScore
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveTitle
import com.r4g3baby.simplescore.bukkit.protocol.model.PlayerObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.chat.WrappedChatComponent
import com.r4g3baby.simplescore.bukkit.protocol.modern.chat.WrappedChatComponent.Companion.fromString
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedDisplayObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective.Mode
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateObjective.Type
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateScore
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateScore.Action
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateTeam
import com.r4g3baby.simplescore.bukkit.protocol.modern.packet.WrappedUpdateTeam.TeamMode
import org.bukkit.entity.Player

class TeamsProtocolHandler : ProtocolHandler() {
    private val emptyComponent = fromString("")

    override fun buildCreateObjectivePackets(player: Player, title: ObjectiveTitle): List<WrappedPacket> {
        val objectiveName = getObjectiveName(player)
        return listOf(
            WrappedUpdateObjective(objectiveName, Mode.CREATE, Type.INTEGER, fromString(title.text)),
            WrappedDisplayObjective(objectiveName, WrappedDisplayObjective.Position.SIDEBAR)
        )
    }

    override fun buildRemoveObjectivePackets(player: Player, playerObjective: PlayerObjective): List<WrappedPacket> {
        return buildList {
            add(WrappedUpdateObjective(getObjectiveName(player), Mode.REMOVE))

            playerObjective.scores.forEach { [identifier, _] ->
                add(WrappedUpdateTeam(identifierToName(identifier), TeamMode.REMOVE))
            }
        }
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
                val scoreName = identifierToName(identifier)
                val [_, text, value, _] = newScore

                val currentScore = existing?.scores?.get(identifier)
                if (currentScore != null) {
                    if (currentScore.text != text) {
                        val [prefix, suffix] = parseLine(text)
                        add(WrappedUpdateTeam(scoreName, TeamMode.UPDATE, emptyComponent, prefix, suffix))
                    }

                    if (value != currentScore.value) {
                        add(WrappedUpdateScore(scoreName, objectiveName, Action.UPDATE, value))
                    }

                    return@forEach
                }

                val [prefix, suffix] = parseLine(text)
                add(
                    WrappedUpdateTeam(
                        scoreName, TeamMode.CREATE, emptyComponent, prefix, suffix, listOf(scoreName)
                    )
                )
                add(WrappedUpdateScore(scoreName, objectiveName, Action.UPDATE, value))
            }

            existing?.scores?.forEach { [identifier, _] ->
                if (scores.containsKey(identifier)) return@forEach

                val scoreName = identifierToName(identifier)
                add(WrappedUpdateScore(scoreName, objectiveName, Action.REMOVE))
                add(WrappedUpdateTeam(scoreName, TeamMode.REMOVE))
            }
        }
    }

    private fun parseLine(line: String): Pair<WrappedChatComponent, WrappedChatComponent> {
        if (line.isEmpty()) return emptyComponent to emptyComponent

        val [prefix, suffix] = splitScoreLine(line)
        return fromString(prefix) to fromString(suffix)
    }
}
