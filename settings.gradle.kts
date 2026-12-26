pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "HSOSSuite"
include(
    ":android:core",
    ":android:design-system",
    ":apps:store",
    ":apps:calculator",
    ":apps:notes",
    ":apps:tasks",
)
