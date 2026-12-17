package com.natzxdev.oritylauncher.utils.settings

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.natzxdev.oritylauncher.path.PathManager
import java.io.File

class MobileGluesConfig private constructor(private var isInitializing: Boolean) {

    constructor() : this(false)

    private val _settings = mutableMapOf<String, Int>()

    /** Nilai non-angka dari config.json (mis. "multidrawOrder" di MobileGlues 2.0+), dipertahankan apa adanya. */
    private val _extras = linkedMapOf<String, JsonElement>()

    val allKeys: Set<String> get() = _settings.keys

    fun get(key: String, default: Int = 0): Int = _settings[key] ?: default
    fun set(key: String, value: Int) {
        if (_settings[key] != value) {
            _settings[key] = value
            saveIfReady()
        }
    }

    fun getString(key: String): String? =
        (_extras[key] as? com.google.gson.JsonPrimitive)?.takeIf { it.isString }?.asString

    /** [value] null menghapus kunci. Tidak langsung menyimpan; panggil [save]. */
    fun setString(key: String, value: String?) {
        if (value == null) _extras.remove(key) else _extras[key] = com.google.gson.JsonPrimitive(value)
    }

    fun remove(key: String) {
        _settings.remove(key)
        _extras.remove(key)
    }

    fun setAll(map: Map<String, Int>) {
        _settings.putAll(map)
    }

    private fun saveIfReady() {
        if (!isInitializing) save()
    }

    fun save() {
        runCatching {
            val configFile = File(CONFIG_FILE_PATH)
            configFile.parentFile?.mkdirs()
            val root = JsonObject()
            _extras.forEach { (k, v) -> root.add(k, v) }
            _settings.forEach { (k, v) -> root.addProperty(k, v) }
            configFile.writeText(Gson().toJson(root))
        }
    }

    companion object {
        private const val CONFIG_SUBDIR = "MG"
        private const val CONFIG_FILE = "config.json"

        val CONFIG_FILE_PATH: String
            get() = "${PathManager.DIR_GAME.absolutePath}/$CONFIG_SUBDIR/$CONFIG_FILE"

        fun load(): MobileGluesConfig? {
            val configFile = File(CONFIG_FILE_PATH)
            if (!configFile.exists()) return null

            val configStr = runCatching { configFile.readText() }.getOrNull() ?: return null

            return runCatching {
                val obj: JsonObject = JsonParser.parseString(configStr).asJsonObject
                val config = MobileGluesConfig(isInitializing = true)
                config.applyFromJson(obj)
                config.isInitializing = false
                config
            }.getOrNull()
        }

        private fun MobileGluesConfig.applyFromJson(obj: JsonObject) {
            for (key in obj.keySet()) {
                val element = obj.get(key)
                val primitive = element.takeIf { it.isJsonPrimitive }?.asJsonPrimitive
                if (primitive != null && primitive.isNumber) {
                    _settings[key] = primitive.asInt
                } else {
                    // String/boolean/objek: jangan gagal memuat dan jangan hilang saat disimpan.
                    _extras[key] = element
                }
            }
        }
    }
}
