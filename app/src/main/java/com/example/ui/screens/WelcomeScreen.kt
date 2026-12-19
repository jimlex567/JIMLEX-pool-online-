package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerMessage
import com.example.ui.components.BannerNotice
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JimlexBrandLogo
import com.example.ui.components.LuxuryOutlineButton
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.SageSecondary
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
  hasSavedGuest: Boolean,
  savedGuestName: String?,
  bannerMessage: BannerMessage?,
  onDismissBanner: () -> Unit,
  onContinueAsGuest: () -> Unit,
  onCreateAccount: () -> Unit,
  onSignIn: () -> Unit,
) {
  var heroVisible by remember { mutableStateOf(false) }
  var actionsVisible by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    heroVisible = true
    delay(140)
    actionsVisible = true
  }

  val ambient = rememberInfiniteTransition(label = "welcome_ambient")
  val glowPulse by ambient.animateFloat(
    initialValue = 0.22f,
    targetValue = 0.42f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "glow_pulse",
  )
  val bgScale by ambient.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.045f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "bg_breathe",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianFelt),
  ) {
    // Full-bleed photorealistic emerald billiards table with subtle Ken Burns breathing motion
    Image(
      painter = painterResource(id = R.drawable.img_pool_welcome_bg_1797648251440),
      contentDescription = stringResource(R.string.cd_pool_table_bg),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = bgScale
          scaleY = bgScale
        },
    )

    // Atmospheric emerald & dark obsidian scrim for effortless readability
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to ObsidianFelt.copy(alpha = 0.86f),
              0.28f to ObsidianFelt.copy(alpha = 0.46f),
              0.55f to ObsidianFelt.copy(alpha = 0.62f),
              0.82f to ObsidianFelt.copy(alpha = 0.90f),
              1.0f to ObsidianFelt.copy(alpha = 0.98f),
            )
          )
        ),
    )

    // Subtle animated gold overhead lamp shimmer & floating chalk particles
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(GoldLight.copy(alpha = glowPulse * 0.45f), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.14f),
          radius = size.width * 0.72f,
        ),
        radius = size.width * 0.72f,
        center = Offset(size.width * 0.5f, size.height * 0.14f),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(EmeraldPrimary.copy(alpha = glowPulse * 0.35f), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.64f),
          radius = size.width * 0.62f,
        ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.5f, size.height * 0.64f),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Club Badge
      Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianFelt.copy(alpha = 0.62f),
        modifier = Modifier.padding(top = 6.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Canvas(modifier = Modifier.height(7.dp).widthIn(min = 7.dp)) {
            drawCircle(color = EmeraldBright, radius = size.minDimension / 2f)
          }
          Text(
            text = "8-BALL CHAMPIONSHIP LOUNGE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = GoldLight,
          )
        }
      }

      if (bannerMessage != null) {
        Spacer(Modifier.height(14.dp))
        BannerNotice(
          message = bannerMessage,
          onDismiss = onDismissBanner,
          modifier = Modifier.widthIn(max = 520.dp),
        )
      }

      Spacer(Modifier.weight(0.55f))

      AnimatedVisibility(
        visible = heroVisible,
        enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { -it / 5 },
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.widthIn(max = 520.dp),
        ) {
          JimlexBrandLogo()
          Spacer(Modifier.height(26.dp))
          Text(
            text = stringResource(R.string.welcome_headline),
            style = MaterialTheme.typography.displayMedium.copy(
              fontSize = 28.sp,
              lineHeight = 35.sp,
            ),
            color = IvoryText,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.welcome_subheadline),
            style = MaterialTheme.typography.bodyLarge,
            color = SageSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
          )
        }
      }

      Spacer(Modifier.weight(0.9f))

      AnimatedVisibility(
        visible = actionsVisible,
        enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 4 },
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          GoldPrimaryButton(
            text = if (hasSavedGuest && !savedGuestName.isNullOrBlank()) {
              "RESUME AS ${savedGuestName.uppercase()}"
            } else {
              stringResource(R.string.cta_continue_guest)
            },
            leadingIcon = Icons.Filled.PlayArrow,
            onClick = onContinueAsGuest,
            modifier = Modifier.testTag("continue_guest_button"),
          )

          EmeraldActionButton(
            text = stringResource(R.string.cta_create_account),
            leadingIcon = Icons.Filled.PersonAdd,
            onClick = onCreateAccount,
            modifier = Modifier.testTag("create_account_button"),
          )

          LuxuryOutlineButton(
            text = stringResource(R.string.cta_sign_in),
            leadingIcon = Icons.AutoMirrored.Filled.Login,
            accentColor = GoldPrimary,
            onClick = onSignIn,
            modifier = Modifier.testTag("sign_in_button"),
          )

          Spacer(Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = SageSecondary.copy(alpha = 0.85f),
              modifier = Modifier.height(15.dp),
            )
            Text(
              text = stringResource(R.string.guest_notice_short),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = SageSecondary.copy(alpha = 0.9f),
              textAlign = TextAlign.Center,
            )
          }
          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}
