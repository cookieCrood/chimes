package com.cookie.config

import com.google.gson.Gson
import java.io.File
import java.nio.file.Paths

object Config {
    val JAR_PATH = Paths.get("").toAbsolutePath().toString()

    lateinit var pythonProgram: String

    private class ConfigData(
        val python: String
    ) {
        override fun toString(): String {
            return "CONFIG: python: $python"
        }
    }

    fun load() {
        val configFile = File("$JAR_PATH/chimes-config.json")

        try {
            val config = Gson().fromJson(configFile.readText(Charsets.UTF_8), ConfigData::class.java)

            pythonProgram = config.python
        } catch (e: Exception) {
            error("Please create a valid chimes-config.json file | run the program with --cfg-help for help")
        }
    }
}