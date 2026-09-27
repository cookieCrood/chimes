package com.cookie.gui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cookie.gui.download.DownloadQueue
import com.cookie.gui.songBar.SongBar

object GUI {
    fun Modifier.drawBorder(
        color: Color,
        width: Dp = 1.dp,
        right: Boolean = false
    ) = drawBehind {
        drawLine(
            color = color,
            start = Offset(size.width, if (right) 0f else -width.value),
            end = Offset(size.width, size.height),
            strokeWidth = width.toPx()
        )
    }

    @Composable
    fun Main () {

        Row (
            modifier = Modifier.fillMaxSize()
        ) {
            SongBar.Main(
                Modifier
                    .padding(16.dp)
                    .weight(0.2f)
                    .fillMaxSize()
            )


            Mid(
                Modifier
                    .weight(0.6f)
                    .fillMaxHeight()

                    .drawBorder(Color.Gray, 2.dp, false)
                    .border(2.dp, Color.Gray)
            )

            DownloadQueue.Main (
                Modifier
                    .weight(0.2f)
                    .fillMaxHeight(),
            )
        }
    }

    @Composable
    fun Mid (
        modifier: Modifier
    ) {
        Column (
            modifier = modifier
        ) {

        }
    }
}