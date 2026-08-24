package com.example.ui.screens.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EventCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NezoraCrimson
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val events by viewModel.events.collectAsState()
  var selectedTab by remember { mutableStateOf(0) } // 0: Upcoming, 1: Featured, 2: Past

  val filteredEvents = remember(events, selectedTab) {
    when (selectedTab) {
      0 -> events.filter { !it.isPast }
      1 -> events.filter { it.isFeatured }
      2 -> events.filter { it.isPast }
      else -> events
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 90.dp)
  ) {
    item {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
          text = "Nezora Events & Galas",
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Summits, pageants, red carpets, music festivals and masterclasses",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    item {
      PrimaryTabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        divider = {}
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Upcoming (${events.count { !it.isPast }})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Featured (${events.count { it.isFeatured }})", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = { Text("Past Archive", fontWeight = FontWeight.Bold) }
        )
      }
    }

    if (filteredEvents.isEmpty()) {
      item {
        EmptyStateView(
          title = "No events scheduled",
          message = "Stay tuned as new summits, galas, and concert dates are announced soon."
        )
      }
    } else {
      items(filteredEvents, key = { it.id }) { event ->
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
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
