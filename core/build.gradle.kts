plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.dokka)
    alias(libs.plugins.mavenPublish)
}

dependencies {
    api(project(":api"))

    api(libs.semver)
}

val generateProjectInfo: TaskProvider<Task> = tasks.register("generateProjectInfo") {
    description = "Generates the ProjectInfo.kt source file with project metadata."

    val projectGroup = rootProject.group.toString()
    val projectName = rootProject.name
    val projectVersion = rootProject.version.toString()
    val bStatsBukkitId = rootProject.property("bStats.bukkit") as String
    val githubUser = rootProject.property("github.user") as String
    val githubRepo = rootProject.property("github.repo") as String

    inputs.properties(
        "projectGroup" to projectGroup,
        "projectName" to projectName,
        "projectVersion" to projectVersion,
        "bStatsBukkitId" to bStatsBukkitId,
        "githubUser" to githubUser,
        "githubRepo" to githubRepo
    )

    val outputDir = layout.buildDirectory.dir("generated/source/projectInfo/$projectGroup")
    outputs.dir(outputDir)

    doLast {
        val outputFile = outputDir.get().file("ProjectInfo.kt").asFile
        outputFile.parentFile.mkdirs()
        outputFile.writeText(
            """
                package $projectGroup

                import net.swiftzer.semver.SemVer

                object ProjectInfo {
                    const val NAME: String = "$projectName"
                    val VERSION: SemVer = SemVer.parse("$projectVersion")

                    const val BSTATS_BUKKIT_ID: Int = $bStatsBukkitId

                    const val DOWNLOAD_URL: String = "https://modrinth.com/plugin/simplescore"
                    const val GITHUB_USER: String = "$githubUser"
                    const val GITHUB_REPO: String = "$githubRepo"
                }
            """.trimIndent()
        )
    }
}

kotlin {
    sourceSets.main {
        kotlin.srcDir(generateProjectInfo)
    }
}

dokka {
    dokkaSourceSets.configureEach {
        includes.from("Module.md")

        perPackageOption {
            matchingRegex = "com\\.r4g3baby\\.simplescore\\.core\\.util(\\..*)?"
            suppress = true
        }
    }
}

mavenPublishing {
    pom {
        name = "SimpleScore Core"
        description = "Built-in platform-agnostic implementations for SimpleScore."
    }
}
