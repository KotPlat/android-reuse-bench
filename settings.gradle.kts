pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories { google(); mavenCentral() }
}
rootProject.name = "android-reuse-bench"

// Shared by every approach: domain, fake data, validation. Not under test.
include(":core")

// View track. :views:common holds layouts and ViewModels, identical for all
// approaches, so the app modules differ only in how screens reuse behaviour.
include(":views:common")
include(":views:a-base-class")
include(":views:b-extensions")
include(":views:c-composition")
include(":views:d-mixins")

// Compose track. :compose:common holds the theme, routes and stateless UI
// pieces; each approach module owns its ViewModels and screen wiring.
include(":compose:common")
include(":compose:a-templates")
include(":compose:b-extensions")
include(":compose:c-composition")
include(":compose:d-mixins")
include(":benchmark")
