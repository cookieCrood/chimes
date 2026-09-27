package com.cookie.network

import com.cookie.config.Config
import com.cookie.files.FileManager
import java.nio.file.Paths
import java.util.LinkedList
import java.util.Queue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.cookie.gui.notification.NotificationManager
import com.cookie.gui.notification.Notifier
import com.cookie.player.SoundEffects

object Downloader {
    val downloadingItemRegex = Regex("""Downloading item (\d+) of (\d+)""")

    class Download (
        val youtubeUrl: String,
        val quality: SongQuality = SongQuality.LOW,
        val onFinished: () -> Unit = {},
        val onError: (e: Exception) -> Unit = {},
        val playlistName: String = ""
    ) {
        var done by mutableStateOf(0)
        var amount by mutableStateOf(0)

        fun updateState (done: Int, amount: Int) {
            this.done = done
            this.amount = amount
        }
    }

    var isDownloading = false
    var downloadQueue: Queue<Download> = LinkedList()
    var currentDownload: Download? = null

    fun getPython(): String {
        val python = ProcessBuilder("which", Config.pythonProgram)
            .start()
            .inputStream
            .bufferedReader()
            .readText()
            .trim()

        return python
    }

    fun addToDownloadQueue (download: Download) {
        downloadQueue.add(download)

        if (downloadQueue.size == 1) download()
    }

    private fun download() {
        if (downloadQueue.isEmpty()) return

        val download = downloadQueue.first()

        try {
            if (isDownloading) error("Is downloading already")

            isDownloading = true

            NotificationManager.notify(
                Notifier.DOWNLOADER,
                "Started downloading an item"
            )

            val playlistName = download.playlistName

            val outputDirectory = Paths.get(FileManager.getSongDirectory() + if (playlistName.isEmpty()) playlistName else "/$playlistName")

            val outputTemplate = outputDirectory
                .resolve("%(title)s.%(ext)s")
                .toString()



            val process = ProcessBuilder(
                getPython(),
                "-m", "yt_dlp",

                "--extract-audio",

                "--audio-format", "mp3",
                "--audio-quality", download.quality.value,

                "--postprocessor-args", "ffmpeg:-af loudnorm=I=-14:TP=-1.5:LRA=11",

                "--no-overwrites",

                "--sleep-requests", "1",
                "--sleep-interval", "5",
                "--max-sleep-interval", "10",

                "--output", outputTemplate,

                download.youtubeUrl
            )
                .redirectErrorStream(true)
                .start()

            process.inputStream.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    println(line)

                    val match = downloadingItemRegex.find(line)

                    if (match != null) {
                        val done = match.groupValues[1].toInt()
                        val amount = match.groupValues[2].toInt()

                        download.updateState(done, amount)
                    }
                }
            }

            SoundEffects.play("downloaded.mp3")
            download.onFinished()


        } catch (e: Exception) {
            download.onError(e)
        }

        isDownloading = false
        downloadQueue.remove()
        download()
    }

    fun getPlaylistLength(playlistUrl: String): Int {
        val process = ProcessBuilder(
            getPython(),
            "-m", "yt_dlp",
            "--flat-playlist",
            "--print", "%(id)s",
            "--skip-download",
            playlistUrl
        )
            .redirectErrorStream(false)
            .start()

        val stdout = process.inputStream
            .bufferedReader()
            .readLines()

        val stderr = process.errorStream
            .bufferedReader()
            .readText()

        val exitCode = process.waitFor()

        if (exitCode != 0) {
            throw RuntimeException(
                "yt-dlp failed with exit code $exitCode\n$stderr"
            )
        }

        return stdout.count { it.isNotBlank() }
    }
}