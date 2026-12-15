package com.r4g3baby.simplescore.bukkit.protocol.legacy

import com.r4g3baby.simplescore.bukkit.protocol.ProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.WrappedPacket
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedDisplayObjective
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedDisplayObjective.Position
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateObjective
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateObjective.Mode
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateObjective.Type
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateScore
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateScore.Action
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateTeam
import com.r4g3baby.simplescore.bukkit.protocol.legacy.packet.WrappedUpdateTeam.TeamMode
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveScore
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveTitle
import com.r4g3baby.simplescore.bukkit.protocol.model.PlayerObjective
import org.bukkit.entity.Player

open class LegacyProtocolHandler : ProtocolHandler() {
    override fun buildCreateObjectivePackets(player: Player, title: ObjectiveTitle): List<WrappedPacket> {
        val objectiveName = getObjectiveName(player)
        val titleText = title.text.take(32)
        return listOf(
            WrappedUpdateObjective(objectiveName, Mode.CREATE, Type.INTEGER, titleText),
            WrappedDisplayObjective(objectiveName, Position.SIDEBAR)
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
                val titleText = title.text.take(32)
                add(WrappedUpdateObjective(objectiveName, Mode.UPDATE, Type.INTEGER, titleText))
            }

            scores.forEach { [identifier, newScore] ->
                val scoreName = identifierToName(identifier)
                val [_, text, score, _] = newScore

                val currentScore = existing?.scores?.get(identifier)
                if (currentScore != null) {
                    if (currentScore.text != text) {
                        val [prefix, suffix] = splitScoreLine(text, true)
                        add(WrappedUpdateTeam(scoreName, TeamMode.UPDATE, "", prefix, suffix))
                    }

                    if (score != currentScore.value) {
                        add(WrappedUpdateScore(objectiveName, scoreName, Action.UPDATE, score))
                    }

                    return@forEach
                }

                val [prefix, suffix] = splitScoreLine(text, true)
                add(WrappedUpdateTeam(scoreName, TeamMode.CREATE, "", prefix, suffix, listOf(scoreName)))
                add(WrappedUpdateScore(objectiveName, scoreName, Action.UPDATE, score))
            }

            existing?.scores?.forEach { [identifier, _] ->
                if (scores.containsKey(identifier)) return@forEach

                val scoreName = identifierToName(identifier)
                add(WrappedUpdateScore(objectiveName, scoreName, Action.REMOVE))
                add(WrappedUpdateTeam(scoreName, TeamMode.REMOVE))
            }
        }
    }
}
