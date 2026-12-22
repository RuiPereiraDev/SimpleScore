package com.r4g3baby.simplescore.bukkit

import com.r4g3baby.simplescore.BukkitPlugin
import com.r4g3baby.simplescore.api.scoreboard.Scoreboard
import com.r4g3baby.simplescore.api.scoreboard.data.Priority
import com.r4g3baby.simplescore.api.scoreboard.data.Viewer
import com.r4g3baby.simplescore.bukkit.command.MainCmd
import com.r4g3baby.simplescore.bukkit.config.MainConfig
import com.r4g3baby.simplescore.bukkit.hooks.PapiExpansion
import com.r4g3baby.simplescore.bukkit.listener.LuckPermsListener
import com.r4g3baby.simplescore.bukkit.listener.PlayerListener
import com.r4g3baby.simplescore.bukkit.protocol.ChannelInjector
import com.r4g3baby.simplescore.bukkit.protocol.legacy.LegacyProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.modern.ModernProtocolHandler
import com.r4g3baby.simplescore.bukkit.protocol.modern.TeamsProtocolHandler
import com.r4g3baby.simplescore.bukkit.scoreboard.ScoreboardTask
import com.r4g3baby.simplescore.bukkit.scoreboard.VarReplacer
import com.r4g3baby.simplescore.bukkit.util.ServerVersion
import com.r4g3baby.simplescore.bukkit.worldguard.WorldGuardAPI
import com.r4g3baby.simplescore.core.BaseManager
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class BukkitManager(private val plugin: BukkitPlugin) : BaseManager<Player, YamlConfiguration>(plugin) {
    override val varReplacer = VarReplacer(plugin)

    private val protocolHandler = when {
        ServerVersion.isBelow(ServerVersion.aquaticUpdate) -> LegacyProtocolHandler()
        ServerVersion.isBelow(ServerVersion.trailsAndTailsUpdate.copy(build = 3)) -> TeamsProtocolHandler()
        else -> ModernProtocolHandler()
    }

    private var luckPermsListener: LuckPermsListener? = null
    private var papiExpansion: PapiExpansion? = null

    override fun onEnable() {
        super.onEnable()

        plugin.getCommand(plugin.name)?.executor = MainCmd(plugin)
        plugin.server.pluginManager.registerEvents(PlayerListener(this), plugin)

        if (plugin.server.pluginManager.isPluginEnabled("LuckPerms")) {
            try {
                luckPermsListener = LuckPermsListener(plugin)
            } catch (ex: IllegalStateException) {
                plugin.logger.warning("Failed to hook into LuckPerms: ${ex.message}")
            }
        }

        if (varReplacer.usePlaceholderAPI) {
            papiExpansion = PapiExpansion(plugin).also { it.register() }
        }

        if (config.scoreboardTaskAsync) plugin.scheduler.runTaskTimerAsync(
            20L, config.taskUpdateTime, ScoreboardTask(this, protocolHandler)
        ) else plugin.scheduler.runTaskTimer(
            20L, config.taskUpdateTime, ScoreboardTask(this, protocolHandler)
        )
    }

    override fun onDisable() {
        luckPermsListener?.close()
        luckPermsListener = null

        papiExpansion?.unregister()
        papiExpansion = null

        HandlerList.unregisterAll(plugin)

        clearViewers()
        protocolHandler.clearObjectives()
        ChannelInjector.clearChannels()

        worldScoreboardsCache.clear()

        super.onDisable()
    }

    override lateinit var config: MainConfig
        private set

    override fun loadConfiguration() {
        config = MainConfig(plugin)
        super.loadConfiguration()

        // Clear world scoreboard cache
        worldScoreboardsCache.clear()

        // Refresh player scoreboards
        plugin.server.onlinePlayers.forEach { player ->
            plugin.scheduler.runEntityTask(player) {
                if (!player.isOnline) return@runEntityTask

                val viewer = getOrCreateViewer(player)
                viewer.getScoreboard(plugin.provider)?.let { forcedScoreboard ->
                    val scoreboard = getScoreboard(forcedScoreboard.name)
                    if (scoreboard != null) {
                        viewer.setScoreboard(scoreboard, plugin.provider, Priority.Highest)
                    } else viewer.removeScoreboard(plugin.provider)
                }

                updateViewerWorldScoreboard(viewer, player.world)
                updateViewerRegionScoreboard(viewer, player.location)
            }
        }
    }

    override fun addScoreboard(scoreboard: Scoreboard<Player>): Scoreboard<Player>? {
        return super.addScoreboard(scoreboard).also {
            worldScoreboardsCache.clear()
        }
    }

    override fun removeScoreboard(scoreboard: Scoreboard<Player>): Scoreboard<Player>? {
        return super.removeScoreboard(scoreboard)?.also {
            worldScoreboardsCache.clear()
        }
    }

    internal fun getOrCreateViewer(player: Player): Viewer<Player> {
        return getOrCreateViewer(player.uniqueId, player)
    }

    internal fun removeViewer(player: Player): Viewer<Player>? {
        return removeViewer(player.uniqueId)
    }

    override fun removeViewer(uniqueID: UUID): Viewer<Player>? {
        return super.removeViewer(uniqueID)?.also { viewer ->
            val player = viewer.playerRef.get()
            if (player != null) {
                try {
                    protocolHandler.removeObjective(player)
                } finally {
                    ChannelInjector.removeChannel(player)
                }
            } else {
                protocolHandler.clearObjective(uniqueID)
            }
        }
    }

    private val worldProvider = plugin.provider.withContext("world")
    internal fun updateViewerWorldScoreboard(viewer: Viewer<Player>, world: World) {
        val player = viewer.playerRef.get() ?: return
        val scoreboards = getForWorld(world)
        if (scoreboards.isNotEmpty()) {
            val scoreboard = scoreboards.firstOrNull { it.canSee(player, varReplacer) }
            viewer.setScoreboard(scoreboard, worldProvider, Priority.Low)
        } else viewer.removeScoreboard(worldProvider)
    }

    private val regionProvider = plugin.provider.withContext("region")
    internal fun updateViewerRegionScoreboard(viewer: Viewer<Player>, location: Location) {
        val player = viewer.playerRef.get() ?: return
        val scoreboards = WorldGuardAPI.getScoreboardFlag(player, location)
        if (scoreboards.isNotEmpty()) {
            val scoreboard = scoreboards.mapNotNull { getScoreboard(it) }.firstOrNull { it.canSee(player, varReplacer) }
            viewer.setScoreboard(scoreboard, regionProvider, Priority.Normal)
        } else viewer.removeScoreboard(regionProvider)
    }

    // Accessed concurrently from region threads via PlayerMoveEvent on Folia
    private val worldScoreboardsCache = ConcurrentHashMap<String, List<Scoreboard<Player>>>()
    private fun getForWorld(world: World): List<Scoreboard<Player>> {
        return worldScoreboardsCache.computeIfAbsent(world.name) {
            for ([predicate, scoreboards] in config.worlds) {
                if (predicate.test(world.name)) {
                    return@computeIfAbsent scoreboards.mapNotNull(::getScoreboard)
                }
            }
            emptyList()
        }
    }
}
