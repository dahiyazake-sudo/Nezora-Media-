package com.example.ui.screens.pageants

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Competition
import com.example.data.model.Contestant
import com.example.ui.components.ShareDeepLinkHelper
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionDetailScreen(
  viewModel: MainViewModel,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val competitions by viewModel.competitions.collectAsState()
  val votedContestants by viewModel.votedContestants.collectAsState()

  val competition = remember(competitions, uiState.activeCompetitionId) {
    competitions.firstOrNull { it.id == uiState.activeCompetitionId } ?: competitions.firstOrNull()
  }

  var selectedContestantForBio by remember { mutableStateOf<Contestant?>(null) }
  var confirmVoteContestant by remember { mutableStateOf<Contestant?>(null) }

  if (competition == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Competition not found")
    }
    return
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = competition.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Bold
          )
        },
        navigationIcon = {
          IconButton(onClick = onBackClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = {
              ShareDeepLinkHelper.shareCompetition(context, competition.title, competition.id)
            }
          ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share Competition")
          }
        }
      )
    },
    modifier = modifier
  ) { padding ->
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Header Banner & Rules
      item(span = { GridItemSpan(2) }) {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(16.dp))
          ) {
            AsyncImage(
              model = competition.bannerUrl,
              contentDescription = competition.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                  )
                )
            )

            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
            ) {
              Surface(
                color = if (competition.isVotingOpen) NezoraGold else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(6.dp)
              ) {
                Text(
                  text = if (competition.isVotingOpen) "OFFICIAL VOTING OPEN" else "VOTING CLOSED",
                  color = if (competition.isVotingOpen) Color.Black else MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Black,
                  fontSize = 11.sp,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = competition.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Description & Tally Info
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = competition.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "Venue: ${competition.venue}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "Dates: ${competition.startDate} - ${competition.endDate}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Total Network Votes Cast:",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "${competition.totalVotesCast}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                  color = NezoraGold
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "Official Contestants (${competition.contestants.size})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Contestants Cards Grid
      items(competition.contestants, key = { it.id }) { contestant ->
        val hasVotedForThis = votedContestants.contains(contestant.id)
        val votePercentage = if (competition.totalVotesCast > 0) {
          (contestant.votesCount.toFloat() / competition.totalVotesCast.toFloat() * 100).toInt()
        } else 0

        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { selectedContestantForBio = contestant }
            .testTag("contestant_card_${contestant.id}")
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
            ) {
              AsyncImage(
                model = contestant.photoUrl,
                contentDescription = contestant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )

              Surface(
                color = Color.Black.copy(alpha = 0.75f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                  .align(Alignment.TopStart)
                  .padding(8.dp)
              ) {
                Text(
                  text = "#${contestant.number}",
                  color = Color.White,
                  fontWeight = FontWeight.Black,
                  fontSize = 11.sp,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }

              if (hasVotedForThis) {
                Surface(
                  color = NezoraGold,
                  shape = CircleShape,
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Voted",
                    tint = Color.Black,
                    modifier = Modifier
                      .size(24.dp)
                      .padding(4.dp)
                  )
                }
              }
            }

            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = contestant.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )

              Text(
                text = "${contestant.age} yrs • ${contestant.city}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(6.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "${contestant.votesCount} votes",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = NezoraGold
                )
                Text(
                  text = "$votePercentage%",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Spacer(modifier = Modifier.height(4.dp))

              LinearProgressIndicator(
                progress = { votePercentage / 100f },
                color = NezoraGold,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
              )

              Spacer(modifier = Modifier.height(10.dp))

              Button(
                onClick = {
                  if (competition.isVotingOpen) {
                    confirmVoteContestant = contestant
                  }
                },
                enabled = competition.isVotingOpen,
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (hasVotedForThis) MaterialTheme.colorScheme.secondary else NezoraCrimson
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth().height(36.dp).testTag("vote_button_${contestant.id}")
              ) {
                Icon(
                  imageVector = if (hasVotedForThis) Icons.Default.Check else Icons.Default.HowToVote,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (hasVotedForThis) "Voted" else "Vote Now",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }

  // Confirm Vote Dialog
  if (confirmVoteContestant != null) {
    val contestant = confirmVoteContestant!!
    AlertDialog(
      onDismissRequest = { confirmVoteContestant = null },
      title = { Text("Cast Verified Vote") },
      text = {
        Column {
          Text("Are you sure you want to cast your official daily vote for Contestant #${contestant.number}: ${contestant.name} representing ${contestant.city}?")
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Your vote is cryptographically verified to prevent fraudulent duplicate voting.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.castVote(competition.id, contestant.id)
            confirmVoteContestant = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson)
        ) {
          Text("Confirm & Submit Vote", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmVoteContestant = null }) {
          Text("Cancel")
        }
      }
    )
  }

  // Contestant Bio Modal
  if (selectedContestantForBio != null) {
    val contestant = selectedContestantForBio!!
    AlertDialog(
      onDismissRequest = { selectedContestantForBio = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(contestant.name, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            color = NezoraGold,
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = "#${contestant.number}",
              color = Color.Black,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      },
      text = {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(200.dp)
              .clip(RoundedCornerShape(12.dp))
          ) {
            AsyncImage(
              model = contestant.photoUrl,
              contentDescription = contestant.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Representing: ${contestant.city} • Age: ${contestant.age}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = contestant.bio,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            selectedContestantForBio = null
            confirmVoteContestant = contestant
          },
          colors = ButtonDefaults.buttonColors(containerColor = NezoraCrimson)
        ) {
          Text("Vote for ${contestant.name.split(" ").first()}", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedContestantForBio = null }) {
          Text("Close")
        }
      }
    )
  }
}
