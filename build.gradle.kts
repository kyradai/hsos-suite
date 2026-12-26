plugins {
    id("com.android.application") version "9.3.1" apply false
    id("com.android.library") version "9.3.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
val hsosAppIds = listOf(
    "store",
    "phone",
    "messages",
    "contacts",
    "launcher",
    "settings",
    "keyboard",
    "camera",
    "setup",
    "clock",
    "calculator",
    "writer",
    "sheets",
    "slides",
    "pdf",
    "draw",
    "paint",
    "forms",
    "diagram",
    "notes",
    "tasks",
    "calendar",
    "journal",
    "scan",
    "reader",
    "templates",
    "fonts",
    "print",
    "files",
    "downloads",
    "archive",
    "share",
    "backup",
    "sync",
    "cloud",
    "gallery",
    "music",
    "video",
    "podcasts",
    "recorder",
    "photo",
    "audio",
    "comics",
    "browser",
    "mail",
    "rss",
    "translate",
    "chat",
    "meet",
    "calls",
    "nearby",
    "network",
    "wifi",
    "bluetooth",
    "vpn",
    "vault",
    "authenticator",
    "secure-notes",
    "encrypt",
    "privacy",
    "app-privacy",
    "private-browser",
    "security",
    "device",
    "storage",
    "battery",
    "sensors",
    "display",
    "apps",
    "diagnostics",
    "accessibility",
    "notifications",
    "emergency-info",
    "maps",
    "weather",
    "compass",
    "finance",
    "habits",
    "fitness",
    "health",
    "wallet",
    "home",
    "remote",
    "clipboard",
)
tasks.register("hsosSuite") {
    group = "verification"
    description = "Tests, lints, and assembles every HSOS app in one Gradle invocation."
    dependsOn(":android:app-host:testDebugUnitTest")
    dependsOn(":android:app-host:lintRelease")
    dependsOn(hsosAppIds.flatMap { id ->
        listOf(":apps:$id:testDebugUnitTest", ":apps:$id:lintRelease", ":apps:$id:assembleRelease")
    })
}


// Configure the same user-owned release identity for every Android application.
// Local builds remain unsigned unless all signing variables are supplied.
subprojects {
    plugins.withId("com.android.application") {
        val keystorePath = System.getenv("HSOS_KEYSTORE_FILE")
        val keystorePassword = System.getenv("HSOS_KEYSTORE_PASSWORD")
        val keyAlias = System.getenv("HSOS_KEY_ALIAS")
        val keyPassword = System.getenv("HSOS_KEY_PASSWORD")

        if (!keystorePath.isNullOrBlank() &&
            !keystorePassword.isNullOrBlank() &&
            !keyAlias.isNullOrBlank() &&
            !keyPassword.isNullOrBlank()
        ) {
            extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
                signingConfigs {
                    create("hsosRelease") {
                        storeFile = file(keystorePath)
                        storeType = "JKS"
                        storePassword = keystorePassword
                        this.keyAlias = keyAlias
                        this.keyPassword = keyPassword
                    }
                }
                buildTypes {
                    getByName("release") {
                        signingConfig = signingConfigs.getByName("hsosRelease")
                    }
                }
            }
        }
    }
}
