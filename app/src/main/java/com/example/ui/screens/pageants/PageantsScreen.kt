package com.example.ui.screens.pageants

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CompetitionFeaturedCard
import com.example.ui.components.EmptyStateView
import com.example.ui.viewmodel.MainViewModel

@Composable
fun PageantsScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val competitions by viewModel.competitions.collectAsState()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    item {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
          text = "Nezora Pageants & Competitions",
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Official voting portal for beauty pageants, cultural awards and talent showcases",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    if (competitions.isEmpty()) {
      item {
        EmptyStateView(
          title = "No active pageants right now",
          message = "Upcoming seasons and competitions will appear here soon."
        )
      }
    } else {
      items(competitions, key = { it.id }) { comp ->
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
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
