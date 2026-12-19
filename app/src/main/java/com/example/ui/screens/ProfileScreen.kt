package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerMessage
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.data.RankTier
import com.example.ui.components.BannerNotice
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryOutlineButton
import com.example.ui.components.PoolBallAvatar
import com.example.ui.components.PremiumTextField
import com.example.ui.components.StatTile
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DeepBaize
import com.example.ui.theme.ElevatedBaize
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.RubyError
import com.example.ui.theme.SageSecondary

@Composable
fun ProfileScreen(
  player: PlayerProfile,
  bannerMessage: BannerMessage?,
  onDismissBanner: () -> Unit,
  onUpdateUsername: (String, (String?) -> Unit) -> Unit,
  onSelectAvatar: (PlayerAvatar) -> Unit,
  onUpgradeAccount: () -> Unit,
  onSignOut: (clearGuestData: Boolean) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val clipboard = LocalClipboardManager.current
  var showEditUsername by remember { mutableStateOf(false) }
  var showSignOutConfirm by remember { mutableStateOf(false) }
  var idCopied by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(DeepBaize, ObsidianFelt, ObsidianFelt))),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = GoldLight,
          )
        }
        Spacer(Modifier.weight(1f))
        Text(
          text = "PLAYER PROFILE",
          style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.6.sp),
          color = IvoryText,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(48.dp))
      }

      Spacer(Modifier.height(14.dp))

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (bannerMessage != null) {
          BannerNotice(message = bannerMessage, onDismiss = onDismissBanner)
        }

        // Identity Hero Card
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = DeepBaize,
          border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PoolBallAvatar(avatar = player.avatar, size = 92.dp, selected = true)

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = player.username,
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText,
              )
              IconButton(
                onClick = { showEditUsername = true },
                modifier = Modifier.testTag("edit_username_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Edit,
                  contentDescription = "Edit username",
                  tint = GoldLight,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Rank & XP Badge
            Surface(
              shape = RoundedCornerShape(50),
              color = player.rank.badgeColor.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, player.rank.badgeColor.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "${player.rank.label.uppercase()} • ${player.xp} XP",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = player.rank.badgeColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }

            // Unique Player ID row
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = ElevatedBaize,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  clipboard.setText(AnnotatedString(player.playerId))
                  idCopied = true
                },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "UNIQUE PLAYER ID",
                    style = MaterialTheme.typography.labelSmall,
                    color = SageSecondary,
                  )
                  Text(
                    text = player.playerId,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontFamily = JetBrainsMonoFontFamily,
                    ),
                    color = IvoryText,
                    maxLines = 1,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = if (idCopied) "COPIED" else "COPY",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idCopied) EmeraldBright else GoldLight,
                  )
                  Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_code),
                    tint = if (idCopied) EmeraldBright else GoldLight,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }

            // Account verification status
            if (!player.isGuest) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = EmeraldBright,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${player.email ?: "Google Account"}${if (player.isEmailVerified) " • Verified" else ""}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = EmeraldBright,
                )
              }
              if (!player.migratedFromGuestId.isNullOrBlank()) {
                Text(
                  text = "Upgraded from guest ${player.migratedFromGuestId}",
                  style = MaterialTheme.typography.labelSmall,
                  color = SageSecondary,
                )
              }
            }
          }
        }

        // XP Progress toward Next Tier
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = DeepBaize,
          border = BorderStroke(1.dp, EmeraldBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val nextTierText = if (player.rank == RankTier.GRANDMASTER) {
              "Maximum Rank Achieved"
            } else {
              "${player.rank.nextXp - player.xp} XP to next rank"
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "RANK PROGRESSION",
                style = MaterialTheme.typography.labelSmall,
                color = GoldLight,
              )
              Text(
                text = nextTierText,
                style = MaterialTheme.typography.labelSmall,
                color = SageSecondary,
              )
            }
            LinearProgressIndicator(
              progress = { player.rankProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(5.dp)),
              color = GoldLight,
              trackColor = ElevatedBaize,
            )
          }
        }

        // Full Match Statistics Grid
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatTile("PLAYED", player.matchesPlayed.toString(), Modifier.weight(1f))
          StatTile("WON", player.matchesWon.toString(), Modifier.weight(1f), EmeraldBright)
          StatTile("LOST", player.matchesLost.toString(), Modifier.weight(1f), RubyError)
          StatTile("WIN %", "${player.winRatePercent}%", Modifier.weight(1f), GoldLight)
        }

        // Avatar Selector
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = DeepBaize,
          border = BorderStroke(1.dp, EmeraldBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = "CHOOSE AVATAR",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
              color = GoldLight,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              items(PlayerAvatar.entries) { avatar ->
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  PoolBallAvatar(
                    avatar = avatar,
                    size = 56.dp,
                    selected = player.avatarId == avatar.id,
                    onClick = { onSelectAvatar(avatar) },
                  )
                  Text(
                    text = avatar.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (player.avatarId == avatar.id) GoldLight else SageSecondary,
                  )
                }
              }
            }
          }
        }

        // Guest Upgrade Reminder
        if (player.isGuest) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = AmberContainer.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.WarningAmber,
                  contentDescription = null,
                  tint = AmberWarning,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Guest Progress Is Device-Specific",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                  color = AmberWarning,
                )
              }
              Text(
                text = stringResource(R.string.guest_notice_detail),
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryText.copy(alpha = 0.9f),
              )
              GoldPrimaryButton(
                text = "UPGRADE ACCOUNT",
                leadingIcon = Icons.Filled.Upgrade,
                onClick = onUpgradeAccount,
                modifier = Modifier.testTag("profile_upgrade_button"),
              )
            }
          }
        }

        LuxuryOutlineButton(
          text = if (player.isGuest) "SIGN OUT OF GUEST SESSION" else "SIGN OUT",
          leadingIcon = Icons.AutoMirrored.Filled.Logout,
          accentColor = RubyError,
          onClick = { showSignOutConfirm = true },
          modifier = Modifier.testTag("sign_out_button"),
        )

        Spacer(Modifier.height(14.dp))
      }
    }
  }

  if (showEditUsername) {
    EditUsernameDialog(
      currentName = player.username,
      onDismiss = { showEditUsername = false },
      onSave = { newName, cb ->
        onUpdateUsername(newName) { err ->
          if (err == null) showEditUsername = false
          cb(err)
        }
      },
    )
  }

  if (showSignOutConfirm) {
    AlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      containerColor = DeepBaize,
      titleContentColor = IvoryText,
      textContentColor = SageSecondary,
      title = {
        Text(
          text = if (player.isGuest) "Sign Out of Guest Session?" else "Sign Out?",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text = if (player.isGuest) {
            "You can return to the welcome screen while keeping your device progress, or permanently clear this guest session."
          } else {
            "You will return to the welcome screen. Your cloud stats remain safely stored in Firebase."
          }
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutConfirm = false
            onSignOut(false)
          },
        ) {
          Text(
            text = if (player.isGuest) "KEEP & EXIT" else "SIGN OUT",
            color = GoldLight,
            fontWeight = FontWeight.Bold,
          )
        }
      },
      dismissButton = {
        Row {
          if (player.isGuest) {
            TextButton(
              onClick = {
                showSignOutConfirm = false
                onSignOut(true)
              },
            ) {
              Text("CLEAR DATA", color = RubyError)
            }
          }
          TextButton(onClick = { showSignOutConfirm = false }) {
            Text("CANCEL", color = SageSecondary)
          }
        }
      },
    )
  }
}

@Composable
private fun EditUsernameDialog(
  currentName: String,
  onDismiss: () -> Unit,
  onSave: (String, (String?) -> Unit) -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepBaize,
    titleContentColor = IvoryText,
    textContentColor = SageSecondary,
    title = { Text("Change Username", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Use 3–18 letters, numbers, or underscores. Duplicate usernames are blocked automatically.")
        PremiumTextField(
          value = name,
          onValueChange = {
            name = it
            error = null
          },
          label = stringResource(R.string.label_username),
          leadingIcon = Icons.Outlined.AlternateEmail,
          errorText = error,
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(name) { err -> error = err } }) {
        Text("SAVE", color = GoldLight, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("CANCEL", color = SageSecondary)
      }
    },
  )
}
