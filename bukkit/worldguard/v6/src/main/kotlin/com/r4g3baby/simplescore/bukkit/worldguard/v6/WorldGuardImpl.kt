package com.r4g3baby.simplescore.bukkit.worldguard.v6

import com.r4g3baby.simplescore.bukkit.worldguard.IWorldGuard
import com.sk89q.worldguard.bukkit.WorldGuardPlugin
import com.sk89q.worldguard.protection.flags.SetFlag
import com.sk89q.worldguard.protection.flags.StringFlag
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException
import org.bukkit.Location
import org.bukkit.entity.Player

class WorldGuardImpl : IWorldGuard {
    private val worldGuardPlugin = WorldGuardPlugin.inst()

    private val scoreboardFlag: SetFlag<String>? = run {
        val registry = worldGuardPlugin.flagRegistry
        try {
            SetFlag("scoreboard", StringFlag("scoreboard")).also(registry::register)
        } catch (_: FlagConflictException) {
            @Suppress("UNCHECKED_CAST")
            registry.get("scoreboard") as? SetFlag<String>
        } catch (_: IllegalStateException) {
            @Suppress("UNCHECKED_CAST")
            registry.get("scoreboard") as? SetFlag<String>
        }
    }

    override fun getScoreboardFlag(player: Player, location: Location): List<String> {
        val flag = scoreboardFlag ?: return emptyList()
        val bukkitWorld = location.world ?: return emptyList()

        val regionManager = worldGuardPlugin.getRegionManager(bukkitWorld) ?: return emptyList()
        val applicableRegions = regionManager.getApplicableRegions(location)

        val wrappedPlayer = worldGuardPlugin.wrapPlayer(player)
        return applicableRegions?.queryValue(wrappedPlayer, flag)?.toList() ?: emptyList()
    }
}
