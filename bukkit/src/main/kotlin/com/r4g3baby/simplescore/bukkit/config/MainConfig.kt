package com.r4g3baby.simplescore.bukkit.config

import com.r4g3baby.simplescore.BukkitPlugin
import com.r4g3baby.simplescore.core.config.BaseMainConfig
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.Reader
import java.util.function.Predicate
import java.util.regex.Pattern
import java.util.regex.PatternSyntaxException

class MainConfig(private val plugin: BukkitPlugin) : BaseMainConfig<Player, YamlConfiguration>(plugin.dataFolder) {
    override val conditionsConfig = ConditionsConfig(plugin)
    override val scoreboardsConfig = ScoreboardsConfig(plugin, this)

    override val resourceName: String = "configs/main.yml"

    var taskUpdateTime: Long = 1
    var scoreboardTaskAsync: Boolean = true

    val worlds: Map<Predicate<String>, List<String>>
        field = LinkedHashMap<Predicate<String>, List<String>>()

    override fun parseConfigFile(reader: Reader?): YamlConfiguration {
        return if (reader != null) {
            YamlConfiguration.loadConfiguration(reader)
        } else YamlConfiguration()
    }

    override fun loadVariables(config: YamlConfiguration) {
        worlds.clear()

        version = config.getInt("version", version)
        language = config.getString("language", language)
        checkForUpdates = config.getBoolean("checkForUpdates", checkForUpdates)
        taskUpdateTime = config.getLong("taskUpdateTime", taskUpdateTime).coerceAtLeast(1)
        scoreboardTaskAsync = config.getBoolean("scoreboardTaskAsync", scoreboardTaskAsync)

        if (config.isConfigurationSection("worlds")) {
            val worldsSec = config.getConfigurationSection("worlds")
            worldsSec.getKeys(false).forEach { worldName ->
                val pattern = try {
                    Pattern.compile(worldName, Pattern.CASE_INSENSITIVE)
                } catch (ex: PatternSyntaxException) {
                    plugin.logger.warning("Invalid world regex pattern '$worldName': ${ex.description}")
                    return@forEach
                }

                worlds[pattern.asPredicate()] = when {
                    worldsSec.isString(worldName) -> listOf(worldsSec.getString(worldName))
                    worldsSec.isList(worldName) -> worldsSec.getStringList(worldName)
                    else -> emptyList()
                }
            }
        }
    }
}
