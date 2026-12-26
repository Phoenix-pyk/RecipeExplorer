// Top-level build file
buildscript {
    configurations.all {
        resolutionStrategy {
            force("org.jetbrains:annotations:13.0")
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("app.cash.sqldelight") version "2.4.1" apply false
}

subprojects {
    configurations.all {
        resolutionStrategy {
            force("org.jetbrains:annotations:13.0")
        }
    }
}