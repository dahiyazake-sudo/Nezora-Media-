package com.example.ui.screens.media

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.PhotoGallery
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PhotoGalleryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VideoHubCard
import com.example.ui.theme.NezoraCrimson
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaHubScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val videos by viewModel.videos.collectAsState()
  val galleries by viewModel.photoGalleries.collectAsState()
  var mediaTab by remember { mutableStateOf(0) } // 0: Video Broadcasts, 1: Photo Stories, 2: Interviews

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    item {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
          text = "Nezora Media Studio",
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Original broadcasts, red carpet photography, documentaries & exclusives",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    item {
      PrimaryTabRow(
        selectedTabIndex = mediaTab,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        divider = {}
      ) {
        Tab(
          selected = mediaTab == 0,
          onClick = { mediaTab = 0 },
          text = { Text("Videos (${videos.size})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = mediaTab == 1,
          onClick = { mediaTab = 1 },
          text = { Text("Photo Stories (${galleries.size})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = mediaTab == 2,
          onClick = { mediaTab = 2 },
          text = { Text("Interviews & Documentaries", fontWeight = FontWeight.Bold) }
        )
      }
    }

    when (mediaTab) {
      0 -> {
        // Videos list
        if (videos.isEmpty()) {
          item {
            EmptyStateView(
              title = "No videos currently available",
              message = "Check back soon for new broadcast streams and video reports."
            )
          }
        } else {
          items(videos, key = { it.id }) { video ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
              VideoHubCard(
                video = video,
                onClick = { viewModel.openVideoPlayer(video.id) }
              )
            }
          }
        }
      }

      1 -> {
        // Photo Galleries
        if (galleries.isEmpty()) {
          item {
            EmptyStateView(
              title = "No photo galleries yet",
              message = "High-definition visual photo stories will appear here."
            )
          }
        } else {
          items(galleries, key = { it.id }) { gallery ->
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
              ),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable { viewModel.openPhotoGallery(gallery.id) }
                .testTag("gallery_full_card_${gallery.id}")
            ) {
              Column {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                ) {
                  AsyncImage(
                    model = gallery.coverImageUrl,
                    contentDescription = gallery.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                  )
                  Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .padding(12.dp)
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "${gallery.photos.size} Photos",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                      )
                    }
                  }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = gallery.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = gallery.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = "Curated by ${gallery.authorName} • ${gallery.publishedAt}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }
            }
          }
        }
      }

      2 -> {
        // Interviews & Documentaries
        val interviewVideos = videos.filter { it.category.equals("Interviews", ignoreCase = true) || it.category.equals("Entertainment", ignoreCase = true) }
        if (interviewVideos.isEmpty()) {
          item {
            EmptyStateView(
              title = "No interviews available",
              message = "Stay tuned for exclusive 1-on-1 interviews with thought leaders and artists."
            )
          }
        } else {
          items(interviewVideos, key = { "interview_${it.id}" }) { video ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
              VideoHubCard(
                video = video,
                onClick = { viewModel.openVideoPlayer(video.id) }
              )
            }
          }
        }
      }
    }
  }
}
