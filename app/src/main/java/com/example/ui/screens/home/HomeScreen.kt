package com.example.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val articles by viewModel.articles.collectAsState()
  val videos by viewModel.videos.collectAsState()
  val events by viewModel.events.collectAsState()
  val competitions by viewModel.competitions.collectAsState()
  val galleries by viewModel.photoGalleries.collectAsState()
  val uiState by viewModel.uiState.collectAsState()

  val featuredArticles = remember(articles) { articles.filter { it.isFeatured } }
  val breakingArticles = remember(articles) { articles.filter { it.isBreaking } }
  val trendingArticles = remember(articles) { articles.filter { it.isTrending } }
  val latestArticles = remember(articles) { articles.take(5) }
  val interviewArticles = remember(articles) { articles.filter { it.category.equals("Interviews", ignoreCase = true) } }
  val featuredVideo = remember(videos) { videos.firstOrNull { it.isFeatured } ?: videos.firstOrNull() }

  val pagerState = rememberPagerState(pageCount = { if (featuredArticles.isNotEmpty()) featuredArticles.size else 1 })

  PullToRefreshBox(
    isRefreshing = uiState.isRefreshing,
    onRefresh = { viewModel.refreshHome() },
    modifier = modifier.fillMaxSize().testTag("home_screen_pull_refresh")
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      // 1. Breaking News Ticker if available
      if (breakingArticles.isNotEmpty()) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            BreakingNewsTicker(
              headline = breakingArticles.first().headline,
              onClick = { viewModel.openArticleDetail(breakingArticles.first().id) }
            )
          }
        }
      }

      // 2. Featured Stories Hero Pager
      if (featuredArticles.isNotEmpty()) {
        item {
          Column(modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)) {
            HorizontalPager(
              state = pagerState,
              contentPadding = PaddingValues(horizontal = 16.dp),
              pageSpacing = 12.dp,
              modifier = Modifier.fillMaxWidth()
            ) { page ->
              val article = featuredArticles[page]
              FeaturedStoryHeroCard(
                article = article,
                onClick = { viewModel.openArticleDetail(article.id) },
                onBookmarkClick = { viewModel.toggleArticleBookmark(article.id) }
              )
            }

            // Pager Indicator Dots
            if (featuredArticles.size > 1) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
              ) {
                repeat(featuredArticles.size) { iteration ->
                  val isSelected = pagerState.currentPage == iteration
                  Box(
                    modifier = Modifier
                      .padding(horizontal = 4.dp)
                      .height(6.dp)
                      .width(if (isSelected) 24.dp else 6.dp)
                      .clip(CircleShape)
                      .background(if (isSelected) NezoraCrimson else MaterialTheme.colorScheme.outline)
                  )
                }
              }
            }
          }
        }
      }

      // 3. Trending Stories Carousel
      if (trendingArticles.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Trending Now",
            subtitle = "Most engaged stories across the network",
            onActionClick = { viewModel.navigateToTab(MainTab.EXPLORE) }
          )

          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(vertical = 8.dp)
          ) {
            items(trendingArticles, key = { it.id }) { article ->
              TrendingArticlePill(
                article = article,
                onClick = { viewModel.openArticleDetail(article.id) }
              )
            }
          }
        }
      }

      // 4. Featured Video Section
      if (featuredVideo != null) {
        item {
          SectionHeader(
            title = "Featured Broadcast",
            subtitle = "Exclusive video report & studio spotlight",
            actionLabel = "All Videos",
            onActionClick = { viewModel.navigateToTab(MainTab.MEDIA) }
          )

          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            VideoHubCard(
              video = featuredVideo,
              onClick = { viewModel.openVideoPlayer(featuredVideo.id) }
            )
          }
        }
      }

      // 5. Pageants & Competitions Spotlight
      if (competitions.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Pageants & Competitions",
            subtitle = "Live voting, queen crowns & awards",
            actionLabel = "Vote Now",
            onActionClick = { viewModel.navigateToTab(MainTab.PAGEANTS) }
          )

          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(vertical = 8.dp)
          ) {
            items(competitions, key = { it.id }) { comp ->
              Box(modifier = Modifier.width(300.dp)) {
                CompetitionFeaturedCard(
                  competition = comp,
                  onClick = { viewModel.openCompetitionDetail(comp.id) },
                  onVoteClick = { viewModel.openCompetitionDetail(comp.id) }
                )
              }
            }
          }
        }
      }

      // 6. Upcoming Events
      if (events.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Upcoming Events & Galas",
            subtitle = "Summits, red carpets & music concerts",
            actionLabel = "All Events",
            onActionClick = { viewModel.navigateToTab(MainTab.EVENTS) }
          )

          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(vertical = 8.dp)
          ) {
            items(events, key = { it.id }) { event ->
              Box(modifier = Modifier.width(280.dp)) {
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

      // 7. Photo Stories Galleries
      if (galleries.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Photo Stories",
            subtitle = "Capturing moments of heritage & urban life",
            actionLabel = "View Galleries",
            onActionClick = { viewModel.navigateToTab(MainTab.MEDIA) }
          )

          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(vertical = 8.dp)
          ) {
            items(galleries, key = { it.id }) { gallery ->
              PhotoGalleryCard(
                gallery = gallery,
                onClick = { viewModel.openPhotoGallery(gallery.id) }
              )
            }
          }
        }
      }

      // 8. Latest News & Articles Feed
      item {
        SectionHeader(
          title = "Latest Stories",
          subtitle = "Fresh reporting from the Nezora Newsroom",
          actionLabel = "Explore More",
          onActionClick = { viewModel.navigateToTab(MainTab.EXPLORE) }
        )
      }

      items(latestArticles, key = { "latest_${it.id}" }) { article ->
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
}

@Composable
fun TrendingArticlePill(
  article: Article,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant
    ),
    modifier = modifier
      .width(240.dp)
      .clickable { onClick() }
      .testTag("trending_pill_${article.id}")
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(120.dp)
      ) {
        AsyncImage(
          model = article.coverImageUrl,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
        ) {
          CategoryBadge(name = article.category, isHighlight = false)
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = article.headline,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = article.publishedAt,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Favorite,
              contentDescription = null,
              tint = NezoraCrimson,
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${article.likesCount}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
fun PhotoGalleryCard(
  gallery: PhotoGallery,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant
    ),
    modifier = modifier
      .width(260.dp)
      .clickable { onClick() }
      .testTag("gallery_card_${gallery.id}")
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(150.dp)
      ) {
        AsyncImage(
          model = gallery.coverImageUrl,
          contentDescription = gallery.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        Surface(
          color = Color.Black.copy(alpha = 0.75f),
          shape = RoundedCornerShape(6.dp),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.PhotoLibrary,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${gallery.photos.size} Photos",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          }
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = gallery.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "By ${gallery.authorName}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
