plugins {
    alias(libs.plugins.dokka)
}

kotlin {
    explicitApi()
}

dokka {
    dokkaSourceSets.configureEach {
        includes.from("Module.md")
    }
}
