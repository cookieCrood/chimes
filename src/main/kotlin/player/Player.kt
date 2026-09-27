package com.cookie.player

import com.cookie.files.FileManager
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import java.io.File
import java.util.concurrent.CountDownLatch

object Player {

    private var initialized = false
    private var player: MediaPlayer? = null

    fun start() {
        if (initialized) return

        val latch = CountDownLatch(1)

        Platform.startup {
            initialized = true
            latch.countDown()
        }

        latch.await()
    }

    fun playSong(name: String) {
        start()

        val file = File(
            name
        )

        if (!file.exists()) {
            println("Song not found: ${file.absolutePath}")
            return
        }

        playMp3(file)
    }

    private fun playMp3(file: File) {
        Platform.runLater {

            player?.stop()
            player?.dispose()

            val media = Media(file.toURI().toString())

            player = MediaPlayer(media).apply {

                setOnReady {
                    play()
                }

                setOnError {
                    println("Playback error: ${error}")
                }
            }
        }
    }

    fun pause() {
        Platform.runLater {
            player?.pause()
        }
    }

    fun resume() {
        Platform.runLater {
            player?.play()
        }
    }

    fun stop() {
        Platform.runLater {
            player?.stop()
        }
    }


}