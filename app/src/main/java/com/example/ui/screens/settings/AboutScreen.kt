package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraCrimsonDark
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("About Nezora Media", fontWeight = FontWeight.Bold) },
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
      contentPadding = PaddingValues(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      item {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.linearGradient(
                listOf(NezoraCrimson, NezoraCrimsonDark)
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Text("N", color = Color.White, fontWeight = FontWeight.Black, fontSize = 42.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text("NEZORA", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
          Spacer(modifier = Modifier.width(6.dp))
          Text("MEDIA", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = NezoraCrimson)
        }

        Text(
          text = "The Digital Media Platform for Africa & The World",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))
      }

      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Our Mission",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = NezoraCrimson
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Nezora Media is dedicated to empowering voices, celebrating African culture, delivering unbiased breaking journalism, highlighting pageantry excellence, and showcasing high-octane creative productions to global audiences.",
              style = MaterialTheme.typography.bodyMedium,
              lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "Pillars of Coverage",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = NezoraGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            val pillars = listOf(
              "• Investigative Journalism & Breaking News",
              "• Entertainment, Music & Film Exclusives",
              "• High-Definition Red Carpet Photography",
              "• Verified Digital Voting for Pageants & Competitions",
              "• Summits, Concerts & Live Broadcast Events"
            )
            pillars.forEach { pillar ->
              Text(
                text = pillar,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 2.dp)
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Contact & Newsroom Inquiries",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Editorial Desk: newsroom@nezora.media", style = MaterialTheme.typography.bodySmall)
            Text("Events & Partnerships: events@nezora.media", style = MaterialTheme.typography.bodySmall)
            Text("Pageants & Competitions: voting@nezora.media", style = MaterialTheme.typography.bodySmall)
            Text("Press Phone: +254 (0) 700 892 100", style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "© 2026 Nezora Media Corporation. All rights reserved.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
