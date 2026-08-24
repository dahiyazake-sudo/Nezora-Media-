package com.example.ui.screens.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Event
import com.example.data.model.TicketTier
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShareDeepLinkHelper
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraCyan
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val events by viewModel.events.collectAsState()

  val event = remember(events, uiState.activeEventId) {
    events.firstOrNull { it.id == uiState.activeEventId } ?: events.firstOrNull()
  }

  var showRegistrationDialog by remember { mutableStateOf<TicketTier?>(null) }

  if (event == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Event not found")
    }
    return
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Event Details", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBackClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { viewModel.toggleEventSaved(event.id) }) {
            Icon(
              imageVector = if (event.isSavedByMe) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = "Save Event",
              tint = if (event.isSavedByMe) NezoraGold else MaterialTheme.colorScheme.onSurface
            )
          }
          IconButton(
            onClick = {
              ShareDeepLinkHelper.shareEvent(context, event.title, event.date, event.venue, event.id)
            }
          ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
          }
        }
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Pass Pricing",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = event.ticketTiers.firstOrNull()?.price ?: "Free Entry",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Black,
              color = NezoraGold
            )
          }

          Button(
            onClick = {
              showRegistrationDialog = event.ticketTiers.firstOrNull() ?: TicketTier("General Pass", "Free", "Admission")
            },
            colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("event_get_tickets_btn")
          ) {
            Icon(imageVector = Icons.Default.ConfirmationNumber, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Get Tickets / Passes", fontWeight = FontWeight.Bold)
          }
        }
      }
    },
    modifier = modifier
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(bottom = 24.dp)
    ) {
      // Event Hero Poster
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
        ) {
          AsyncImage(
            model = event.posterUrl,
            contentDescription = event.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      // Title & Key Info
      item {
        Column(modifier = Modifier.padding(16.dp)) {
          CategoryBadge(name = event.category, isHighlight = true)

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = event.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Information Cards Grid
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              // Date & Time
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.CalendarMonth,
                  contentDescription = null,
                  tint = NezoraCrimson,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = event.date,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "${event.startTime} - ${event.endTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

              // Venue
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = NezoraCyan,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = event.venue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = event.city,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

              // Organizer & Contact
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Business,
                  contentDescription = null,
                  tint = NezoraGold,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Organized by ${event.organizer}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "Contact: ${event.contactEmail} • ${event.contactPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Calendar Reminder Button
          FilledTonalButton(
            onClick = { viewModel.toggleEventReminder(event.id) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("event_reminder_btn")
          ) {
            Icon(
              imageVector = if (event.hasReminderSet) Icons.Default.AlarmOn else Icons.Outlined.Alarm,
              contentDescription = null,
              tint = if (event.hasReminderSet) NezoraGold else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (event.hasReminderSet) "Reminder Active (24hr Alert)" else "Set Calendar Reminder",
              fontWeight = FontWeight.SemiBold
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          Text(
            text = "About This Event",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = event.description,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
      }

      // Ticket Tiers
      item {
        SectionHeader(
          title = "Pass Categories & VIP Options",
          subtitle = "Select your access pass"
        )
      }

      items(event.ticketTiers) { tier ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = tier.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = tier.benefits,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = tier.price,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = NezoraGold
              )
              Button(
                onClick = { showRegistrationDialog = tier },
                colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(32.dp)
              ) {
                Text("Select", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }

  // Registration Dialog
  if (showRegistrationDialog != null) {
    val tier = showRegistrationDialog!!
    AlertDialog(
      onDismissRequest = { showRegistrationDialog = null },
      title = { Text("Confirm Event Pass: ${tier.name}") },
      text = {
        Column {
          Text("Pass Type: ${tier.name} (${tier.price})")
          Spacer(modifier = Modifier.height(4.dp))
          Text("Venue: ${event.venue}, ${event.city}")
          Spacer(modifier = Modifier.height(4.dp))
          Text("Date: ${event.date} at ${event.startTime}")
          Spacer(modifier = Modifier.height(8.dp))
          Text("A digital pass with dynamic QR check-in will be generated for your Nezora profile.")
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.registerForEvent(event.id)
            showRegistrationDialog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson)
        ) {
          Text("Confirm Pass Registration", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showRegistrationDialog = null }) {
          Text("Cancel")
        }
      }
    )
  }
}
