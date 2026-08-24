package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AdminSection
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  adminViewModel: AdminViewModel,
  onExitAdmin: () -> Unit,
  modifier: Modifier = Modifier
) {
  val adminState by adminViewModel.adminUiState.collectAsState()
  val articles by adminViewModel.articles.collectAsState()
  val videos by adminViewModel.videos.collectAsState()
  val events by adminViewModel.events.collectAsState()
  val competitions by adminViewModel.competitions.collectAsState()
  val commentsMap by adminViewModel.comments.collectAsState()
  val usersList by adminViewModel.usersList.collectAsState()

  val totalVotes = remember(competitions) { competitions.sumOf { it.totalVotesCast } }
  val allCommentsList = remember(commentsMap) { commentsMap.values.flatten() }
  val reportedComments = remember(allCommentsList) { allCommentsList.filter { it.isReported } }

  // Admin toast snackbar
  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(adminState.adminMessage) {
    adminState.adminMessage?.let {
      snackbarHostState.showSnackbar(it)
      adminViewModel.clearAdminMessage()
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.AdminPanelSettings,
              contentDescription = null,
              tint = NezoraCrimson
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Nezora Admin CMS", fontWeight = FontWeight.Black)
          }
        },
        navigationIcon = {
          IconButton(onClick = onExitAdmin) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Admin")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    },
    modifier = modifier
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Admin Section Tabs
      ScrollableTabRow(
        selectedTabIndex = adminState.currentSection.ordinal,
        edgePadding = 16.dp,
        divider = {}
      ) {
        AdminSection.values().forEach { section ->
          Tab(
            selected = adminState.currentSection == section,
            onClick = { adminViewModel.setSection(section) },
            text = {
              Text(
                text = when (section) {
                  AdminSection.DASHBOARD -> "Dashboard"
                  AdminSection.ARTICLES -> "Articles (${articles.size})"
                  AdminSection.VIDEOS -> "Videos (${videos.size})"
                  AdminSection.EVENTS -> "Events (${events.size})"
                  AdminSection.PAGEANTS -> "Pageants (${competitions.size})"
                  AdminSection.COMMENTS_MODERATION -> "Moderation (${reportedComments.size})"
                  AdminSection.NOTIFICATIONS_BROADCAST -> "Broadcasts"
                  AdminSection.USER_MANAGEMENT -> "Users (${usersList.size})"
                },
                fontWeight = FontWeight.Bold
              )
            }
          )
        }
      }

      // Content for the active section
      when (adminState.currentSection) {
        AdminSection.DASHBOARD -> {
          AdminOverviewTab(
            articlesCount = articles.size,
            videosCount = videos.size,
            eventsCount = events.size,
            competitionsCount = competitions.size,
            totalVotes = totalVotes,
            reportedCommentsCount = reportedComments.size,
            onNavigateSection = { adminViewModel.setSection(it) }
          )
        }

        AdminSection.ARTICLES -> {
          AdminArticlesManagerTab(adminViewModel)
        }

        AdminSection.VIDEOS -> {
          AdminVideosManagerTab(adminViewModel)
        }

        AdminSection.EVENTS -> {
          AdminEventsManagerTab(adminViewModel)
        }

        AdminSection.PAGEANTS -> {
          AdminPageantsManagerTab(adminViewModel)
        }

        AdminSection.COMMENTS_MODERATION -> {
          AdminCommentsModerationTab(adminViewModel, allCommentsList)
        }

        AdminSection.NOTIFICATIONS_BROADCAST -> {
          AdminBroadcastTab(adminViewModel)
        }

        AdminSection.USER_MANAGEMENT -> {
          AdminUsersManagerTab(adminViewModel)
        }
      }
    }
  }
}

@Composable
fun AdminOverviewTab(
  articlesCount: Int,
  videosCount: Int,
  eventsCount: Int,
  competitionsCount: Int,
  totalVotes: Int,
  reportedCommentsCount: Int,
  onNavigateSection: (AdminSection) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Text(
        text = "Platform Analytics & Control Hub",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Real-time metrics, content pipeline and moderation queue",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        AdminStatCard(
          title = "Total Stories",
          value = "$articlesCount",
          icon = Icons.Default.Article,
          color = NezoraCrimson,
          modifier = Modifier.weight(1f).clickable { onNavigateSection(AdminSection.ARTICLES) }
        )
        AdminStatCard(
          title = "Broadcast Videos",
          value = "$videosCount",
          icon = Icons.Default.VideoLibrary,
          color = NezoraCyan,
          modifier = Modifier.weight(1f).clickable { onNavigateSection(AdminSection.VIDEOS) }
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        AdminStatCard(
          title = "Events & Galas",
          value = "$eventsCount",
          icon = Icons.Default.Event,
          color = NezoraGold,
          modifier = Modifier.weight(1f).clickable { onNavigateSection(AdminSection.EVENTS) }
        )
        AdminStatCard(
          title = "Verified Votes",
          value = "$totalVotes",
          icon = Icons.Default.HowToVote,
          color = Color(0xFF10B981),
          modifier = Modifier.weight(1f).clickable { onNavigateSection(AdminSection.PAGEANTS) }
        )
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Moderation Alert",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (reportedCommentsCount > 0) NezoraCrimson else MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (reportedCommentsCount > 0) "$reportedCommentsCount comments flagged by readers require editorial review." else "All comments comply with community standards.",
            style = MaterialTheme.typography.bodyMedium
          )
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = { onNavigateSection(AdminSection.COMMENTS_MODERATION) },
            colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("Open Moderation Queue", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AdminStatCard(
  title: String,
  value: String,
  icon: ImageVector,
  color: Color,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
      Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun AdminArticlesManagerTab(adminViewModel: AdminViewModel) {
  val adminState by adminViewModel.adminUiState.collectAsState()
  val articles by adminViewModel.articles.collectAsState()

  if (adminState.editingArticle != null) {
    ArticleEditorForm(
      article = adminState.editingArticle!!,
      onSave = { adminViewModel.saveArticle(it) },
      onCancel = { adminViewModel.cancelEditing() },
      onDelete = { adminViewModel.deleteArticle(it.id) }
    )
  } else {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = "Published Articles (${articles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Button(
            onClick = { adminViewModel.startNewArticle() },
            colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("admin_new_article_btn")
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Create Story")
          }
        }
      }

      items(articles, key = { it.id }) { article ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (article.isBreaking) {
                  Surface(color = BreakingNewsRed, shape = RoundedCornerShape(4.dp)) {
                    Text("BREAKING", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                }
                Text(article.category, style = MaterialTheme.typography.labelSmall, color = NezoraCrimson, fontWeight = FontWeight.Bold)
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(article.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
              Text("By ${article.authorName} • ${article.publishedAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            IconButton(onClick = { adminViewModel.startEditArticle(article) }) {
              Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { adminViewModel.deleteArticle(article.id) }) {
              Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NezoraCrimson)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ArticleEditorForm(
  article: Article,
  onSave: (Article) -> Unit,
  onCancel: () -> Unit,
  onDelete: (Article) -> Unit
) {
  var headline by remember { mutableStateOf(article.headline) }
  var subheadline by remember { mutableStateOf(article.subheadline) }
  var category by remember { mutableStateOf(article.category) }
  var content by remember { mutableStateOf(article.content) }
  var coverUrl by remember { mutableStateOf(article.coverImageUrl) }
  var authorName by remember { mutableStateOf(article.authorName) }
  var isBreaking by remember { mutableStateOf(article.isBreaking) }
  var isFeatured by remember { mutableStateOf(article.isFeatured) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Text(
        text = if (article.headline.isEmpty()) "Compose New Article" else "Edit Article",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
      )
    }

    item {
      OutlinedTextField(
        value = headline,
        onValueChange = { headline = it },
        label = { Text("Headline") },
        modifier = Modifier.fillMaxWidth().testTag("article_edit_headline")
      )
    }

    item {
      OutlinedTextField(
        value = subheadline,
        onValueChange = { subheadline = it },
        label = { Text("Subheadline") },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      OutlinedTextField(
        value = category,
        onValueChange = { category = it },
        label = { Text("Category (e.g. News, Technology, Lifestyle)") },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      OutlinedTextField(
        value = authorName,
        onValueChange = { authorName = it },
        label = { Text("Author / Reporter Name") },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      OutlinedTextField(
        value = coverUrl,
        onValueChange = { coverUrl = it },
        label = { Text("Cover Image URL") },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        label = { Text("Article Body Content") },
        modifier = Modifier.fillMaxWidth().height(180.dp),
        maxLines = 10
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Breaking News Flag")
        Switch(checked = isBreaking, onCheckedChange = { isBreaking = it })
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Featured Hero Carousel")
        Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
      }
    }

    item {
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onCancel,
          modifier = Modifier.weight(1f)
        ) {
          Text("Cancel")
        }

        Button(
          onClick = {
            onSave(
              article.copy(
                headline = headline,
                subheadline = subheadline,
                category = category,
                content = content,
                coverImageUrl = coverUrl,
                authorName = authorName,
                isBreaking = isBreaking,
                isFeatured = isFeatured
              )
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
          modifier = Modifier.weight(1f).testTag("save_article_cms_btn")
        ) {
          Text("Save & Publish", color = Color.White)
        }
      }
    }
  }
}

@Composable
fun AdminVideosManagerTab(adminViewModel: AdminViewModel) {
  val adminState by adminViewModel.adminUiState.collectAsState()
  val videos by adminViewModel.videos.collectAsState()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "Broadcast Videos (${videos.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Button(
          onClick = { adminViewModel.startNewVideo() },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
          shape = RoundedCornerShape(8.dp)
        ) {
          Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Upload Video")
        }
      }
    }

    items(videos, key = { it.id }) { video ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(video.category, style = MaterialTheme.typography.labelSmall, color = NezoraCyan, fontWeight = FontWeight.Bold)
            Text(video.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("${video.duration} • ${video.viewCount} views", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          IconButton(onClick = { adminViewModel.deleteVideo(video.id) }) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NezoraCrimson)
          }
        }
      }
    }
  }
}

@Composable
fun AdminEventsManagerTab(adminViewModel: AdminViewModel) {
  val events by adminViewModel.events.collectAsState()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "Events & Summits (${events.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Button(
          onClick = { adminViewModel.startNewEvent() },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
          shape = RoundedCornerShape(8.dp)
        ) {
          Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Event")
        }
      }
    }

    items(events, key = { it.id }) { event ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("${event.date} • ${event.venue}, ${event.city}", style = MaterialTheme.typography.labelSmall, color = NezoraGold, fontWeight = FontWeight.Bold)
            Text(event.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("${event.attendeesCount} Registered Attendees", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          IconButton(onClick = { adminViewModel.deleteEvent(event.id) }) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NezoraCrimson)
          }
        }
      }
    }
  }
}

@Composable
fun AdminPageantsManagerTab(adminViewModel: AdminViewModel) {
  val competitions by adminViewModel.competitions.collectAsState()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "Pageants & Competitions (${competitions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Button(
          onClick = { adminViewModel.startNewCompetition() },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
          shape = RoundedCornerShape(8.dp)
        ) {
          Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Pageant")
        }
      }
    }

    items(competitions, key = { it.id }) { comp ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(comp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text("Total Votes: ${comp.totalVotesCast} • Contestants: ${comp.contestants.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Switch(
              checked = comp.isVotingOpen,
              onCheckedChange = { adminViewModel.toggleVoting(comp) }
            )
          }
        }
      }
    }
  }
}

@Composable
fun AdminCommentsModerationTab(
  adminViewModel: AdminViewModel,
  comments: List<Comment>
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Text(
        text = "Comment Moderation & Anti-Spam",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )
    }

    if (comments.isEmpty()) {
      item {
        Text("No user comments posted across any stories.")
      }
    } else {
      items(comments, key = { it.id }) { comment ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (comment.isReported) NezoraCrimson.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(comment.authorName, fontWeight = FontWeight.Bold)
              if (comment.isReported) {
                Surface(color = NezoraCrimson, shape = RoundedCornerShape(4.dp)) {
                  Text("REPORTED", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(comment.content, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(onClick = { adminViewModel.approveComment(comment.contentId, comment.id) }) {
                Text("Approve", color = Color(0xFF10B981))
              }
              TextButton(onClick = { adminViewModel.deleteComment(comment.contentId, comment.id) }) {
                Text("Delete", color = NezoraCrimson)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminBroadcastTab(adminViewModel: AdminViewModel) {
  var title by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var selectedType by remember { mutableStateOf(NotificationType.BREAKING_NEWS) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Text(
        text = "Push Broadcast Notifications Dispatcher",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Broadcast high-priority alerts to all connected Nezora Media mobile clients",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    item {
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Broadcast Title (e.g. BREAKING NEWS)") },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      OutlinedTextField(
        value = message,
        onValueChange = { message = it },
        label = { Text("Broadcast Message Body") },
        modifier = Modifier.fillMaxWidth().height(120.dp),
        maxLines = 4
      )
    }

    item {
      Text("Notification Category", fontWeight = FontWeight.Bold)
      val notificationOptions = listOf(
        Pair(NotificationType.BREAKING_NEWS, "Breaking News"),
        Pair(NotificationType.EVENT_REMINDER, "Event"),
        Pair(NotificationType.PAGEANT_UPDATE, "Pageant"),
        Pair(NotificationType.ANNOUNCEMENT, "Announcement")
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        notificationOptions.forEach { option ->
          val type = option.first
          val label = option.second
          FilterChip(
            selected = selectedType == type,
            onClick = { selectedType = type },
            label = { Text(label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NezoraCrimson,
              selectedLabelColor = Color.White
            )
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(10.dp))
      Button(
        onClick = {
          adminViewModel.broadcastNotification(title, message, selectedType)
          title = ""
          message = ""
        },
        colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
      ) {
        Icon(imageVector = Icons.Default.Send, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Dispatch Broadcast to All Users", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun AdminUsersManagerTab(adminViewModel: AdminViewModel) {
  val usersList by adminViewModel.usersList.collectAsState()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Text(
        text = "Registered User Management & Access Control",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )
    }

    items(usersList, key = { it.id }) { user ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(user.name, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                color = if (user.role == UserRole.ADMIN) NezoraCrimson else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(4.dp)
              ) {
                Text(
                  text = user.role.name,
                  color = Color.White,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
              }
            }
            Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          TextButton(onClick = { adminViewModel.toggleUserAdminRole(user.id) }) {
            Text(if (user.role == UserRole.ADMIN) "Make Reader" else "Make Admin", fontSize = 12.sp)
          }
        }
      }
    }
  }
}
