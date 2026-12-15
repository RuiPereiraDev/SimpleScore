package com.r4g3baby.simplescore.bukkit.listener

import com.r4g3baby.simplescore.bukkit.BukkitManager
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.*

class PlayerListener(private val manager: BukkitManager) : Listener {
    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerJoin(e: PlayerJoinEvent) {
        val viewer = manager.getOrCreateViewer(e.player)
        manager.updateViewerWorldScoreboard(viewer, e.player.world)
        manager.updateViewerRegionScoreboard(viewer, e.player.location)
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerQuit(e: PlayerQuitEvent) {
        manager.removeViewer(e.player)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlayerKick(e: PlayerKickEvent) {
        manager.removeViewer(e.player)
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerChangedWorld(e: PlayerChangedWorldEvent) {
        manager.getViewer(e.player.uniqueId)?.let { viewer ->
            manager.updateViewerWorldScoreboard(viewer, e.player.world)
            manager.updateViewerRegionScoreboard(viewer, e.player.location)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlayerMove(e: PlayerMoveEvent) {
        val from = e.from ?: return
        val to = e.to ?: return

        if (from.blockX == to.blockX && from.blockY == to.blockY && from.blockZ == to.blockZ) return

        manager.getViewer(e.player.uniqueId)?.let { viewer ->
            manager.updateViewerWorldScoreboard(viewer, to.world)
            manager.updateViewerRegionScoreboard(viewer, to)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlayerTeleport(e: PlayerTeleportEvent) {
        val to = e.to ?: return

        manager.getViewer(e.player.uniqueId)?.let { viewer ->
            if (e.from?.world != to.world) {
                manager.updateViewerWorldScoreboard(viewer, to.world)
            }
            manager.updateViewerRegionScoreboard(viewer, to)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerRespawn(e: PlayerRespawnEvent) {
        val respawnLocation = e.respawnLocation ?: return

        manager.getViewer(e.player.uniqueId)?.let { viewer ->
            manager.updateViewerWorldScoreboard(viewer, respawnLocation.world)
            manager.updateViewerRegionScoreboard(viewer, respawnLocation)
        }
    }
}
