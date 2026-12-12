package com.thorctl.daemon

import com.thorctl.shared.FanProfile
import com.thorctl.shared.GameOptions
import com.thorctl.shared.GamepadState
import com.thorctl.shared.LedState
import com.thorctl.shared.Proto
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Persistent daemon settings in /data/adb/thorctl/config.json (root-only directory). */
internal class ConfigStore(private val file: File) {
    var fanProfile: String = "smart"
    var adaptiveGpu: Boolean = false
    @Volatile
    var triggerHaptics = false
    val customProfiles = ArrayList<FanProfile>()
    var controller: String = Proto.TARGET_FREE
    val controllerLayouts = java.util.concurrent.ConcurrentHashMap<String, String>()
    val triggerModes = java.util.concurrent.ConcurrentHashMap<String, String>()
    val coolingModes = java.util.concurrent.ConcurrentHashMap<String, String>()
    var leds: LedState = LedState()
    var keepAccessibility: Boolean = true
    var lidProtection: Boolean = false
    var gameOptions: GameOptions = GameOptions()

    // Gamepad mode itself always starts off; how it connects is remembered.
    var gamepadTransport: String = GamepadState.USB
    var gamepadScreensOff: Boolean = true

    fun load() {
        try {
            if (!file.exists()) return
            val o = JSONObject(file.readText())
            fanProfile = o.optString("fanProfile", fanProfile)
            adaptiveGpu = o.optBoolean("adaptiveGpu", adaptiveGpu)
            triggerHaptics = o.optBoolean("triggerHaptics", false)
            customProfiles.clear()
            o.optJSONArray("customProfiles")?.let { arr ->
                for (i in 0 until arr.length()) customProfiles += FanProfile.fromJson(arr.getJSONObject(i))
            }
            controller = o.optString("controller", controller)
            controllerLayouts.clear()
            o.optJSONObject("controllerLayouts")?.let { layouts ->
                for (key in layouts.keys()) {
                    val style = layouts.optString(key)
                    if (style == "xbox" || style == "nintendo") controllerLayouts[key] = style
                }
            }
            triggerModes.clear()
            o.optJSONObject("triggerModes")?.let { modes ->
                for (key in modes.keys()) {
                    val mode = modes.optString(key)
                    if (mode in listOf("both", "analog", "digital")) triggerModes[key] = mode
                }
            }
            coolingModes.clear()
            o.optJSONObject("coolingModes")?.let { modes ->
                for (key in modes.keys()) {
                    val mode = modes.optString(key)
                    if (mode in listOf("off", "mild", "strong", "cpu_mild", "cpu_strong", "gpu_mild", "gpu_strong")) coolingModes[key] = mode
                }
            }
            leds = LedState.fromJson(o.optJSONObject("leds"))
            keepAccessibility = o.optBoolean("keepAccessibility", true)
            lidProtection = o.optBoolean("lidProtection", false)
            gameOptions = GameOptions.fromJson(o.optJSONObject("gameOptions"))
            o.optJSONObject("gamepad")?.let {
                gamepadTransport = it.optString("transport", gamepadTransport)
                gamepadScreensOff = it.optBoolean("screensOff", gamepadScreensOff)
            }
            logi("config loaded: fan=$fanProfile controller=$controller custom=${customProfiles.size}")
        } catch (e: Exception) {
            logw("config load failed, using defaults", e)
        }
    }

    @Synchronized
    fun save() {
        try {
            file.parentFile?.mkdirs()
            val o = JSONObject().apply {
                put("fanProfile", fanProfile)
                put("adaptiveGpu", adaptiveGpu)
                put("triggerHaptics", triggerHaptics)
                put("customProfiles", JSONArray().apply { customProfiles.forEach { put(it.toJson()) } })
                put("controller", controller)
                put("controllerLayouts", JSONObject().apply {
                    controllerLayouts.forEach { (pkg, style) -> put(pkg, style) }
                })
                put("triggerModes", JSONObject().apply {
                    triggerModes.forEach { (pkg, mode) -> put(pkg, mode) }
                })
                put("coolingModes", JSONObject().apply {
                    coolingModes.forEach { (pkg, mode) -> put(pkg, mode) }
                })
                put("leds", leds.toJson())
                put("keepAccessibility", keepAccessibility)
                put("lidProtection", lidProtection)
                put("gameOptions", gameOptions.toJson())
                put("gamepad", JSONObject().put("transport", gamepadTransport).put("screensOff", gamepadScreensOff))
            }
            val tmp = File(file.path + ".tmp")
            tmp.writeText(o.toString(2))
            tmp.renameTo(file)
        } catch (e: Exception) {
            logw("config save failed", e)
        }
    }

    fun allProfiles(): List<FanProfile> = FanProfile.BUILTINS + customProfiles

    fun profile(id: String): FanProfile? = allProfiles().firstOrNull { it.id == id }
}
