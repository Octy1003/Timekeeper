// AGP 9 has built-in Kotlin, so org.jetbrains.kotlin.android is intentionally not applied.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10" apply false
}
