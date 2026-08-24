package com.example.ui.screens.media

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Video
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShareDeepLinkHelper
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val videos by viewModel.videos.collectAsState()

  val video = remember(videos, uiState.activeVideoId) {
    videos.firstOrNull { it.id == uiState.activeVideoId } ?: videos.firstOrNull()
  }

  if (video == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Video not found")
    }
    return
  }

  var isPlaying by remember { mutableStateOf(true) }
  var currentPositionRatio by remember { mutableFloatStateOf(0.35f) }
  var showControls by remember { mutableStateOf(true) }
  var isFullscreen by remember { mutableStateOf(false) }
  var selectedQuality by remember { mutableStateOf("1080p Full HD") }
  var showQualityMenu by remember { mutableStateOf(false) }

  // Auto hide controls after 4 seconds
  LaunchedEffect(showControls, isPlaying) {
    if (showControls && isPlaying) {
      delay(4000)
      showControls = false
    }
  }

  // Simulate video playback progress
  LaunchedEffect(isPlaying) {
    while (isPlaying) {
      delay(1000)
      currentPositionRatio = (currentPositionRatio + 0.01f).coerceAtMost(1f)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = video.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
        },
        navigationIcon = {
          IconButton(onClick = onBackClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { viewModel.toggleVideoBookmark(video.id) }) {
            Icon(
              imageVector = if (video.isBookmarkedByMe) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = "Save",
              tint = if (video.isBookmarkedByMe) NezoraGold else MaterialTheme.colorScheme.onSurface
            )
          }
          IconButton(
            onClick = {
              ShareDeepLinkHelper.shareVideo(context, video.title, video.id)
            }
          ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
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
      contentPadding = PaddingValues(bottom = 32.dp)
    ) {
      // Interactive Video Player Surface
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(if (isFullscreen) 380.dp else 240.dp)
            .background(Color.Black)
            .clickable { showControls = !showControls }
            .testTag("video_player_surface")
        ) {
          // Poster / Video Frame
          AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )

          // Dark overlay when controls visible
          if (showControls) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(
                      Color.Black.copy(alpha = 0.6f),
                      Color.Transparent,
                      Color.Black.copy(alpha = 0.8f)
                    )
                  )
                )
            )
          }

          // Center Controls (Play/Pause, Seek 10s back/forward)
          AnimatedVisibility(
            visible = showControls,
            modifier = Modifier.align(Alignment.Center)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
              // Replay 10s
              IconButton(
                onClick = { currentPositionRatio = (currentPositionRatio - 0.05f).coerceAtLeast(0f) },
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.5f))
              ) {
                Icon(
                  imageVector = Icons.Default.Replay10,
                  contentDescription = "Rewind 10s",
                  tint = Color.White
                )
              }

              // Play / Pause
              IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                  .size(64.dp)
                  .clip(CircleShape)
                  .background(NezoraCrimson)
                  .testTag("video_play_pause_button")
              ) {
                Icon(
                  imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                  contentDescription = if (isPlaying) "Pause" else "Play",
                  tint = Color.White,
                  modifier = Modifier.size(36.dp)
                )
              }

              // Forward 10s
              IconButton(
                onClick = { currentPositionRatio = (currentPositionRatio + 0.05f).coerceAtMost(1f) },
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.5f))
              ) {
                Icon(
                  imageVector = Icons.Default.Forward10,
                  contentDescription = "Forward 10s",
                  tint = Color.White
                )
              }
            }
          }

          // Bottom Bar Controls (Slider, Duration, Quality, Fullscreen)
          AnimatedVisibility(
            visible = showControls,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Column {
              Slider(
                value = currentPositionRatio,
                onValueChange = { currentPositionRatio = it },
                colors = SliderDefaults.colors(
                  thumbColor = NezoraCrimson,
                  activeTrackColor = NezoraCrimson,
                  inactiveTrackColor = Color.White.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth().height(24.dp)
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${(currentPositionRatio * 10).toInt()}:00 / ${video.duration}",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                  // Quality Selector
                  Box {
                    TextButton(
                      onClick = { showQualityMenu = true },
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                      modifier = Modifier.height(28.dp)
                    ) {
                      Text(
                        text = selectedQuality.take(5),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                      )
                    }

                    DropdownMenu(
                      expanded = showQualityMenu,
                      onDismissRequest = { showQualityMenu = false }
                    ) {
                      listOf("1080p Full HD", "720p HD", "480p SD", "Auto (Dynamic)").forEach { q ->
                        DropdownMenuItem(
                          text = { Text(q) },
                          onClick = {
                            selectedQuality = q
                            showQualityMenu = false
                          }
                        )
                      }
                    }
                  }

                  IconButton(
                    onClick = { isFullscreen = !isFullscreen },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(
                      imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                      contentDescription = "Fullscreen",
                      tint = Color.White,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Video Info & Details
      item {
        Column(modifier = Modifier.padding(16.dp)) {
          CategoryBadge(name = video.category, isHighlight = true)

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = video.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "${video.viewCount} views • Published ${video.publishedAt}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Interactive action buttons (Like, Bookmark, Share, Quality)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Like
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { viewModel.toggleVideoLike(video.id) }
            ) {
              Icon(
                imageVector = if (video.isLikedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Like",
                tint = if (video.isLikedByMe) NezoraCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${video.likesCount}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (video.isLikedByMe) NezoraCrimson else MaterialTheme.colorScheme.onSurface
              )
            }

            // Save
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { viewModel.toggleVideoBookmark(video.id) }
            ) {
              Icon(
                imageVector = if (video.isBookmarkedByMe) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = "Save",
                tint = if (video.isBookmarkedByMe) NezoraGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Save",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
              )
            }

            // Share
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable {
                ShareDeepLinkHelper.shareVideo(context, video.title, video.id)
              }
            ) {
              Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Share",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Channel / Creator Info
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(NezoraCrimson),
              contentAlignment = Alignment.Center
            ) {
              Text("N", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = video.authorName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Official Nezora Media Studio",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Video Description
          Text(
            text = video.description,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
      }

      // Next in Playlist
      item {
        SectionHeader(
          title = "Up Next in Broadcasts",
          subtitle = "Recommended videos based on your interests"
        )
      }

      val otherVideos = videos.filter { it.id != video.id }
      items(otherVideos, key = { "up_next_${it.id}" }) { nextVideo ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { viewModel.openVideoPlayer(nextVideo.id) }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(100.dp, 64.dp)
                .clip(RoundedCornerShape(8.dp))
            ) {
              AsyncImage(
                model = nextVideo.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
              Surface(
                color = Color.Black.copy(alpha = 0.8f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(4.dp)
              ) {
                Text(
                  text = nextVideo.duration,
                  color = Color.White,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = nextVideo.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${nextVideo.authorName} • ${nextVideo.publishedAt}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }
  }
}
