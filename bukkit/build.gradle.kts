import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    alias(libs.plugins.kotlin)
}

dependencies {
    api(project(":core"))
    implementation(project(":bukkit:worldguard"))

    compileOnly(libs.bukkit)
    compileOnly(libs.netty)
    compileOnly(libs.papi)
    compileOnly(libs.luckperms)
    compileOnly(libs.adventureMiniMessage)
    compileOnly(libs.adventureSerializer)

    implementation(libs.bStatsBukkit)
}

tasks {
    processResources {
        val tokens = mapOf(
            "name" to rootProject.name,
            "version" to rootProject.version.toString(),
            "package" to rootProject.group.toString(),
            "description" to "A simple animated scoreboard plugin for your server.",
            "website" to "https://ruipereira.dev"
        )
        inputs.properties(tokens)

        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            filter<ReplaceTokens>("tokens" to tokens)
        }
    }
}
