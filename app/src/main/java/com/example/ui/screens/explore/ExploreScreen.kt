package com.example.ui.screens.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.NezoraCrimson
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsState()
  val articles by viewModel.articles.collectAsState()
  val videos by viewModel.videos.collectAsState()
  val events by viewModel.events.collectAsState()
  val competitions by viewModel.competitions.collectAsState()
  val categories by viewModel.categories.collectAsState()

  var selectedTypeFilter by remember { mutableStateOf("All") } // "All", "Articles", "Videos", "Events", "Pageants"

  val filteredArticles = remember(articles, uiState.searchQuery, uiState.selectedCategoryFilter) {
    articles.filter { article ->
      val matchesQuery = uiState.searchQuery.isBlank() ||
        article.headline.contains(uiState.searchQuery, ignoreCase = true) ||
        article.content.contains(uiState.searchQuery, ignoreCase = true) ||
        article.tags.any { it.contains(uiState.searchQuery, ignoreCase = true) }
      val matchesCategory = uiState.selectedCategoryFilter == "All" ||
        article.category.equals(uiState.selectedCategoryFilter, ignoreCase = true)
      matchesQuery && matchesCategory
    }
  }

  val filteredVideos = remember(videos, uiState.searchQuery, uiState.selectedCategoryFilter) {
    videos.filter { video ->
      val matchesQuery = uiState.searchQuery.isBlank() ||
        video.title.contains(uiState.searchQuery, ignoreCase = true) ||
        video.description.contains(uiState.searchQuery, ignoreCase = true)
      val matchesCategory = uiState.selectedCategoryFilter == "All" ||
        video.category.equals(uiState.selectedCategoryFilter, ignoreCase = true)
      matchesQuery && matchesCategory
    }
  }

  val filteredEvents = remember(events, uiState.searchQuery, uiState.selectedCategoryFilter) {
    events.filter { event ->
      val matchesQuery = uiState.searchQuery.isBlank() ||
        event.title.contains(uiState.searchQuery, ignoreCase = true) ||
        event.city.contains(uiState.searchQuery, ignoreCase = true)
      val matchesCategory = uiState.selectedCategoryFilter == "All" ||
        event.category.equals(uiState.selectedCategoryFilter, ignoreCase = true)
      matchesQuery && matchesCategory
    }
  }

  val filteredCompetitions = remember(competitions, uiState.searchQuery, uiState.selectedCategoryFilter) {
    competitions.filter { comp ->
      val matchesQuery = uiState.searchQuery.isBlank() ||
        comp.title.contains(uiState.searchQuery, ignoreCase = true) ||
        comp.subtitle.contains(uiState.searchQuery, ignoreCase = true)
      val matchesCategory = uiState.selectedCategoryFilter == "All" ||
        comp.category.equals(uiState.selectedCategoryFilter, ignoreCase = true)
      matchesQuery && matchesCategory
    }
  }

  val totalResults = filteredArticles.size + filteredVideos.size + filteredEvents.size + filteredCompetitions.size

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    // 1. Search Bar
    item {
      Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = { viewModel.setSearchQuery(it) },
          placeholder = { Text("Search news, videos, events, pageants...") },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotBlank()) {
              IconButton(onClick = { viewModel.setSearchQuery("") }) {
                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("explore_search_input")
        )
      }
    }

    // 2. Recent Searches (when search query is blank)
    if (uiState.searchQuery.isBlank() && uiState.recentSearches.isNotEmpty()) {
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
          Text(
            text = "Trending Topics & Recent Searches",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.recentSearches) { tag ->
              SuggestionChip(
                onClick = { viewModel.setSearchQuery(tag) },
                label = { Text(tag) }
              )
            }
          }
        }
      }
    }

    // 3. Category Filter Chips
    item {
      CategoryTabsRow(
        categories = categories,
        selectedCategory = uiState.selectedCategoryFilter,
        onSelectCategory = { viewModel.selectCategoryFilter(it) }
      )
    }

    // 4. Content Type Filter Tabs
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("All", "Articles", "Videos", "Events", "Pageants").forEach { type ->
          FilterChip(
            selected = selectedTypeFilter == type,
            onClick = { selectedTypeFilter = type },
            label = { Text(type) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = NezoraCrimson,
              selectedLabelColor = Color.White
            )
          )
        }
      }
    }

    // 5. Results Count
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (uiState.searchQuery.isNotBlank() || uiState.selectedCategoryFilter != "All") {
            "Found $totalResults results"
          } else {
            "Explore Nezora Media Hub"
          },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )

        if (uiState.searchQuery.isNotBlank() || uiState.selectedCategoryFilter != "All") {
          TextButton(
            onClick = {
              viewModel.setSearchQuery("")
              viewModel.selectCategoryFilter("All")
            }
          ) {
            Text("Reset Filters", color = NezoraCrimson, fontSize = 12.sp)
          }
        }
      }
    }

    // 6. Content list or Empty State
    if (totalResults == 0) {
      item {
        EmptyStateView(
          title = "No results found",
          message = "We couldn't find matches for \"${uiState.searchQuery}\". Try adjusting your keywords or category filters."
        )
      }
    } else {
      // Articles
      if (selectedTypeFilter in listOf("All", "Articles") && filteredArticles.isNotEmpty()) {
        item {
          SectionHeader(title = "Articles (${filteredArticles.size})")
        }
        items(filteredArticles, key = { "art_${it.id}" }) { article ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            ArticleStandardCard(
              article = article,
              onClick = { viewModel.openArticleDetail(article.id) },
              onBookmarkClick = { viewModel.toggleArticleBookmark(article.id) }
            )
          }
        }
      }

      // Videos
      if (selectedTypeFilter in listOf("All", "Videos") && filteredVideos.isNotEmpty()) {
        item {
          SectionHeader(title = "Videos (${filteredVideos.size})")
        }
        items(filteredVideos, key = { "vid_${it.id}" }) { video ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            VideoHubCard(
              video = video,
              onClick = { viewModel.openVideoPlayer(video.id) }
            )
          }
        }
      }

      // Events
      if (selectedTypeFilter in listOf("All", "Events") && filteredEvents.isNotEmpty()) {
        item {
          SectionHeader(title = "Events (${filteredEvents.size})")
        }
        items(filteredEvents, key = { "evt_${it.id}" }) { event ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            EventCard(
              event = event,
              onClick = { viewModel.openEventDetail(event.id) },
              onSaveClick = { viewModel.toggleEventSaved(event.id) }
            )
          }
        }
      }

      // Pageants
      if (selectedTypeFilter in listOf("All", "Pageants") && filteredCompetitions.isNotEmpty()) {
        item {
          SectionHeader(title = "Pageants & Competitions (${filteredCompetitions.size})")
        }
        items(filteredCompetitions, key = { "comp_${it.id}" }) { comp ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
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
}
