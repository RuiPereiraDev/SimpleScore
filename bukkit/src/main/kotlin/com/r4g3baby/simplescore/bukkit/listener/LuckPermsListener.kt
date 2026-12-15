package com.r4g3baby.simplescore.bukkit.listener

import com.r4g3baby.simplescore.BukkitPlugin
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.event.EventSubscription
import net.luckperms.api.event.user.UserDataRecalculateEvent

class LuckPermsListener(private val plugin: BukkitPlugin) {
    private val manager = plugin.manager

    private val subscription: EventSubscription<UserDataRecalculateEvent> = LuckPermsProvider.get().eventBus.subscribe(
        plugin, UserDataRecalculateEvent::class.java
    ) { event ->
        if (!plugin.isEnabled) return@subscribe
        plugin.server.getPlayer(event.user.uniqueId)?.let { player ->
            plugin.scheduler.runEntityTask(player) {
                if (!player.isOnline) return@runEntityTask
                manager.getViewer(player.uniqueId)?.let { viewer ->
                    manager.updateViewerWorldScoreboard(viewer, player.world)
                    manager.updateViewerRegionScoreboard(viewer, player.location)
                }
            }
        }
    }

    fun close() {
        subscription.close()
    }
}
