package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.UserRole
import com.example.ui.components.ArticleStandardCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EventCard
import com.example.ui.components.VideoHubCard
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val currentUser by viewModel.currentUser.collectAsState()
  val articles by viewModel.articles.collectAsState()
  val videos by viewModel.videos.collectAsState()
  val events by viewModel.events.collectAsState()

  val savedArticles = remember(articles) { articles.filter { it.isBookmarkedByMe } }
  val savedVideos = remember(videos) { videos.filter { it.isBookmarkedByMe } }
  val savedEvents = remember(events) { events.filter { it.isSavedByMe } }

  var selectedTab by remember { mutableStateOf(0) } // 0: Saved Articles, 1: Saved Videos, 2: Saved Events
  var showEditProfileDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    // User Profile Header Card
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box {
            AsyncImage(
              model = currentUser.avatarUrl,
              contentDescription = currentUser.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
            )

            if (currentUser.role == UserRole.ADMIN) {
              Surface(
                color = NezoraCrimson,
                shape = CircleShape,
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .offset(x = 4.dp, y = 4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.AdminPanelSettings,
                  contentDescription = "Admin",
                  tint = Color.White,
                  modifier = Modifier
                    .size(24.dp)
                    .padding(4.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = currentUser.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )

          Text(
            text = currentUser.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          if (currentUser.bio.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = currentUser.bio,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
          ) {
            OutlinedButton(
              onClick = { showEditProfileDialog = true },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.testTag("edit_profile_btn")
            ) {
              Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Edit Profile")
            }
          }
        }
      }
    }

    // Role & Admin Portal Shortcut (If Admin)
    if (currentUser.role == UserRole.ADMIN) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = NezoraCrimson.copy(alpha = 0.12f)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { viewModel.openAdminPortal() }
            .testTag("admin_portal_shortcut_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(NezoraCrimson),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AdminPanelSettings,
                  contentDescription = null,
                  tint = Color.White
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column {
                Text(
                  text = "Nezora Admin CMS",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Publish news, manage voting, moderate & broadcast",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = null,
              tint = NezoraCrimson
            )
          }
        }
      }
    }

    // Quick Settings Row
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier
            .weight(1f)
            .clickable { viewModel.openSettings() }
            .testTag("profile_settings_shortcut")
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = NezoraCrimson)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
          }
        }

        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier
            .weight(1f)
            .clickable { viewModel.openAbout() }
            .testTag("profile_about_shortcut")
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = NezoraGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("About Us", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
          }
        }
      }
    }

    // Saved Content Tabs
    item {
      Spacer(modifier = Modifier.height(12.dp))
      PrimaryTabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        divider = {}
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Saved Stories (${savedArticles.size})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Saved Videos (${savedVideos.size})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("My Events (${savedEvents.size})", fontWeight = FontWeight.Bold) }
        )
      }
    }

    // Content Display
    when (selectedTab) {
      0 -> {
        if (savedArticles.isEmpty()) {
          item {
            EmptyStateView(
              title = "No saved stories",
              message = "Tap the bookmark icon on any article to read it offline anytime."
            )
          }
        } else {
          items(savedArticles, key = { "saved_art_${it.id}" }) { article ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
              ArticleStandardCard(
                article = article,
                onClick = { viewModel.openArticleDetail(article.id) },
                onBookmarkClick = { viewModel.toggleArticleBookmark(article.id) }
              )
            }
          }
        }
      }

      1 -> {
        if (savedVideos.isEmpty()) {
          item {
            EmptyStateView(
              title = "No saved videos",
              message = "Save documentaries, interviews, and reels to watch later."
            )
          }
        } else {
          items(savedVideos, key = { "saved_vid_${it.id}" }) { video ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
              VideoHubCard(
                video = video,
                onClick = { viewModel.openVideoPlayer(video.id) },
                onSaveClick = { viewModel.toggleVideoBookmark(video.id) }
              )
            }
          }
        }
      }

      2 -> {
        if (savedEvents.isEmpty()) {
          item {
            EmptyStateView(
              title = "No saved events",
              message = "Bookmark concerts, summits, and pageants to track reminders."
            )
          }
        } else {
          items(savedEvents, key = { "saved_evt_${it.id}" }) { event ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
              EventCard(
                event = event,
                onClick = { viewModel.openEventDetail(event.id) },
                onSaveClick = { viewModel.toggleEventSaved(event.id) }
              )
            }
          }
        }
      }
    }
  }

  // Edit Profile Dialog
  if (showEditProfileDialog) {
    var editName by remember { mutableStateOf(currentUser.name) }
    var editBio by remember { mutableStateOf(currentUser.bio) }
    var editAvatar by remember { mutableStateOf(currentUser.avatarUrl) }

    AlertDialog(
      onDismissRequest = { showEditProfileDialog = false },
      title = { Text("Edit Profile") },
      text = {
        Column {
          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Display Name") },
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = editBio,
            onValueChange = { editBio = it },
            label = { Text("Bio") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = editAvatar,
            onValueChange = { editAvatar = it },
            label = { Text("Avatar Image URL") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.updateUserProfile(editName, editBio, editAvatar)
            showEditProfileDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson)
        ) {
          Text("Save Changes", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditProfileDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
