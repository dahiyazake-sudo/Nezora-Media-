package com.example.ui.screens.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.ShareDeepLinkHelper
import com.example.ui.theme.NezoraCrimson
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PhotoGalleryViewerScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val galleries by viewModel.photoGalleries.collectAsState()

  val gallery = remember(galleries, uiState.activeGalleryId) {
    galleries.firstOrNull { it.id == uiState.activeGalleryId } ?: galleries.firstOrNull()
  }

  if (gallery == null || gallery.photos.isEmpty()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Gallery not found")
    }
    return
  }

  val pagerState = rememberPagerState(pageCount = { gallery.photos.size })
  var showUiOverlays by remember { mutableStateOf(true) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .testTag("photo_gallery_viewer")
  ) {
    // Swipeable Photos
    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .fillMaxSize()
        .clickable { showUiOverlays = !showUiOverlays }
    ) { page ->
      val photo = gallery.photos[page]
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
      ) {
        AsyncImage(
          model = photo.imageUrl,
          contentDescription = photo.caption,
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize()
        )
      }
    }

    // Top Bar Overlay
    AnimatedVisibility(
      visible = showUiOverlays,
      modifier = Modifier.align(Alignment.TopCenter)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
            )
          )
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.5f))
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "${pagerState.currentPage + 1} / ${gallery.photos.size}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )
        }

        IconButton(
          onClick = {
            ShareDeepLinkHelper.shareArticle(context, gallery.title, gallery.id)
          },
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
        ) {
          Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share",
            tint = Color.White
          )
        }
      }
    }

    // Bottom Caption Overlay
    AnimatedVisibility(
      visible = showUiOverlays,
      modifier = Modifier.align(Alignment.BottomCenter)
    ) {
      val currentPhoto = gallery.photos[pagerState.currentPage]
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
            )
          )
          .navigationBarsPadding()
          .padding(16.dp)
      ) {
        Text(
          text = currentPhoto.caption,
          color = Color.White,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Photo: ${currentPhoto.photographer}",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelSmall
          )
          Text(
            text = gallery.title,
            color = NezoraCrimson,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
