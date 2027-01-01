import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinJvm
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import com.vanniktech.maven.publish.SourcesJar
import io.papermc.hangarpublishplugin.model.Platforms
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.plugins.DokkaHtmlPluginParameters
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import java.time.Year

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.dokka)
    alias(libs.plugins.shadow)
    alias(libs.plugins.hangar)
    alias(libs.plugins.minotaur)
    alias(libs.plugins.mavenPublish) apply false
}

group = "com.r4g3baby.simplescore"
version = "4.4.2-dev"

val githubUser = property("github.user") as String
val githubRepo = property("github.repo") as String
val githubUrl = "https://github.com/$githubUser/$githubRepo"
val gitRef = if (version.toString().endsWith("-dev")) "main" else "v$version"

dependencies {
    api(project("bukkit"))

    dokka(project(":api"))
    dokka(project(":core"))
}

dokka {
    dokkaPublications.html {
        includes.from("Module.md")
    }
}

subprojects {
    group = rootProject.group
    version = rootProject.version

    val moduleArtifactId = "${rootProject.name}-${path.replace(":", "-").drop(1)}".lowercase()

    plugins.withId("org.jetbrains.dokka") {
        extensions.configure<DokkaExtension> {
            moduleName = moduleArtifactId

            dokkaSourceSets.configureEach {
                val projectPath = projectDir.relativeTo(rootDir).invariantSeparatorsPath
                sourceLink {
                    localDirectory = layout.projectDirectory.dir("src/main/kotlin")
                    remoteUrl("$githubUrl/blob/$gitRef/$projectPath/src/main/kotlin")
                    remoteLineSuffix = "#L"
                }
            }
        }
    }

    plugins.withId("com.vanniktech.maven.publish.base") {
        extensions.configure<MavenPublishBaseExtension> {
            configure(
                KotlinJvm(
                    javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationHtml"),
                    sourcesJar = SourcesJar.Sources()
                )
            )

            coordinates(
                groupId = project.group.toString(),
                artifactId = moduleArtifactId,
                version = project.version.toString()
            )

            publishToMavenCentral(
                automaticRelease = true
            )
            signAllPublications()

            pom {
                url = githubUrl
                inceptionYear = "2018"

                licenses {
                    license {
                        name = "The MIT License"
                        url = "https://opensource.org/licenses/MIT"
                        distribution = "https://opensource.org/licenses/MIT"
                    }
                }

                developers {
                    developer {
                        id = githubUser
                        name = "Rui Pereira"
                        email = "me@ruipereira.dev"
                        url = "https://ruipereira.dev"
                    }
                }

                scm {
                    url = githubUrl
                    connection = "scm:git:git://github.com/$githubUser/$githubRepo.git"
                    developerConnection = "scm:git:ssh://git@github.com/$githubUser/$githubRepo.git"
                }
            }
        }

        plugins.withId("signing") {
            extensions.configure<SigningExtension> {
                isRequired = gradle.startParameter.taskNames.none {
                    it.contains("MavenLocal", ignoreCase = true)
                } || gradle.startParameter.taskNames.any {
                    it.contains("MavenCentral", ignoreCase = true)
                }
            }
        }
    }
}

allprojects {
    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(8)
        }
    }

    plugins.withId("org.jetbrains.dokka") {
        extensions.configure<DokkaExtension> {
            dokkaPublications.configureEach {
                failOnWarning = true
            }

            pluginsConfiguration.named<DokkaHtmlPluginParameters>("html") {
                homepageLink = githubUrl
                separateInheritedMembers = true
                footerMessage = "© 2018-${Year.now().value} Rui Pereira"
            }
        }
    }
}

tasks {
    jar { enabled = false }

    shadowJar {
        archiveFileName.set("${project.name}-${project.version}.jar")

        manifest {
            attributes["paperweight-mappings-namespace"] = "mojang"
        }

        val libs = "${project.group}.lib"
        relocate("net.swiftzer.semver", "$libs.semver")
        relocate("org.bstats", "$libs.bstats")

        relocate("org.jetbrains", "$libs.jetbrains")
        relocate("kotlin", "$libs.kotlin")

        from(file("LICENSE"))
        exclude("META-INF/**")

        minimize()
    }

    hangarPublish {
        publications.register("plugin") {
            apiKey = findProperty("hangar.token") as String? ?: System.getenv("HANGAR_TOKEN")
            id = property("hangar.project") as String?
            version = project.version as String
            channel = "Release"
            changelog = parseGitHubChangelog()

            platforms {
                register(Platforms.PAPER) {
                    jar.set(shadowJar.flatMap { it.archiveFile })
                    platformVersions = mapVersions("hangar.versions")
                }
            }

            pages {
                resourcePage(readme())
            }
        }
    }

    publishAllPublicationsToHangar.configure {
        dependsOn(syncAllPagesToHangar)
    }

    modrinth {
        token = findProperty("modrinth.token") as String? ?: System.getenv("MODRINTH_TOKEN")
        projectId = property("modrinth.project") as String?
        gameVersions = mapVersions("modrinth.versions")
        loaders = arrayListOf("bukkit", "spigot", "paper", "folia", "purpur")
        changelog = parseGitHubChangelog()

        uploadFile.set(shadowJar)

        syncBodyFrom = readme()
    }

    modrinth.configure {
        dependsOn(modrinthSyncBody)
    }
}

fun readme(): Provider<String> = provider {
    return@provider file("README.md").readText()
}

fun mapVersions(propertyName: String): Provider<List<String>> = provider {
    return@provider (property(propertyName) as String).split(",").map { it.trim() }
}

fun parseGitHubChangelog(): Provider<String> = provider {
    val changelog = System.getenv("GITHUB_CHANGELOG") ?: return@provider "(No changelog provided)"

    val userRegex = Regex("(?<!\\w)@([A-Za-z0-9-]+)")
    val pullRegex = Regex("https://github\\.com/[\\w-]+/[\\w-]+/pull/(\\d+)")
    val compareRegex = Regex("https://github\\.com/[\\w-]+/[\\w-]+/compare/([\\w\\.]+)")

    return@provider changelog.replace(userRegex) {
        val user = it.groupValues[1]
        "[@$user](https://github.com/$user)"
    }.replace(pullRegex) {
        val pr = it.groupValues[1]
        "[#$pr](${it.value})"
    }.replace(compareRegex) {
        val range = it.groupValues[1]
        "[$range](${it.value})"
    }
}
