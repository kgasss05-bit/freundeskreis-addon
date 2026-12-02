// rootProject.name muss exakt dem Addon-Namespace entsprechen.
rootProject.name = "fkreis"

pluginManagement {
    repositories {
        maven("https://maven.laby.net/api/v1/maven/release/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
    plugins {
        id("net.labymod.labygradle.settings") version "0.11.0"
    }
}

plugins {
    id("net.labymod.labygradle.settings")
}

include(":api")
include(":core")
