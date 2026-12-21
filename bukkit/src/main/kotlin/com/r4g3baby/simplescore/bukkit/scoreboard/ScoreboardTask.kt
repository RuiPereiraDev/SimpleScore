package com.r4g3baby.simplescore.bukkit.scoreboard

import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import com.r4g3baby.simplescore.bukkit.BukkitManager
import com.r4g3baby.simplescore.bukkit.protocol.ProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveScore
import com.r4g3baby.simplescore.bukkit.protocol.model.ObjectiveTitle
import org.bukkit.entity.Player
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Level

class ScoreboardTask(
    private val manager: BukkitManager,
    private val protocolHandler: ProtocolHandler
) : Runnable {
    private val emptyTitle = ObjectiveTitle("-1", "")
    private val running = AtomicBoolean(false)

    override fun run() {
        if (!running.compareAndSet(false, true)) return

        try {
            manager.scoreboards.forEach { scoreboard ->
                try {
                    scoreboard.tick()
                } catch (ex: Exception) {
                    manager.platform.getLogger().log(
                        Level.WARNING, "Failed to tick scoreboard ${scoreboard.name}", ex
                    )
                }
            }

            manager.viewers.forEach { viewer ->
                val player = viewer.playerRef.get()
                if (player == null || !player.isOnline) return@forEach

                try {
                    updateViewer(viewer, player)
                } catch (ex: Exception) {
                    manager.platform.getLogger().log(
                        Level.WARNING, "Failed to update scoreboard for player ${player.name}", ex
                    )
                }
            }
        } finally {
            running.set(false)
        }
    }

    private fun updateViewer(viewer: Viewer<Player>, player: Player) {
        val scoreboard = if (!viewer.isScoreboardHidden) viewer.scoreboard else null
        val playerObjective = protocolHandler.getObjective(player)
        if (scoreboard == null || !scoreboard.canSee(player, manager.varReplacer)) {
            if (playerObjective != null) protocolHandler.removeObjective(player)
            return
        }

        val title = scoreboard.getTitle(player, manager.varReplacer).let { line ->
            if (line == null) return@let emptyTitle

            val currentTitle = playerObjective?.title
            if (currentTitle == null || currentTitle.lineUID != line.uid || line.shouldRender()) {
                ObjectiveTitle(line.uid, line.currentText(player, manager.varReplacer))
            } else currentTitle
        }

        val scores = mutableMapOf<String, ObjectiveScore>()
        scoreboard.getScores(player, manager.varReplacer).forEach scoresForEach@{ scoreboardScore ->
            val value = scoreboardScore.getValueAsInteger(player, manager.varReplacer) ?: return@scoresForEach
            val line = scoreboardScore.getLine(player, manager.varReplacer) ?: return@scoresForEach

            val currentScore = playerObjective?.scores?.get(scoreboardScore.uid)
            val text = if (currentScore == null || currentScore.lineUID != line.uid || line.shouldRender()) {
                line.currentText(player, manager.varReplacer)
            } else currentScore.text

            scores[scoreboardScore.uid] = ObjectiveScore(line.uid, text, value, scoreboardScore.hideNumber)
        }

        protocolHandler.syncScoreboard(player, title, scores) {
            player.isOnline && manager.getViewer(player.uniqueId) === viewer
        }
    }
}
