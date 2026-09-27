package com.cookie.player

import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer

object SoundEffects {

    fun play (sfx: String) {
        Platform.runLater {
            val url = SoundEffects::class.java.getResource("/audio/$sfx")
                ?: error("SFX resource not found: $sfx")

            val media = Media(url.toExternalForm())
            val player = MediaPlayer(media)

            player.volume = 0.5

            player.setOnReady {
                player.play()
            }

            player.setOnEndOfMedia {
                player.dispose()
            }

            player.setOnError {
                println("SFX error: ${player.error}")
                player.dispose()
            }
        }
    }
}