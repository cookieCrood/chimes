package com.cookie.gui.songBar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerMoveFilter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cookie.Main
import com.cookie.files.FileManager
import com.cookie.gui.notification.NotificationManager
import com.cookie.gui.notification.Notifier
import com.cookie.player.Player
import kotlinx.coroutines.delay
import java.awt.geom.RectangularShape

object SongBar {

    @Composable
    fun Main (
        modifier: Modifier
    ) {
        SongBar(modifier)
    }

    @Composable
    fun SongBar (
        modifier: Modifier
    ) {
        var search by remember { mutableStateOf("") }

        var displayedSongs by remember {
            mutableStateOf(FileManager.searchSongs(search, 100))
        }

        LaunchedEffect(search) {
            while (true) {
                displayedSongs = FileManager.searchSongs(search, 100)
                delay(250)
            }
        }

        Column(
            modifier
        ) {
            Title (
                Modifier
                    .height(64.dp)
                    .padding(12.dp, 16.dp)
                    .fillMaxWidth()
            )

            Top (
                Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .height(48.dp),
                search,
                { search = it }
            )

            SongList (
                Modifier
                    .padding(8.dp)
                    .weight(1f),

                displayedSongs
            )

            Bottom (
                Modifier
                    .height(64.dp)
                    .padding(8.dp)
            )
        }

    }

    @Composable
    fun Title (
        modifier: Modifier
    ) {
        Text(
            text = "Songs",
            modifier = modifier,
            fontSize = 24.sp
        )
    }

    @Composable
    fun Top (
        modifier: Modifier,
        search: String,
        onSearch: (String) -> Unit
    ) {
        Row(
            modifier = modifier
        ) {
            AddSongsButton(
                modifier = Modifier
                    .aspectRatio(1f)
                    .width(32.dp)
                    .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
            )

            Spacer(
                Modifier
                    .width(16.dp)
            )

            SongSearchField(
                modifier = Modifier
                    .fillMaxWidth(),

                search = search,
                onSearch = onSearch,
                placeholder = "Search"
            )
        }
    }

    @Composable
    fun Bottom (
        modifier: Modifier
    ) {
        Row (
            modifier
        ) {
            IconButton (
                modifier = Modifier
                    .border(
                        width = 2.dp,
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Gray
                    )
                    .width(48.dp)
                    .height(48.dp)
                    .padding(8.dp)
                ,
                onClick = {
                    FileManager.openSongsFolder()
                },
                content = {
                    Text (
                        text = "\ue2c8",
                        fontFamily = Main.materialSymbols,
                        fontSize = 24.sp
                    )
                }
            )
        }
    }

    @Composable
    fun AddSongsButton (
        modifier: Modifier
    ) {
        var showDialog by remember { mutableStateOf(false) }

        IconButton(
            modifier = modifier,
            onClick = { showDialog = true },
            content = { Icon(Icons.Default.Add, contentDescription = "Add song") }
        )

        AddSongOverlay.Main(
            showDialog,
            { showDialog = false }
        )
    }

    @Composable
    fun SongSearchField(
        modifier: Modifier = Modifier,
        search: String,
        placeholder: String,
        onSearch: (String) -> Unit
    ) {
        BasicTextField(
            value = search,
            onValueChange = onSearch,
            modifier = modifier,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                fontSize = 16.sp
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (search.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                    innerTextField()
                }
            }
        )
    }

    @Composable
    fun SongList(
        modifier: Modifier,
        songs: FileManager.SongDirectory?
    ) {
        if (songs == null) {
            return LazyColumn(
                modifier = modifier
            ) {}
        }

        LazyColumn(
            modifier = modifier
        ) {

            items(
                songs.children.sortedWith( compareBy<FileManager.SongBarResolvable> {
                    if (it is FileManager.SongDirectory) 0 else 1
                } )
            ) { el ->
                SongDisplay(el)
            }
        }
    }

    @Composable
    fun SongDisplay(
        el: FileManager.SongBarResolvable?
    ) {


        when (el) {
            is FileManager.SongDisplayable -> {
                SongButton(el)
            }

            is FileManager.SongDirectory -> {
                SongDirectory(el)
            }
        }
    }

    @Composable
    fun SongDirectory (
        dir: FileManager.SongDirectory
    ) {
        var open by remember { mutableStateOf(false) }

        Column {
            Row (
                Modifier
                    .clickable {
                        open = !open
                    }
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.LightGray)
                    .padding(4.dp)
            ) {
                Text (
                    modifier = Modifier
                        .rotate(if (open) 90f else 0f),

                    text = "\ue315",
                    fontFamily = Main.materialSymbols,
                    fontSize = 20.sp,
                    color = Color.DarkGray
                )

                Spacer (
                    Modifier
                        .width(8.dp)
                )

                Text (
                    text = dir.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (open) {
                Column (
                    Modifier
                        .padding(
                            16.dp, 0.dp, 0.dp, 0.dp
                        )
                ) {
                    dir.children.map {
                        SongDisplay(it)
                    }
                }
            }

            Spacer (
                Modifier
                    .height(8.dp)
            )
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun SongButton(
        song: FileManager.SongDisplayable
    ) {
        var hovered by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .height(32.dp)
                .pointerMoveFilter(
                    onEnter = {
                        hovered = true
                        false
                    },
                    onExit = {
                        hovered = false
                        false
                    }
                )
                .background(
                    color = if (hovered) Color(0.9f, 0.9f, 0.9f)
                    else Color.Transparent,
                    shape = RoundedCornerShape(4.dp)
                )
                .clickable {
                    Player.playSong(song.path)
                    NotificationManager.notify(
                        Notifier.PLAYER,
                        "playing ${song.name}"
                    )
                }
                .padding(start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = song.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}