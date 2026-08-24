package com.example.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SplashScreen() {
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_scale"
  )

  var startAnimation by remember { mutableStateOf(false) }
  val alphaAnim by animateFloatAsState(
    targetValue = if (startAnimation) 1f else 0f,
    animationSpec = tween(durationMillis = 1000),
    label = "alpha"
  )

  LaunchedEffect(Unit) {
    startAnimation = true
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            NezoraObsidian,
            NezoraSlateDark,
            Color(0xFF020617)
          )
        )
      ),
    contentAlignment = Alignment.Center
  ) {
    // Ambient Glow Circle
    Box(
      modifier = Modifier
        .size(260.dp)
        .scale(pulseScale)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            listOf(
              NezoraCrimson.copy(alpha = 0.25f),
              Color.Transparent
            )
          )
        )
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .alpha(alphaAnim)
        .padding(24.dp)
    ) {
      // Emblem Icon
      Box(
        modifier = Modifier
          .size(90.dp)
          .scale(pulseScale)
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.linearGradient(
              listOf(NezoraCrimson, NezoraCrimsonDark)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "N",
          color = Color.White,
          fontWeight = FontWeight.Black,
          fontSize = 54.sp
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "NEZORA",
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Black,
          letterSpacing = 3.sp,
          color = Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "MEDIA",
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Bold,
          letterSpacing = 3.sp,
          color = NezoraCrimson
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "NEWS • CULTURE • PAGEANTS • BROADCAST",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp,
        color = DarkTextSecondary
      )
    }

    // Bottom tagline & version
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .navigationBarsPadding()
        .padding(bottom = 28.dp)
    ) {
      Text(
        text = "The Pulse of African & Global Media",
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = DarkTextMuted
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "v1.0.0 Production Edition",
        style = MaterialTheme.typography.labelSmall,
        color = DarkTextMuted.copy(alpha = 0.6f)
      )
    }
  }
}
