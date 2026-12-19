package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
enum class PlayerAvatar(
  val id: String,
  val displayName: String,
  val ballNumber: String,
  val primaryColor: Color,
  val isImage: Boolean = false,
) {
  CHAMPION("champion", "Champion", "8", Color(0xFF10B981), isImage = true),
  OBSIDIAN_EIGHT("eight", "Classic 8", "8", Color(0xFF1A1E1D)),
  GOLD_NINE("nine", "Gold 9", "9", Color(0xFFD4AF37)),
  EMERALD_SIX("six", "Emerald 6", "6", Color(0xFF0E8F63)),
  RUBY_SEVEN("seven", "Ruby 7", "7", Color(0xFF9E2A2B)),
  SAPPHIRE_TWO("two", "Sapphire 2", "2", Color(0xFF1D4ED8));

  companion object {
    fun fromId(id: String?): PlayerAvatar = entries.firstOrNull { it.id == id } ?: CHAMPION
  }
}

@Immutable
enum class RankTier(
  val label: String,
  val minXp: Int,
  val nextXp: Int,
  val badgeColor: Color,
) {
  BRONZE("Bronze Cue", 0, 250, Color(0xFFB87333)),
  SILVER("Silver Felt", 250, 750, Color(0xFFC0C9C4)),
  EMERALD("Emerald Pro", 750, 1500, Color(0xFF10B981)),
  GOLD("Gold Shark", 1500, 3000, Color(0xFFD4AF37)),
  DIAMOND("Diamond Master", 3000, 6000, Color(0xFF38BDF8)),
  GRANDMASTER("Grandmaster", 6000, 10000, Color(0xFFF3D37A));

  companion object {
    fun fromXp(xp: Int): RankTier =
      entries.lastOrNull { xp >= it.minXp } ?: BRONZE
  }
}

@Immutable
data class PlayerProfile(
  val playerId: String,
  val username: String,
  val avatarId: String,
  val xp: Int,
  val matchesPlayed: Int,
  val matchesWon: Int,
  val matchesLost: Int,
  val isGuest: Boolean,
  val createdAtMillis: Long,
  val lastActiveMillis: Long,
  val email: String? = null,
  val isEmailVerified: Boolean = false,
  val migratedFromGuestId: String? = null,
  val upgradeIntentEmail: String? = null,
) {
  val avatar: PlayerAvatar get() = PlayerAvatar.fromId(avatarId)
  val rank: RankTier get() = RankTier.fromXp(xp)
  val winRatePercent: Int
    get() = if (matchesPlayed == 0) 0 else ((matchesWon * 100f) / matchesPlayed).toInt()
  val rankProgress: Float
    get() {
      val current = rank
      if (current == RankTier.GRANDMASTER) return 1f
      val span = (current.nextXp - current.minXp).coerceAtLeast(1)
      return ((xp - current.minXp).toFloat() / span).coerceIn(0f, 1f)
    }
}

@Immutable
data class RoomInvite(
  val code: String,
  val hostName: String,
  val modeLabel: String,
  val isHost: Boolean,
  val createdAtMillis: Long,
  val status: String = "LOCAL_READY",
  val opponentName: String? = null,
)

@Immutable
data class MatchRecord(
  val id: String,
  val modeLabel: String,
  val opponentName: String,
  val won: Boolean,
  val xpEarned: Int,
  val ballsPotted: Int,
  val playedAtMillis: Long,
)

enum class AppScreen {
  WELCOME,
  CREATE_ACCOUNT,
  SIGN_IN,
  LOBBY,
  PROFILE,
  UPGRADE_ACCOUNT,
  PRACTICE_TABLE,
  AI_MATCH_TABLE,
}

enum class NoticeTone {
  INFO,
  WARNING,
  ERROR,
  SUCCESS,
}

@Immutable
data class BannerMessage(
  val title: String,
  val body: String,
  val tone: NoticeTone,
)

@Immutable
data class PasswordStrength(
  val score: Int,
  val label: String,
  val hasLength: Boolean,
  val hasUppercase: Boolean,
  val hasLowercase: Boolean,
  val hasDigit: Boolean,
  val hasSymbol: Boolean,
)
