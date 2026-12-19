package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom

/**
 * Device-local persistence for guest profiles, private room invites, and recent matches.
 * Security boundary: never stores plain-text passwords, password hashes, or secret tokens.
 */
class GuestSessionStore(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val rng = SecureRandom()

  fun loadGuestSession(): SessionLoadResult {
    val playerId = prefs.getString(KEY_PLAYER_ID, null) ?: return SessionLoadResult.None
    val now = System.currentTimeMillis()
    val lastActive = prefs.getLong(KEY_LAST_ACTIVE, now)
    if (now - lastActive > SESSION_EXPIRY_MILLIS) {
      clearSession()
      return SessionLoadResult.Expired
    }

    val profile = PlayerProfile(
      playerId = playerId,
      username = prefs.getString(KEY_USERNAME, null) ?: generateGuestUsername(),
      avatarId = prefs.getString(KEY_AVATAR_ID, PlayerAvatar.CHAMPION.id) ?: PlayerAvatar.CHAMPION.id,
      xp = prefs.getInt(KEY_XP, 0).coerceAtLeast(0),
      matchesPlayed = prefs.getInt(KEY_MATCHES_PLAYED, 0).coerceAtLeast(0),
      matchesWon = prefs.getInt(KEY_MATCHES_WON, 0).coerceAtLeast(0),
      matchesLost = prefs.getInt(KEY_MATCHES_LOST, 0).coerceAtLeast(0),
      isGuest = true,
      createdAtMillis = prefs.getLong(KEY_CREATED_AT, now),
      lastActiveMillis = now,
      upgradeIntentEmail = prefs.getString(KEY_UPGRADE_EMAIL, null),
    )
    // Refresh lastActive timestamp on session resume.
    prefs.edit().putLong(KEY_LAST_ACTIVE, now).apply()
    return SessionLoadResult.Active(profile)
  }

  fun createAndSaveGuestProfile(): PlayerProfile {
    val now = System.currentTimeMillis()
    val profile = PlayerProfile(
      playerId = generateGuestPlayerId(),
      username = generateGuestUsername(),
      avatarId = PlayerAvatar.CHAMPION.id,
      xp = 120,
      matchesPlayed = 0,
      matchesWon = 0,
      matchesLost = 0,
      isGuest = true,
      createdAtMillis = now,
      lastActiveMillis = now,
      upgradeIntentEmail = null,
    )
    saveProfile(profile)
    return profile
  }

  fun saveProfile(profile: PlayerProfile) {
    prefs.edit()
      .putString(KEY_PLAYER_ID, profile.playerId)
      .putString(KEY_USERNAME, profile.username)
      .putString(KEY_AVATAR_ID, profile.avatarId)
      .putInt(KEY_XP, profile.xp.coerceAtLeast(0))
      .putInt(KEY_MATCHES_PLAYED, profile.matchesPlayed.coerceAtLeast(0))
      .putInt(KEY_MATCHES_WON, profile.matchesWon.coerceAtLeast(0))
      .putInt(KEY_MATCHES_LOST, profile.matchesLost.coerceAtLeast(0))
      .putLong(KEY_CREATED_AT, profile.createdAtMillis)
      .putLong(KEY_LAST_ACTIVE, System.currentTimeMillis())
      .apply {
        if (profile.upgradeIntentEmail.isNullOrBlank()) {
          remove(KEY_UPGRADE_EMAIL)
        } else {
          putString(KEY_UPGRADE_EMAIL, profile.upgradeIntentEmail.trim())
        }
      }
      .apply()
  }

  fun saveRooms(rooms: List<RoomInvite>) {
    val arr = JSONArray()
    rooms.take(MAX_STORED_ROOMS).forEach { room ->
      arr.put(
        JSONObject().apply {
          put("code", room.code)
          put("hostName", room.hostName)
          put("modeLabel", room.modeLabel)
          put("isHost", room.isHost)
          put("createdAtMillis", room.createdAtMillis)
        }
      )
    }
    prefs.edit().putString(KEY_ROOMS_JSON, arr.toString()).apply()
  }

  fun loadRooms(): List<RoomInvite> {
    val raw = prefs.getString(KEY_ROOMS_JSON, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val code = obj.optString("code")
          if (code.length != 6) continue
          add(
            RoomInvite(
              code = code,
              hostName = obj.optString("hostName", "Guest"),
              modeLabel = obj.optString("modeLabel", "8-Ball Private"),
              isHost = obj.optBoolean("isHost", true),
              createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveMatches(matches: List<MatchRecord>) {
    val arr = JSONArray()
    matches.take(MAX_STORED_MATCHES).forEach { match ->
      arr.put(
        JSONObject().apply {
          put("id", match.id)
          put("modeLabel", match.modeLabel)
          put("opponentName", match.opponentName)
          put("won", match.won)
          put("xpEarned", match.xpEarned)
          put("ballsPotted", match.ballsPotted)
          put("playedAtMillis", match.playedAtMillis)
        }
      )
    }
    prefs.edit().putString(KEY_MATCHES_JSON, arr.toString()).apply()
  }

  fun loadMatches(): List<MatchRecord> {
    val raw = prefs.getString(KEY_MATCHES_JSON, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          add(
            MatchRecord(
              id = obj.optString("id", "M-${i}"),
              modeLabel = obj.optString("modeLabel", "Practice"),
              opponentName = obj.optString("opponentName", "Solo Table"),
              won = obj.optBoolean("won", true),
              xpEarned = obj.optInt("xpEarned", 0),
              ballsPotted = obj.optInt("ballsPotted", 0),
              playedAtMillis = obj.optLong("playedAtMillis", System.currentTimeMillis()),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun clearSession() {
    prefs.edit().clear().apply()
  }

  fun generateGuestPlayerId(): String {
    val part1 = randomAlphaNumeric(4)
    val part2 = randomAlphaNumeric(4)
    return "GST-$part1-$part2"
  }

  fun generateGuestUsername(): String {
    val prefix = GUEST_PREFIXES[rng.nextInt(GUEST_PREFIXES.size)]
    val suffix = GUEST_SUFFIXES[rng.nextInt(GUEST_SUFFIXES.size)]
    val digits = 100 + rng.nextInt(900)
    return "$prefix$suffix$digits"
  }

  fun generateRoomCode(): String = randomAlphaNumeric(6)

  private fun randomAlphaNumeric(length: Int): String =
    buildString(length) {
      repeat(length) {
        append(CODE_ALPHABET[rng.nextInt(CODE_ALPHABET.length)])
      }
    }

  sealed interface SessionLoadResult {
    data object None : SessionLoadResult
    data object Expired : SessionLoadResult
    data class Active(val profile: PlayerProfile) : SessionLoadResult
  }

  companion object {
    private const val PREFS_NAME = "jimlex_guest_session"
    private const val KEY_PLAYER_ID = "guest_player_id"
    private const val KEY_USERNAME = "guest_username"
    private const val KEY_AVATAR_ID = "guest_avatar_id"
    private const val KEY_XP = "guest_xp"
    private const val KEY_MATCHES_PLAYED = "guest_matches_played"
    private const val KEY_MATCHES_WON = "guest_matches_won"
    private const val KEY_MATCHES_LOST = "guest_matches_lost"
    private const val KEY_CREATED_AT = "guest_created_at"
    private const val KEY_LAST_ACTIVE = "guest_last_active"
    private const val KEY_UPGRADE_EMAIL = "guest_upgrade_email"
    private const val KEY_ROOMS_JSON = "guest_rooms_json"
    private const val KEY_MATCHES_JSON = "guest_matches_json"
    private const val MAX_STORED_ROOMS = 8
    private const val MAX_STORED_MATCHES = 15
    private const val SESSION_EXPIRY_MILLIS = 90L * 24L * 60L * 60L * 1000L
    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private val GUEST_PREFIXES = listOf(
      "Emerald", "Velvet", "Golden", "Rack", "Cue", "Bank", "Apex", "Pocket", "Diamond", "Shadow"
    )
    private val GUEST_SUFFIXES = listOf(
      "Break", "Shot", "Shark", "Pro", "Ace", "Master", "Spin", "Strike", "King", "Table"
    )
  }
}
