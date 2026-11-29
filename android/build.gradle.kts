// Top-level build file declaring shared plugin versions once so Gradle loads
// the Kotlin/Android/KSP plugins in a single classloader across subprojects.
plugins {
    id("com.android.application") version "9.4.0" apply false
    id("org.jetbrains.kotlin.jvm") version "2.4.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
    id("com.google.devtools.ksp") version "2.3.12" apply false
}