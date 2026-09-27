package com.cookie.gui.download

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cookie.network.Downloader
import kotlinx.coroutines.delay

object DownloadQueue {

    @Composable
    fun Main (
        modifier: Modifier,
    ) {
        DownloadQueue(modifier)
    }

    @Composable
    fun DownloadQueue (
        modifier: Modifier,
    ) {
        var downloads by remember { mutableStateOf(listOf<Downloader.Download>()) }

        LaunchedEffect (null) {
            while (true) {
                downloads = Downloader.downloadQueue.toList()
                delay(250)
            }
        }

        Column (
            modifier = modifier
                .padding(16.dp)
        ) {
            downloads.forEach {
                DownloadItem(
                    it.playlistName,
                    it.done,
                    it.amount
                )

                Spacer (
                    Modifier
                        .height(16.dp)
                )
            }
        }
    }

    @Composable
    fun DownloadItem (
        playlistName: String,
        done: Int,
        amount: Int
    ) {
        val progress = if (amount > 0 || done == 0) {
            (done - 1).toFloat() / amount
        } else {
            0f
        }

        Column (
            Modifier
                .border(
                    2.dp,
                    Color.Gray,
                    RoundedCornerShape(8.dp)
                )
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            Text (
                text = if (playlistName == "") "One Song" else "Playlist: $playlistName"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${maxOf(done - 1, 0)}"
                )

                LinearProgressIndicator(
                    progress = progress,
                    color = Color.Green,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )

                Text(
                    text = if (amount == 0) "" else "$amount"
                )
            }


        }
    }
}