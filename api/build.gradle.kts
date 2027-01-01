plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.dokka)
    alias(libs.plugins.mavenPublish)
}

kotlin {
    explicitApi()
}

dokka {
    dokkaSourceSets.configureEach {
        includes.from("Module.md")
        reportUndocumented = true
    }
}

mavenPublishing {
    pom {
        name = "SimpleScore API"
        description = "Platform-agnostic public API for SimpleScore."
    }
}
