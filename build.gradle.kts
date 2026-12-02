import net.labymod.labygradle.common.internal.labymod.addon.model.AddonPermission

plugins {
    id("net.labymod.labygradle")
    id("net.labymod.labygradle.addon")
}

val versions = providers.gradleProperty("net.labymod.minecraft-versions").get().split(";")

group = "de.ulgu.fkreis"
version = providers.environmentVariable("VERSION").getOrElse("3.0.0")

labyMod {
    defaultPackageName = "de.ulgu.fkreis"

    minecraft {
        registerVersion(versions.toTypedArray()) {
            runs {
                getByName("client") {
                    devLogin = true
                }
            }
        }
    }

    addonInfo {
        namespace = "fkreis"
        displayName = "Freundeskreis"
        author = "Priester_Horst"
        description = "ULGU Software: profile cards, a sticker book, a notebook shelf with notes for every friend, friendship coins, a birthday calendar with HUD widget, name tag colours with a colour-effect shop, Vanish (hide any player just for yourself), a private diary with a leather cover you can dye, Blockmatch, a daily wheel of fortune and live song lyrics (widget, 3D text and cinematic)."
        // Das Addon nutzt nur die LabyMod-API (kein versionsspezifischer Code),
        // deshalb laeuft es auf allen LabyMod-Versionen von 1.21 bis 26.3.
        minecraftVersion = "1.21<*"
        version = rootProject.version.toString()
        // Eigene Dateien (Spielstand, Tagebuch, Statistik), Kopieren/Einfuegen im Tagebuch, Songtexte von lrclib.net,
        // Hintergrund-Threads (Speichern, Songtext laden, Song erkennen)
        permission(
            AddonPermission.FILE_SYSTEM,
            AddonPermission.CLIPBOARD,
            AddonPermission.EXTERNAL_SERVERS_GET,
            AddonPermission.BACKGROUND
        )
    }
}

subprojects {
    plugins.apply("net.labymod.labygradle")
    plugins.apply("net.labymod.labygradle.addon")

    group = rootProject.group
    version = rootProject.version

    extensions.findByType(JavaPluginExtension::class.java)?.apply {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
