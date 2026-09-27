package com.cookie.gui.notification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp

object NotificationManager {

    data class Notification(
        val id: Long,
        val sender: String,
        val message: String
    )

    var notifications by mutableStateOf(emptyList<Notification>())
        private set

    fun notify(sender: Notifier, message: String) {
        notifications = notifications + Notification(
            id = System.nanoTime(),
            message = message,
            sender = sender.name
        )
    }

    fun dismiss(id: Long) {
        notifications = notifications.filter {
            it.id != id
        }
    }

    @Composable
    fun NotificationManager(
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                notifications.forEach { notification ->
                    key(notification.id) {
                        NotificationItem(
                            notification = notification,
                            onDismiss = {
                                dismiss(notification.id)
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun NotificationItem(
        notification: Notification,
        onDismiss: () -> Unit
    ) {
        var visible by remember { mutableStateOf(false) }

        LaunchedEffect(notification.id) {
            visible = true
            delay(5000)
            visible = false
            delay(300)
            onDismiss()
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                initialOffsetX = { it }
            ) + fadeIn(),
            exit = slideOutHorizontally(
                targetOffsetX = { it }
            ) + fadeOut()
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = notification.sender,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        softWrap = true
                    )

                    Text(
                        modifier = Modifier
                            .widthIn(max = 400.dp),
                        text = notification.message,
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    content = { Icon(Icons.Default.Close, contentDescription = "Dismiss",)}
                )
            }
        }
    }
}



