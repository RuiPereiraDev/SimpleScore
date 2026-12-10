plugins {
    alias(libs.plugins.dokka)
    alias(libs.plugins.dokkaJavadoc)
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
