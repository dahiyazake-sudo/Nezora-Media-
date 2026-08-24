package com.example.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NezoraCrimson
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsState()

  var breakingNewsNotif by remember { mutableStateOf(true) }
  var eventsNotif by remember { mutableStateOf(true) }
  var pageantVotingNotif by remember { mutableStateOf(true) }
  var dailyNewsletterNotif by remember { mutableStateOf(false) }
  var dataSaverMode by remember { mutableStateOf(false) }
  var offlineArticleSync by remember { mutableStateOf(true) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Settings & Preferences", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBackClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    },
    modifier = modifier
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp)
    ) {
      // 1. Appearance
      item {
        SettingsSectionHeader("Appearance & Theme")
        SettingsSwitchTile(
          title = "Dark Theme",
          subtitle = "Optimized for OLED displays and low light",
          icon = Icons.Default.DarkMode,
          checked = uiState.darkTheme,
          onCheckedChange = { viewModel.toggleTheme() }
        )
      }

      // 2. Push Notifications
      item {
        Spacer(modifier = Modifier.height(16.dp))
        SettingsSectionHeader("Push Notifications")
        SettingsSwitchTile(
          title = "Breaking News Alerts",
          subtitle = "Instant alerts for major verified headlines",
          icon = Icons.Default.Campaign,
          checked = breakingNewsNotif,
          onCheckedChange = { breakingNewsNotif = it }
        )
        SettingsSwitchTile(
          title = "Event Reminders",
          subtitle = "Alerts 24 hours before your saved events",
          icon = Icons.Default.CalendarMonth,
          checked = eventsNotif,
          onCheckedChange = { eventsNotif = it }
        )
        SettingsSwitchTile(
          title = "Pageant & Voting Live Updates",
          subtitle = "Daily voting status and results announcements",
          icon = Icons.Default.HowToVote,
          checked = pageantVotingNotif,
          onCheckedChange = { pageantVotingNotif = it }
        )
        SettingsSwitchTile(
          title = "Daily Evening Digest",
          subtitle = "Curated roundup of top stories at 7:00 PM",
          icon = Icons.Default.Mail,
          checked = dailyNewsletterNotif,
          onCheckedChange = { dailyNewsletterNotif = it }
        )
      }

      // 3. Media & Storage
      item {
        Spacer(modifier = Modifier.height(16.dp))
        SettingsSectionHeader("Media & Storage")
        SettingsSwitchTile(
          title = "Data Saver Mode",
          subtitle = "Compress images and reduce video quality on mobile data",
          icon = Icons.Default.DataUsage,
          checked = dataSaverMode,
          onCheckedChange = { dataSaverMode = it }
        )
        SettingsSwitchTile(
          title = "Offline Article Cache",
          subtitle = "Auto-save bookmarked stories to local Room database",
          icon = Icons.Default.CloudSync,
          checked = offlineArticleSync,
          onCheckedChange = { offlineArticleSync = it }
        )

        SettingsActionTile(
          title = "Clear Cached Media",
          subtitle = "Free up 24.8 MB of cached thumbnails and media",
          icon = Icons.Default.DeleteOutline,
          onClick = { viewModel.showToast("Cache cleared successfully!") }
        )
      }

      // 4. Privacy & Legal
      item {
        Spacer(modifier = Modifier.height(16.dp))
        SettingsSectionHeader("Privacy, Legal & Organization")
        SettingsActionTile(
          title = "About Nezora Media",
          subtitle = "Our journalistic mission, team & corporate values",
          icon = Icons.Default.Info,
          onClick = { viewModel.openAbout() }
        )
        SettingsActionTile(
          title = "Privacy Policy",
          subtitle = "GDPR & NDPR data protection compliance",
          icon = Icons.Default.Security,
          onClick = { viewModel.showToast("Opening Nezora Privacy Policy") }
        )
        SettingsActionTile(
          title = "Terms of Service",
          subtitle = "Editorial code of conduct & usage guidelines",
          icon = Icons.Default.Description,
          onClick = { viewModel.showToast("Opening Nezora Terms of Service") }
        )
      }
    }
  }
}

@Composable
fun SettingsSectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    color = NezoraCrimson,
    modifier = Modifier.padding(vertical = 8.dp)
  )
}

@Composable
fun SettingsSwitchTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = NezoraCrimson
        )
      )
    }
  }
}

@Composable
fun SettingsActionTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
