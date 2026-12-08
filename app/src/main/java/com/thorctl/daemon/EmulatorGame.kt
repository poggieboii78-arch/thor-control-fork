package com.thorctl.daemon

import android.net.Uri

/** Identifies a game only when a known emulator's Android task was launched with a ROM file. */
internal object EmulatorGame {
    data class Identity(val key: String, val name: String)

    private val disc = setOf("iso", "chd", "cso", "bin", "cue", "zso", "img", "m3u")
    private val switch = setOf("nsp", "xci", "nsz", "xcz")
    private val threeDs = setOf("3ds", "cci", "cxi", "cia")
    private val ds = setOf("nds", "dsi", "zip", "7z")
    private val dolphin = setOf("iso", "rvz", "gcm", "gcz", "ciso", "wbfs", "wia", "wad", "dol", "elf")
    private val flycast = setOf("gdi", "cdi", "chd", "cue", "bin", "zip", "7z")
    private val n64 = setOf("z64", "n64", "v64", "zip", "7z")
    private val emulationActivityPackages = setOf(
        "dev.eden.eden_emulator", "dev.eden.eden_emulator.nightly", "dev.igawa6.edenduo",
        "org.citron.citron_emu", "io.github.lime3ds.android", "org.azahar_emu.azahar",
        "org.citra.emu", "me.magnum.melonds", "me.magnum.melonds.nightly", "me.magnum.melondualds",
    )

    private val formats = buildMap<String, Set<String>> {
        for (pkg in listOf("com.armsx2", "com.armsx2.nightly", "com.armsx3", "xyz.aethersx2.android", "xyz.aethersx2.tturnip")) put(pkg, disc)
        for (pkg in listOf("dev.eden.eden_emulator", "dev.eden.eden_emulator.nightly", "dev.igawa6.edenduo", "org.citron.citron_emu")) put(pkg, switch)
        for (pkg in listOf("io.github.lime3ds.android", "org.azahar_emu.azahar", "org.citra.emu")) put(pkg, threeDs)
        for (pkg in listOf("me.magnum.melonds", "me.magnum.melonds.nightly", "me.magnum.melondualds")) put(pkg, ds)
        put("org.ppsspp.ppsspp", setOf("iso", "cso", "pbp", "chd"))
        put("org.ppsspp.ppssppgold", setOf("iso", "cso", "pbp", "chd"))
        put("org.dolphinemu.dolphinemu", dolphin)
        put("com.github.stenzek.duckstation", disc + setOf("pbp"))
        put("com.flycast.emulator", flycast)
        put("io.github.gopher64.gopher64", n64)
        put("info.cemu.cemu", setOf("wud", "wux", "wua", "rpx"))
        val retroArch = disc + switch + threeDs + ds + dolphin + flycast + n64 + setOf("gba", "gbc", "gb", "nes", "sfc", "smc", "md", "gen", "pce", "pbp")
        put("com.retroarch.aarch64", retroArch)
        put("com.retroarch", retroArch)
    }

    fun fromLaunch(pkg: String?, launchUri: String, activity: String? = null): Identity? {
        val packageName = pkg ?: return null
        val allowed = formats[packageName] ?: return null
        if (packageName in emulationActivityPackages && activity != null &&
            !activity.endsWith("EmulationActivity") && !activity.endsWith("EmulatorActivity")) return null
        if (launchUri.isBlank() || launchUri.any { it.isWhitespace() }) return null
        val uri = try { Uri.parse(launchUri) } catch (_: Exception) { return null }
        if (uri.scheme != "content" && uri.scheme != "file") return null
        val filename = uri.lastPathSegment.orEmpty().substringAfterLast('/')
        val extension = filename.substringAfterLast('.', "").lowercase()
        if (extension !in allowed) return null
        val name = filename.substringBeforeLast('.')
            .replace(Regex("\\s*\\((?:USA|Europe|Japan|World|En(?:,[A-Za-z]+)*)\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("(?:\\s*\\[(?:[0-9A-Fa-f]{16}|v\\d+|Base|Update|DLC|US|EU|JP|USA|EUR|JPN)\\])+$", RegexOption.IGNORE_CASE), "")
            .trim()
        if (name.isEmpty()) return null
        return Identity("$packageName|$launchUri", name)
    }
}
