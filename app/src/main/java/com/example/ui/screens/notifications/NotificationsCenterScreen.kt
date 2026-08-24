package com.example.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.BreakingNewsRed
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsCenterScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val notifications by viewModel.notifications.collectAsState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Notifications", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBackClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (notifications.any { !it.isRead }) {
            TextButton(
              onClick = { viewModel.markAllNotificationsRead() },
              modifier = Modifier.testTag("mark_all_read_btn")
            ) {
              Text("Mark all read", color = NezoraCrimson, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      )
    },
    modifier = modifier
  ) { padding ->
    if (notifications.isEmpty()) {
      EmptyStateView(
        title = "No notifications yet",
        message = "When breaking news occurs, pageants go live, or events approach, you'll see alerts here.",
        modifier = Modifier.padding(padding)
      )
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(notifications, key = { it.id }) { notif ->
          NotificationCard(
            item = notif,
            onClick = {
              viewModel.markNotificationRead(notif.id)
              when (notif.type) {
                NotificationType.BREAKING_NEWS, NotificationType.ARTICLE -> notif.targetContentId?.let { viewModel.openArticleDetail(it) }
                NotificationType.EVENT_REMINDER -> notif.targetContentId?.let { viewModel.openEventDetail(it) }
                NotificationType.PAGEANT_UPDATE -> notif.targetContentId?.let { viewModel.openCompetitionDetail(it) }
                NotificationType.VIDEO -> notif.targetContentId?.let { viewModel.openVideoPlayer(it) }
                NotificationType.ANNOUNCEMENT -> {}
              }
            }
          )
        }
      }
    }
  }
}

@Composable
fun NotificationCard(
  item: NotificationItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val (icon, tintColor) = when (item.type) {
    NotificationType.BREAKING_NEWS -> Icons.Default.Campaign to BreakingNewsRed
    NotificationType.ARTICLE -> Icons.Default.Article to NezoraCrimson
    NotificationType.EVENT_REMINDER -> Icons.Default.CalendarMonth to NezoraCrimson
    NotificationType.PAGEANT_UPDATE -> Icons.Default.HowToVote to NezoraGold
    NotificationType.VIDEO -> Icons.Default.PlayCircle to NezoraCrimson
    NotificationType.ANNOUNCEMENT -> Icons.Default.NotificationsActive to NezoraGold
  }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (item.isRead) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    ),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(tintColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tintColor,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (item.isRead) FontWeight.SemiBold else FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )

          if (!item.isRead) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(NezoraCrimson)
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = item.message,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = item.timestamp,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
      }
    }
  }
}
