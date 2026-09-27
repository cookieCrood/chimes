package com.cookie.gui.songBar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cookie.files.FileManager
import com.cookie.gui.notification.NotificationManager
import com.cookie.gui.notification.Notifier
import com.cookie.network.Downloader
import com.cookie.network.SongQuality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

object AddSongOverlay {

    @Composable
    fun Main (
        showDialog: Boolean,
        onDismissRequest: () -> Unit
    ) {
        Overlay(showDialog, onDismissRequest)
    }

    @Composable
    fun Overlay (
        showDialog: Boolean,
        onDismissRequest: () -> Unit
    ) {
        var urlValue by remember { mutableStateOf("") }
        var canSubmit by remember { mutableStateOf(false) }
        var isPlaylist by remember { mutableStateOf(false) }

        var playlistName by remember { mutableStateOf("") }

        val dismiss = {
            onDismissRequest()

            urlValue = ""
        }

        if (showDialog) {
            Dialog(
                onDismissRequest = dismiss
            ) {
                Box (
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .width(400.dp)
                        .background(Color.White)
                        .border(
                            2.dp,
                            Color.Gray,
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = "Add Songs",
                            fontSize = 24.sp
                        )

                        Text(
                            text = "Paste a youtube video or playlist link to start downloading"
                        )

                        Spacer(
                            Modifier.height(32.dp)
                        )

                        Row (

                        ) {
                            SongBar.SongSearchField(
                                Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                urlValue,
                                "URL",
                                {
                                    urlValue = it

                                    if (!urlValue.isEmpty()) {
                                        canSubmit = true
                                    }

                                    isPlaylist = urlValue.contains("playlist")
                                }
                            )

                            Spacer(
                                Modifier
                                    .width(16.dp)
                            )

                            IconButton(
                                modifier = Modifier
                                    .height(48.dp)
                                    .width(48.dp)
                                    .border(
                                        width = 2.dp,
                                        color = Color.Gray,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                enabled = canSubmit,

                                onClick = {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        launch {
                                            val url = urlValue
                                            dismiss()

                                            if (isPlaylist) {
                                                Downloader.addToDownloadQueue(
                                                    Downloader.Download(
                                                        url,
                                                        SongQuality.MAX,
                                                        {
                                                            NotificationManager.notify(Notifier.DOWNLOADER, "Finished downloading an item")
                                                        },
                                                        { e ->
                                                            println(e)
                                                            NotificationManager.notify(Notifier.DOWNLOADER, "Download interrupted by error: ${e}. Investigate in the command line")
                                                        },
                                                        playlistName
                                                    )
                                                )

                                                return@launch
                                            }

                                            Downloader.addToDownloadQueue(
                                                Downloader.Download (
                                                    url,
                                                    SongQuality.MAX,
                                                    {
                                                        NotificationManager.notify(Notifier.DOWNLOADER, "Finished downloading an item")
                                                    },
                                                    { e ->
                                                        println(e)
                                                        NotificationManager.notify(Notifier.DOWNLOADER, "Download interrupted by error: ${e}. Investigate in the command line")
                                                    }
                                                )
                                            )
                                        }
                                    }
                                },
                                content = { Icon(Icons.Default.Check, contentDescription = "Submit link") }
                            )
                        }

                        if (isPlaylist) {
                            Spacer (
                                Modifier
                                    .height(16.dp)
                            )

                            Column (

                            ) {
                                Text (
                                    text = "This download is a playlist"
                                )

                                Spacer (
                                    Modifier
                                        .height(16.dp)
                                )

                                Text (
                                    text = "Playlist Name"
                                )

                                Spacer (
                                    Modifier
                                        .height(8.dp)
                                )

                                SongBar.SongSearchField(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),

                                    playlistName,
                                    "Playlist",
                                    {
                                        playlistName = it
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}