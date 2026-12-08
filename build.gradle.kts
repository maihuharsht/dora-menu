plugins {
    id("com.android.application") version "9.5.0" apply false
    // AGP 9.5 supplies built-in Kotlin; the Compose compiler plugin pins the matching KGP.
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
