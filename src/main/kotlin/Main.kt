package com.cookie

import androidx.compose.material.MaterialTheme
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.cookie.config.Config
import com.cookie.files.FileManager
import com.cookie.gui.GUI
import com.cookie.gui.notification.NotificationManager
import com.cookie.player.Player


object Main {
    val materialSymbols = FontFamily(
        Font(
            resource = "fonts/MaterialSymbolsRounded-Regular.ttf"
        )
    )
}

fun main(args: Array<String>) {
    when (args.size) {
        0 -> {
            run()
        }

        1 -> when (args[0]) {
            "--cfg-help" -> {
                println(
                    """
                    chimes-config.json:
                    
                    {
                        "data": "<folderLocation>",
                        "python": "<pythonName>"
                    }
                    """.trimIndent()
                )
            }
            "--muted" -> {
                run(false)
            }
        }
    }
}

fun run(loadPlayer: Boolean = true) {
    Config.load()
    FileManager.loadData()

    if (loadPlayer) Player.start()

    application {
        Window(
            onCloseRequest = {
                FileManager.saveData()
                exitApplication()
            },
            title = "Chimes"
        ) {
            MaterialTheme {

                GUI.Main()
                NotificationManager.NotificationManager()
            }
        }
    }
}