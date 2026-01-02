package com.example.planneroktest.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.planneroktest.data.chat.ChatMessage
import com.example.planneroktest.data.chat.MessageStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
  chatId: String,
  onBack: () -> Unit,
  vm: ChatViewModel = hiltViewModel()
) {
  val info by vm.chatInfo.collectAsState()
  val messages by vm.messages.collectAsState()
  val input by vm.input.collectAsState()

  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  val title = info?.title ?: "Чат #$chatId"
  val subtitle = info?.subtitle

  val timeline = remember(messages) { buildTimeline(messages) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
          }
        }
      )
      HorizontalDivider()
    },
    bottomBar = {
      Composer(
        value = input,
        onValueChange = vm::setInput,
        onSend = vm::send
      )
    }
  ) { padding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      val maxBubbleWidth = remember(maxWidth) {
        minOf(maxWidth * 0.82f, 360.dp)
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
      ) {
        items(timeline) { item ->
          when (item) {
            is ChatTimelineItem.DateHeader -> DateHeader(item.date)
            is ChatTimelineItem.Message -> MessageBubble(
              message = item.message,
              maxBubbleWidth = maxBubbleWidth,
              onRetry = { vm.retry(item.message.id) }
            )
          }
        }
      }
    }
  }
}

private sealed interface ChatTimelineItem {
  data class DateHeader(val date: LocalDate) : ChatTimelineItem
  data class Message(val message: ChatMessage) : ChatTimelineItem
}

private fun buildTimeline(messages: List<ChatMessage>): List<ChatTimelineItem> {
  if (messages.isEmpty()) return emptyList()
  val zone = ZoneId.systemDefault()
  val items = ArrayList<ChatTimelineItem>(messages.size + 8)

  var lastDate: LocalDate? = null
  for (m in messages) {
    val d = Instant.ofEpochMilli(m.timestampMillis).atZone(zone).toLocalDate()
    if (d != lastDate) {
      items.add(ChatTimelineItem.DateHeader(d))
      lastDate = d
    }
    items.add(ChatTimelineItem.Message(m))
  }
  return items
}

@Composable
private fun DateHeader(date: LocalDate) {
  val text = remember(date) {
    date.format(DateTimeFormatter.ofPattern("d MMMM"))
  }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.Center
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      tonalElevation = 2.dp
    ) {
      Text(
        text = text,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun MessageBubble(
  message: ChatMessage,
  maxBubbleWidth: androidx.compose.ui.unit.Dp,
  onRetry: () -> Unit
) {
  val isMe = message.fromMe
  val bubbleColor = if (isMe) {
    MaterialTheme.colorScheme.primaryContainer
  } else {
    MaterialTheme.colorScheme.surfaceVariant
  }
  val textColor = if (isMe) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }

  val zone = ZoneId.systemDefault()
  val time = remember(message.timestampMillis) {
    Instant.ofEpochMilli(message.timestampMillis)
      .atZone(zone)
      .toLocalTime()
      .format(DateTimeFormatter.ofPattern("HH:mm"))
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
  ) {
    Surface(
      modifier = Modifier.widthIn(max = maxBubbleWidth),
      color = bubbleColor,
      shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomEnd = if (isMe) 6.dp else 18.dp,
        bottomStart = if (isMe) 18.dp else 6.dp
      )
    ) {
      Column(
        modifier = Modifier
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Text(
          text = message.text,
          color = textColor,
          style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.size(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.align(Alignment.End)
        ) {
          Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = textColor.copy(alpha = 0.8f)
          )
          if (isMe) {
            Spacer(modifier = Modifier.size(6.dp))
            when (message.status) {
              MessageStatus.SENDING -> Icon(
                Icons.Default.Schedule,
                contentDescription = "Отправляется",
                modifier = Modifier.size(14.dp),
                tint = textColor.copy(alpha = 0.8f)
              )
              MessageStatus.SENT -> Icon(
                Icons.Default.Done,
                contentDescription = "Отправлено",
                modifier = Modifier.size(14.dp),
                tint = textColor.copy(alpha = 0.8f)
              )
              MessageStatus.FAILED -> {
                IconButton(
                  onClick = onRetry,
                  modifier = Modifier.size(22.dp)
                ) {
                  Icon(
                    Icons.Default.ErrorOutline,
                    contentDescription = "Повторить",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.error
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun Composer(
  value: String,
  onValueChange: (String) -> Unit,
  onSend: () -> Unit
) {
  Surface(tonalElevation = 3.dp) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.Bottom
    ) {
      TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.weight(1f),
        placeholder = { Text("Сообщение…") },
        maxLines = 4,
        shape = RoundedCornerShape(18.dp),
        singleLine = false
      )
      Spacer(modifier = Modifier.size(10.dp))
      FilledIconButton(
        onClick = onSend,
        enabled = value.trim().isNotBlank(),
        shape = CircleShape,
        modifier = Modifier.size(48.dp)
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить")
      }
    }
  }
}
