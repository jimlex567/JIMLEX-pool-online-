package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Upgrade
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerMessage
import com.example.data.MatchRecord
import com.example.data.PlayerProfile
import com.example.data.RoomInvite
import com.example.ui.components.BannerNotice
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JimlexBrandLogo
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
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.RubyError
import com.example.ui.theme.SageSecondary

@Composable
fun LobbyScreen(
  player: PlayerProfile,
  rooms: List<RoomInvite>,
  recentMatches: List<MatchRecord>,
  isRoomLoading: Boolean,
  bannerMessage: BannerMessage?,
  onDismissBanner: () -> Unit,
  onOpenProfile: () -> Unit,
  onUpgradeAccount: () -> Unit,
  onPlayPractice: () -> Unit,
  onPlayMatchmaking: () -> Unit,
  onCreateRoom: (String) -> Unit,
  onJoinRoom: (String, (String?) -> Unit) -> Unit,
) {
  val clipboard = LocalClipboardManager.current
  var showJoinDialog by remember { mutableStateOf(false) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var copiedCode by remember { mutableStateOf<String?>(null) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(DeepBaize, ObsidianFelt, ObsidianFelt))),
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Header Bar
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            JimlexBrandLogo(compact = true)
            Column {
              Text(
                text = "JIMLEX POOL",
                style = MaterialTheme.typography.titleLarge.copy(
                  letterSpacing = 1.6.sp,
                  fontSize = 16.sp,
                ),
                color = IvoryText,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = if (player.isGuest) Icons.Outlined.WarningAmber else Icons.Filled.CloudDone,
                  contentDescription = null,
                  tint = if (player.isGuest) AmberWarning else EmeraldBright,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = if (player.isGuest) "GUEST • LOCAL ONLY" else "CLOUD SYNCED",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (player.isGuest) AmberWarning else EmeraldBright,
                )
              }
            }
          }

          // Profile Chip
          Surface(
            shape = RoundedCornerShape(50),
            color = ElevatedBaize,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
            modifier = Modifier
              .clickable(onClick = onOpenProfile)
              .testTag("lobby_profile_button"),
          ) {
            Row(
              modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PoolBallAvatar(avatar = player.avatar, size = 38.dp, selected = true)
              Column {
                Text(
                  text = player.username,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                  color = IvoryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${player.xp} XP",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldLight,
                )
              }
            }
          }
        }
      }

      if (bannerMessage != null) {
        item {
          BannerNotice(
            message = bannerMessage,
            onDismiss = onDismissBanner,
            modifier = Modifier.widthIn(max = 600.dp),
          )
        }
      }

      // Guest device-specific reminder with Upgrade CTA
      if (player.isGuest) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = AmberContainer.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 600.dp),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = AmberWarning,
                modifier = Modifier.size(22.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Guest progress is device-specific",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                  color = AmberWarning,
                )
                Text(
                  text = "Upgrade to keep your XP, rank, and matches across devices.",
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                  color = IvoryText.copy(alpha = 0.88f),
                )
              }
              TextButton(
                onClick = onUpgradeAccount,
                modifier = Modifier.testTag("lobby_upgrade_button"),
              ) {
                Text(
                  text = "UPGRADE",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                  color = GoldLight,
                )
              }
            }
          }
        }
      }

      // Hero Billiards Banner Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.45f)),
          color = DeepBaize,
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .height(176.dp),
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            Image(
              painter = painterResource(id = R.drawable.img_lobby_banner_1797648252288),
              contentDescription = stringResource(R.string.cd_lobby_banner),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      ObsidianFelt.copy(alpha = 0.94f),
                      ObsidianFelt.copy(alpha = 0.72f),
                      Color.Transparent,
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldDeep.copy(alpha = 0.85f),
              ) {
                Text(
                  text = player.rank.label.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                  color = GoldLight,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Main Championship Lobby",
                  style = MaterialTheme.typography.headlineLarge.copy(fontSize = 21.sp),
                  color = IvoryText,
                )
                Text(
                  text = "Player ID: ${player.playerId.take(14)}${if (player.playerId.length > 14) "…" else ""}",
                  style = MaterialTheme.typography.labelSmall,
                  color = SageSecondary,
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                  progress = { player.rankProgress },
                  modifier = Modifier
                    .fillMaxWidth(0.58f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                  color = GoldLight,
                  trackColor = ObsidianFelt.copy(alpha = 0.7f),
                )
              }
            }
          }
        }
      }

      // Quick Player Stats Row
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatTile("PLAYED", player.matchesPlayed.toString(), Modifier.weight(1f))
          StatTile("WON", player.matchesWon.toString(), Modifier.weight(1f), EmeraldBright)
          StatTile("LOST", player.matchesLost.toString(), Modifier.weight(1f), SageSecondary)
          StatTile("WIN %", "${player.winRatePercent}%", Modifier.weight(1f), GoldLight)
        }
      }

      // Primary Game Mode Cards
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "SELECT TABLE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = GoldLight,
            modifier = Modifier.padding(start = 2.dp, top = 4.dp),
          )

          GameModeCard(
            title = "Practice Table",
            subtitle = "Interactive 8-ball felt • Aim, pull back, pot balls & earn XP",
            badge = "INSTANT",
            accent = EmeraldBright,
            icon = Icons.Filled.SportsEsports,
            onClick = onPlayPractice,
            modifier = Modifier.testTag("mode_practice_card"),
          )

          GameModeCard(
            title = "8-Ball Matchmaking",
            subtitle = if (player.isGuest) {
              "Head-to-head table vs Cue AI challenger (counts toward stats)"
            } else {
              "Ranked 8-ball table vs Cue AI challenger (synced to cloud)"
            },
            badge = "PLAY NOW",
            accent = GoldLight,
            icon = Icons.Filled.EmojiEvents,
            onClick = onPlayMatchmaking,
            modifier = Modifier.testTag("mode_matchmaking_card"),
          )
        }
      }

      // Private Rooms Section
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = DeepBaize,
          border = BorderStroke(1.dp, EmeraldBorder),
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(EmeraldDeep.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Groups,
                  contentDescription = null,
                  tint = GoldLight,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column {
                Text(
                  text = "Private Tables",
                  style = MaterialTheme.typography.titleMedium,
                  color = IvoryText,
                )
                Text(
                  text = "Create or join using a 6-character invitation code",
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                  color = SageSecondary,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              EmeraldActionButton(
                text = "CREATE",
                leadingIcon = Icons.Filled.Add,
                enabled = !isRoomLoading,
                onClick = { showCreateDialog = true },
                modifier = Modifier
                  .weight(1f)
                  .testTag("create_room_button"),
              )
              LuxuryOutlineButton(
                text = "JOIN CODE",
                leadingIcon = Icons.Filled.Key,
                accentColor = GoldPrimary,
                onClick = { showJoinDialog = true },
                modifier = Modifier
                  .weight(1f)
                  .testTag("join_room_button"),
              )
            }

            if (rooms.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "ACTIVE INVITE CODES",
                  style = MaterialTheme.typography.labelSmall,
                  color = SageSecondary,
                )
                rooms.take(4).forEach { room ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedBaize.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, EmeraldBorder),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = room.code,
                          style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            letterSpacing = 2.sp,
                          ),
                          color = GoldLight,
                        )
                        Text(
                          text = "${room.modeLabel} • ${room.status.replace("_", " ")}",
                          style = MaterialTheme.typography.labelSmall,
                          color = SageSecondary,
                        )
                      }
                      TextButton(
                        onClick = {
                          clipboard.setText(AnnotatedString(room.code))
                          copiedCode = room.code
                        },
                      ) {
                        Text(
                          text = if (copiedCode == room.code) "COPIED" else "COPY",
                          style = MaterialTheme.typography.labelSmall,
                          color = if (copiedCode == room.code) EmeraldBright else GoldLight,
                        )
                      }
                      IconButton(
                        onClick = {
                          clipboard.setText(AnnotatedString(room.code))
                          copiedCode = room.code
                        },
                      ) {
                        Icon(
                          imageVector = Icons.Filled.ContentCopy,
                          contentDescription = stringResource(R.string.cd_copy_code),
                          tint = SageSecondary,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Recent Matches
      if (recentMatches.isNotEmpty()) {
        item {
          Text(
            text = "RECENT MATCHES",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = GoldLight,
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 600.dp)
              .padding(start = 2.dp, top = 4.dp),
          )
        }
        items(recentMatches.take(5), key = { it.id }) { match ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = DeepBaize,
            border = BorderStroke(1.dp, EmeraldBorder),
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 600.dp),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${match.modeLabel} vs ${match.opponentName}",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                  color = IvoryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${match.ballsPotted} balls potted",
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                  color = SageSecondary,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = if (match.won) "WIN" else "LOSS",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (match.won) EmeraldBright else RubyError,
                )
                Text(
                  text = "+${match.xpEarned} XP",
                  style = MaterialTheme.typography.labelSmall,
                  color = GoldLight,
                )
              }
            }
          }
        }
      }

      if (player.isGuest) {
        item {
          Spacer(Modifier.height(4.dp))
          GoldPrimaryButton(
            text = "UPGRADE TO CLOUD ACCOUNT",
            leadingIcon = Icons.Filled.Upgrade,
            onClick = onUpgradeAccount,
            modifier = Modifier
              .widthIn(max = 600.dp)
              .testTag("bottom_upgrade_button"),
          )
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  if (showCreateDialog) {
    CreateRoomDialog(
      onDismiss = { showCreateDialog = false },
      onCreate = { modeLabel ->
        showCreateDialog = false
        onCreateRoom(modeLabel)
      },
    )
  }

  if (showJoinDialog) {
    JoinRoomDialog(
      onDismiss = { showJoinDialog = false },
      onJoin = { code, cb ->
        onJoinRoom(code) { err ->
          if (err == null) showJoinDialog = false
          cb(err)
        }
      },
    )
  }
}

@Composable
private fun GameModeCard(
  title: String,
  subtitle: String,
  badge: String,
  accent: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = DeepBaize,
    border = BorderStroke(1.1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.linearGradient(
              listOf(accent.copy(alpha = 0.28f), EmeraldDeep.copy(alpha = 0.35f))
            )
          ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(26.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
          )
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = accent.copy(alpha = 0.16f),
          ) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
              color = accent,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = SageSecondary,
        )
      }
      Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(26.dp),
      )
    }
  }
}

@Composable
private fun CreateRoomDialog(
  onDismiss: () -> Unit,
  onCreate: (String) -> Unit,
) {
  val modes = listOf("8-Ball Private", "9-Ball Express", "Friendly Rematch")
  var selected by remember { mutableStateOf(modes.first()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepBaize,
    titleContentColor = IvoryText,
    textContentColor = SageSecondary,
    title = { Text("Create Private Table", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Choose your table format. A unique 6-character invitation code will be generated.")
        Spacer(Modifier.height(4.dp))
        modes.forEach { mode ->
          val active = selected == mode
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (active) EmeraldDeep.copy(alpha = 0.6f) else ElevatedBaize,
            border = BorderStroke(1.dp, if (active) GoldLight else EmeraldBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selected = mode },
          ) {
            Text(
              text = mode,
              style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
              ),
              color = if (active) GoldLight else IvoryText,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onCreate(selected) }) {
        Text("GENERATE CODE", color = GoldLight, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("CANCEL", color = SageSecondary)
      }
    },
  )
}

@Composable
private fun JoinRoomDialog(
  onDismiss: () -> Unit,
  onJoin: (String, (String?) -> Unit) -> Unit,
) {
  var code by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepBaize,
    titleContentColor = IvoryText,
    textContentColor = SageSecondary,
    title = { Text("Join Private Table", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Enter the 6-character invitation code shared by your host.")
        PremiumTextField(
          value = code,
          onValueChange = {
            if (it.length <= 6) {
              code = it.uppercase()
              error = null
            }
          },
          label = stringResource(R.string.label_room_code),
          placeholder = "e.g., K7M9P2",
          leadingIcon = Icons.Filled.Key,
          errorText = error,
          modifier = Modifier.testTag("room_code_input"),
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          onJoin(code) { err -> error = err }
        },
        modifier = Modifier.testTag("confirm_join_room_button"),
      ) {
        Text("JOIN TABLE", color = GoldLight, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("CANCEL", color = SageSecondary)
      }
    },
  )
}
