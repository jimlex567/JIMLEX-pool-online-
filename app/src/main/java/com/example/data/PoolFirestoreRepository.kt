package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val username: String = "",
  val avatarId: String = PlayerAvatar.CHAMPION.id,
  val email: String = "",
  val xp: Long = 0L,
  val matchesPlayed: Long = 0L,
  val matchesWon: Long = 0L,
  val matchesLost: Long = 0L,
  val rankLabel: String = RankTier.BRONZE.label,
  val migratedFromGuestId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(isEmailVerified: Boolean): PlayerProfile = PlayerProfile(
    playerId = userId.ifBlank { docId },
    username = username.ifBlank { "PoolPlayer" },
    avatarId = avatarId.ifBlank { PlayerAvatar.CHAMPION.id },
    xp = xp.toInt().coerceAtLeast(0),
    matchesPlayed = matchesPlayed.toInt().coerceAtLeast(0),
    matchesWon = matchesWon.toInt().coerceAtLeast(0),
    matchesLost = matchesLost.toInt().coerceAtLeast(0),
    isGuest = false,
    email = email.takeIf { it.isNotBlank() },
    isEmailVerified = isEmailVerified,
    migratedFromGuestId = migratedFromGuestId.takeIf { it.isNotBlank() },
    createdAtMillis = (createdAt ?: Timestamp.now()).toDate().time,
    lastActiveMillis = (updatedAt ?: createdAt ?: Timestamp.now()).toDate().time,
  )
}

@Keep
@IgnoreExtraProperties
data class FirestoreMatchRecord(
  @DocumentId val id: String = "",
  val modeLabel: String = "",
  val opponentName: String = "",
  val won: Boolean = false,
  val xpEarned: Long = 0L,
  val ballsPotted: Long = 0L,
  @ServerTimestamp val playedAt: Timestamp? = null,
) {
  fun toDomain(): MatchRecord = MatchRecord(
    id = id,
    modeLabel = modeLabel.ifBlank { "8-Ball Practice" },
    opponentName = opponentName.ifBlank { "Solo Table" },
    won = won,
    xpEarned = xpEarned.toInt().coerceAtLeast(0),
    ballsPotted = ballsPotted.toInt().coerceAtLeast(0),
    playedAtMillis = (playedAt ?: Timestamp.now()).toDate().time,
  )
}

@Keep
@IgnoreExtraProperties
data class FirestorePrivateRoom(
  @DocumentId val code: String = "",
  val hostId: String = "",
  val hostName: String = "",
  val modeLabel: String = "",
  val status: String = "WAITING",
  val memberUids: List<String> = emptyList(),
  val guestPlayerId: String = "",
  val guestPlayerName: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(currentUid: String): RoomInvite = RoomInvite(
    code = code,
    hostName = hostName.ifBlank { "Host" },
    modeLabel = modeLabel.ifBlank { "8-Ball Private" },
    isHost = hostId == currentUid,
    createdAtMillis = (createdAt ?: Timestamp.now()).toDate().time,
    status = status.ifBlank { "WAITING" },
    opponentName = guestPlayerName.takeIf { it.isNotBlank() },
  )
}

class PoolFirestoreRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val rng = SecureRandom()

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeUserProfile(userId: String): Flow<PlayerProfile?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snapshot ->
          if (!snapshot.exists()) return@map null
          snapshot.toObject(
            FirestoreUserProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )?.toDomain(isEmailVerified = auth.currentUser?.isEmailVerified == true)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          if (auth.currentUser?.uid == uid) {
            handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid/matches"
    emitAll(
      db.collection("users").document(uid).collection("matches")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestoreMatchRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).map { it.toDomain() }
            .sortedByDescending { it.playedAtMillis }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          if (auth.currentUser?.uid == uid) {
            handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeMemberRooms(userId: String): Flow<List<RoomInvite>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "rooms"
    emitAll(
      db.collection("rooms")
        .whereArrayContains("memberUids", uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            FirestorePrivateRoom::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).map { it.toDomain(uid) }
            .sortedByDescending { it.createdAtMillis }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          if (auth.currentUser?.uid == uid) {
            handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureProfileAndMigrateGuest(
    user: FirebaseUser,
    guestProfile: PlayerProfile?,
    guestMatches: List<MatchRecord>,
  ): Result<PlayerProfile> {
    val uid = user.uid
    val docPath = "users/$uid"
    return try {
      val docRef = db.collection("users").document(uid)
      val existingSnap = docRef.get().await()
      if (existingSnap.exists()) {
        val existing = existingSnap.toObject(
          FirestoreUserProfile::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
        if (existing != null) {
          return Result.success(existing.toDomain(user.isEmailVerified))
        }
      }

      val baseUsername = sanitizeUsername(
        guestProfile?.username
          ?: user.displayName
          ?: user.email?.substringBefore("@")
          ?: "PoolPlayer"
      )
      val chosenUsername = claimAvailableUsername(uid, baseUsername)
      val xp = (guestProfile?.xp ?: 120).coerceAtLeast(0)
      val played = (guestProfile?.matchesPlayed ?: 0).coerceAtLeast(0)
      val won = (guestProfile?.matchesWon ?: 0).coerceAtLeast(0)
      val lost = (played - won).coerceAtLeast(0)
      val normalizedPlayed = won + lost
      val rank = RankTier.fromXp(xp)
      val avatarId = guestProfile?.avatarId ?: PlayerAvatar.CHAMPION.id

      val payload = buildMap<String, Any> {
        put("userId", uid)
        put("username", chosenUsername)
        put("avatarId", avatarId)
        val email = user.email?.trim().orEmpty()
        if (email.isNotEmpty()) put("email", email.take(120))
        put("xp", xp.toLong())
        put("matchesPlayed", normalizedPlayed.toLong())
        put("matchesWon", won.toLong())
        put("matchesLost", lost.toLong())
        put("rankLabel", rank.label)
        if (guestProfile != null && guestProfile.isGuest) {
          put("migratedFromGuestId", guestProfile.playerId.take(32))
        }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }

      docRef.set(payload).await()

      // Migrate up to 10 recent guest match entries to preserve history
      guestMatches.take(10).forEach { match ->
        val matchRef = docRef.collection("matches").document()
        matchRef.set(
          mapOf(
            "modeLabel" to match.modeLabel.take(40),
            "opponentName" to match.opponentName.take(40),
            "won" to match.won,
            "xpEarned" to match.xpEarned.coerceIn(0, 5000).toLong(),
            "ballsPotted" to match.ballsPotted.coerceIn(0, 30).toLong(),
            "playedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      Result.success(
        PlayerProfile(
          playerId = uid,
          username = chosenUsername,
          avatarId = avatarId,
          xp = xp,
          matchesPlayed = normalizedPlayed,
          matchesWon = won,
          matchesLost = lost,
          isGuest = false,
          email = user.email,
          isEmailVerified = user.isEmailVerified,
          migratedFromGuestId = guestProfile?.takeIf { it.isGuest }?.playerId,
          createdAtMillis = System.currentTimeMillis(),
          lastActiveMillis = System.currentTimeMillis(),
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  private suspend fun claimAvailableUsername(uid: String, preferred: String): String {
    val cleanPreferred = sanitizeUsername(preferred)
    val candidates = listOf(
      cleanPreferred,
      "${cleanPreferred.take(14)}${100 + rng.nextInt(900)}",
      "${cleanPreferred.take(13)}${1000 + rng.nextInt(9000)}",
    )
    for (candidate in candidates) {
      val key = candidate.lowercase()
      val claimRef = db.collection("usernames").document(key)
      try {
        val snap = claimRef.get().await()
        if (!snap.exists()) {
          claimRef.set(
            mapOf(
              "userId" to uid,
              "username" to candidate,
              "createdAt" to FieldValue.serverTimestamp(),
            )
          ).await()
          return candidate
        }
        if (snap.getString("userId") == uid) {
          return candidate
        }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        // Try next candidate
      }
    }
    return "Cue${100000 + rng.nextInt(899999)}"
  }

  suspend fun updateUsername(newUsernameRaw: String, oldUsername: String): Result<String> {
    val newUsername = newUsernameRaw.trim()
    val error = AuthValidation.validateUsername(newUsername, currentUsername = oldUsername)
    if (error != null) return Result.failure(IllegalArgumentException(error))

    val uid = try {
      requireUserId()
    } catch (e: Exception) {
      return Result.failure(e)
    }
    val newKey = newUsername.lowercase()
    val oldKey = oldUsername.trim().lowercase()
    val claimRef = db.collection("usernames").document(newKey)
    val userRef = db.collection("users").document(uid)

    return try {
      if (newKey != oldKey) {
        val existingClaim = claimRef.get().await()
        if (existingClaim.exists() && existingClaim.getString("userId") != uid) {
          return Result.failure(IllegalStateException("That username is already taken. Try another unique name."))
        }
        claimRef.set(
          mapOf(
            "userId" to uid,
            "username" to newUsername,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      userRef.update(
        mapOf(
          "username" to newUsername,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      if (newKey != oldKey && oldKey.length >= 3) {
        try {
          val oldRef = db.collection("usernames").document(oldKey)
          val oldSnap = oldRef.get().await()
          if (oldSnap.exists() && oldSnap.getString("userId") == uid) {
            oldRef.delete().await()
          }
        } catch (_: Exception) {
          // Best-effort cleanup of old claim
        }
      }
      Result.success(newUsername)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, userRef.path)
      Result.failure(e)
    }
  }

  suspend fun updateAvatar(avatar: PlayerAvatar): Result<Unit> {
    val uid = try {
      requireUserId()
    } catch (e: Exception) {
      return Result.failure(e)
    }
    val userRef = db.collection("users").document(uid)
    return try {
      userRef.update(
        mapOf(
          "avatarId" to avatar.id,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, userRef.path)
      Result.failure(e)
    }
  }

  suspend fun recordMatchCompleted(
    currentProfile: PlayerProfile,
    modeLabel: String,
    opponentName: String,
    won: Boolean,
    ballsPotted: Int,
    xpEarned: Int,
  ): Result<PlayerProfile> {
    val uid = try {
      requireUserId()
    } catch (e: Exception) {
      return Result.failure(e)
    }
    val userRef = db.collection("users").document(uid)
    val matchRef = userRef.collection("matches").document()

    val newXp = (currentProfile.xp + xpEarned).coerceIn(0, 10_000_000)
    val newWon = currentProfile.matchesWon + if (won) 1 else 0
    val newLost = currentProfile.matchesLost + if (!won) 1 else 0
    val newPlayed = newWon + newLost
    val newRank = RankTier.fromXp(newXp)

    return try {
      val batch = db.batch()
      batch.set(
        matchRef,
        mapOf(
          "modeLabel" to modeLabel.take(40).ifBlank { "8-Ball Practice" },
          "opponentName" to opponentName.take(40).ifBlank { "Solo Table" },
          "won" to won,
          "xpEarned" to xpEarned.coerceIn(0, 5000).toLong(),
          "ballsPotted" to ballsPotted.coerceIn(0, 30).toLong(),
          "playedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.update(
        userRef,
        mapOf(
          "xp" to newXp.toLong(),
          "matchesPlayed" to newPlayed.toLong(),
          "matchesWon" to newWon.toLong(),
          "matchesLost" to newLost.toLong(),
          "rankLabel" to newRank.label,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()

      Result.success(
        currentProfile.copy(
          xp = newXp,
          matchesPlayed = newPlayed,
          matchesWon = newWon,
          matchesLost = newLost,
          lastActiveMillis = System.currentTimeMillis(),
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, userRef.path)
      Result.failure(e)
    }
  }

  suspend fun createPrivateRoom(
    hostName: String,
    modeLabel: String,
    roomCode: String,
  ): Result<RoomInvite> {
    val uid = try {
      requireUserId()
    } catch (e: Exception) {
      return Result.failure(e)
    }
    val cleanCode = roomCode.trim().uppercase()
    val err = AuthValidation.validateRoomCode(cleanCode)
    if (err != null) return Result.failure(IllegalArgumentException(err))

    val roomRef = db.collection("rooms").document(cleanCode)
    return try {
      val safeHost = hostName.trim().take(24).ifBlank { "Host" }
      val safeMode = modeLabel.trim().take(40).ifBlank { "8-Ball Private" }
      roomRef.set(
        mapOf(
          "hostId" to uid,
          "hostName" to safeHost,
          "modeLabel" to safeMode,
          "status" to "WAITING",
          "memberUids" to listOf(uid),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(
        RoomInvite(
          code = cleanCode,
          hostName = safeHost,
          modeLabel = safeMode,
          isHost = true,
          createdAtMillis = System.currentTimeMillis(),
          status = "WAITING",
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, roomRef.path)
      Result.failure(e)
    }
  }

  suspend fun joinPrivateRoomByCode(
    rawCode: String,
    playerName: String,
  ): Result<RoomInvite> {
    val uid = try {
      requireUserId()
    } catch (e: Exception) {
      return Result.failure(e)
    }
    val code = rawCode.trim().uppercase()
    val err = AuthValidation.validateRoomCode(code)
    if (err != null) return Result.failure(IllegalArgumentException(err))

    val roomRef = db.collection("rooms").document(code)
    return try {
      val snap = roomRef.get().await()
      if (!snap.exists()) {
        return Result.failure(IllegalStateException("Room $code was not found. Double-check the invitation code."))
      }
      val room = snap.toObject(
        FirestorePrivateRoom::class.java,
        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
      ) ?: return Result.failure(IllegalStateException("Unable to read room details."))

      if (room.hostId == uid || uid in room.memberUids) {
        return Result.success(room.toDomain(uid))
      }
      if (room.status != "WAITING" || room.memberUids.size >= 2) {
        return Result.failure(IllegalStateException("Room $code is already full or finished."))
      }

      val safeGuestName = playerName.trim().take(24).ifBlank { "Challenger" }
      roomRef.update(
        mapOf(
          "status" to "ACTIVE",
          "memberUids" to listOf(room.hostId, uid),
          "guestPlayerId" to uid,
          "guestPlayerName" to safeGuestName,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()

      Result.success(
        room.copy(
          status = "ACTIVE",
          memberUids = listOf(room.hostId, uid),
          guestPlayerId = uid,
          guestPlayerName = safeGuestName,
        ).toDomain(uid)
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
      Result.failure(e)
    }
  }

  private fun sanitizeUsername(raw: String): String {
    val cleaned = raw.replace(Regex("[^A-Za-z0-9_]"), "").take(18)
    return if (cleaned.length >= 3) cleaned else "Player_${100 + rng.nextInt(900)}"
  }
}
