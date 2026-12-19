package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.AuthValidation
import com.example.data.BannerMessage
import com.example.data.GuestSessionStore
import com.example.data.MatchRecord
import com.example.data.NoticeTone
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.data.PoolFirestoreRepository
import com.example.data.RoomInvite
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PoolAppUiState(
  val currentScreen: AppScreen = AppScreen.WELCOME,
  val activePlayer: PlayerProfile? = null,
  val isAuthLoading: Boolean = false,
  val isRoomLoading: Boolean = false,
  val hasSavedGuestSession: Boolean = false,
  val savedGuestPreviewName: String? = null,
  val rooms: List<RoomInvite> = emptyList(),
  val recentMatches: List<MatchRecord> = emptyList(),
  val activeRoomCode: String? = null,
  val bannerMessage: BannerMessage? = null,
  val isOnline: Boolean = true,
)

class PoolAppViewModel(
  private val sessionStore: GuestSessionStore,
  private val firestoreRepo: PoolFirestoreRepository,
  private val checkNetworkOnline: () -> Boolean,
  private val auth: FirebaseAuth = Firebase.auth,
) : ViewModel() {

  private val _uiState = MutableStateFlow(PoolAppUiState())
  val uiState: StateFlow<PoolAppUiState> = _uiState.asStateFlow()

  private var backStack = mutableListOf<AppScreen>()
  private var listenerJobs = mutableListOf<Job>()
  private var listeningUid: String? = null

  private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
    val user = firebaseAuth.currentUser
    if (user != null) {
      if (listeningUid != user.uid) {
        onFirebaseUserAuthenticated(user)
      }
    } else if (listeningUid != null) {
      stopCloudListeners()
      listeningUid = null
    }
  }

  init {
    auth.addAuthStateListener(authStateListener)
    restoreInitialState()
  }

  private fun restoreInitialState() {
    val online = checkNetworkOnline()
    val currentUser = auth.currentUser
    if (currentUser != null) {
      _uiState.update { it.copy(isOnline = online, isAuthLoading = true) }
      onFirebaseUserAuthenticated(currentUser)
      return
    }

    val savedRooms = sessionStore.loadRooms()
    val savedMatches = sessionStore.loadMatches()
    when (val result = sessionStore.loadGuestSession()) {
      is GuestSessionStore.SessionLoadResult.Active -> {
        _uiState.value = PoolAppUiState(
          currentScreen = AppScreen.LOBBY,
          activePlayer = result.profile,
          hasSavedGuestSession = true,
          savedGuestPreviewName = result.profile.username,
          rooms = savedRooms,
          recentMatches = savedMatches,
          isOnline = online,
        )
      }
      is GuestSessionStore.SessionLoadResult.Expired -> {
        _uiState.value = PoolAppUiState(
          currentScreen = AppScreen.WELCOME,
          bannerMessage = BannerMessage(
            title = "Session Expired",
            body = "Your previous device session expired after inactivity. Continue as a guest or sign in with Google.",
            tone = NoticeTone.WARNING,
          ),
          isOnline = online,
        )
      }
      GuestSessionStore.SessionLoadResult.None -> {
        _uiState.value = PoolAppUiState(
          currentScreen = AppScreen.WELCOME,
          isOnline = online,
        )
      }
    }
  }

  fun onFirebaseUserAuthenticated(user: FirebaseUser) {
    if (listeningUid == user.uid && _uiState.value.activePlayer?.isGuest == false) {
      _uiState.update { it.copy(isAuthLoading = false, currentScreen = AppScreen.LOBBY) }
      return
    }
    listeningUid = user.uid
    stopCloudListeners()

    val guestSnapshot = _uiState.value.activePlayer?.takeIf { it.isGuest }
      ?: when (val loaded = sessionStore.loadGuestSession()) {
        is GuestSessionStore.SessionLoadResult.Active -> loaded.profile
        else -> null
      }
    val guestMatches = if (guestSnapshot != null) sessionStore.loadMatches() else emptyList()

    _uiState.update { it.copy(isAuthLoading = true, bannerMessage = null) }

    viewModelScope.launch {
      val result = firestoreRepo.ensureProfileAndMigrateGuest(
        user = user,
        guestProfile = guestSnapshot,
        guestMatches = guestMatches,
      )
      result.fold(
        onSuccess = { profile ->
          val wasUpgrade = guestSnapshot != null && profile.migratedFromGuestId != null
          if (guestSnapshot != null) {
            sessionStore.clearSession()
          }
          backStack.clear()
          _uiState.update {
            it.copy(
              currentScreen = AppScreen.LOBBY,
              activePlayer = profile,
              isAuthLoading = false,
              hasSavedGuestSession = false,
              savedGuestPreviewName = null,
              bannerMessage = if (wasUpgrade) {
                BannerMessage(
                  title = "Account Upgraded!",
                  body = "Your guest progress (${profile.xp} XP, ${profile.matchesPlayed} matches) is now synced to ${profile.email ?: "your Google account"}.",
                  tone = NoticeTone.SUCCESS,
                )
              } else {
                BannerMessage(
                  title = "Welcome, ${profile.username}",
                  body = "Signed in with Google. Your stats and private rooms sync across devices.",
                  tone = NoticeTone.SUCCESS,
                )
              },
            )
          }
          startCloudListeners(user.uid)
        },
        onFailure = { error ->
          _uiState.update {
            it.copy(
              isAuthLoading = false,
              bannerMessage = BannerMessage(
                title = "Profile Sync Issue",
                body = friendlyFirestoreMessage(error, "Could not load your cloud profile."),
                tone = NoticeTone.ERROR,
              ),
            )
          }
        },
      )
    }
  }

  private fun startCloudListeners(uid: String) {
    stopCloudListeners()
    if (uid.isBlank()) return

    listenerJobs += viewModelScope.launch {
      firestoreRepo.observeUserProfile(uid)
        .catch { error ->
          val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
          if (auth.currentUser?.uid == uid) {
            _uiState.update {
              it.copy(
                bannerMessage = BannerMessage(
                  title = "Profile Sync Error",
                  body = friendlyFirestoreMessage(fsErr ?: error, "Failed to sync profile."),
                  tone = NoticeTone.ERROR,
                )
              )
            }
          }
        }
        .collect { profile ->
          if (profile != null) {
            _uiState.update { it.copy(activePlayer = profile) }
          }
        }
    }

    listenerJobs += viewModelScope.launch {
      firestoreRepo.observeMatchHistory(uid)
        .catch { error ->
          val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
        }
        .collect { matches ->
          _uiState.update { it.copy(recentMatches = matches) }
        }
    }

    listenerJobs += viewModelScope.launch {
      firestoreRepo.observeMemberRooms(uid)
        .catch { error ->
          val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (fsErr == null && error is CancellationException) throw error
        }
        .collect { rooms ->
          _uiState.update { it.copy(rooms = rooms) }
        }
    }
  }

  private fun stopCloudListeners() {
    listenerJobs.forEach { it.cancel() }
    listenerJobs.clear()
  }

  fun refreshNetworkStatus(): Boolean {
    val online = checkNetworkOnline()
    _uiState.update { it.copy(isOnline = online) }
    return online
  }

  fun dismissBanner() {
    _uiState.update { it.copy(bannerMessage = null) }
  }

  fun showErrorBanner(title: String, body: String) {
    _uiState.update {
      it.copy(bannerMessage = BannerMessage(title = title, body = body, tone = NoticeTone.ERROR))
    }
  }

  fun setAuthLoading(loading: Boolean) {
    _uiState.update { it.copy(isAuthLoading = loading) }
  }

  fun navigateTo(screen: AppScreen, pushBackStack: Boolean = true) {
    val current = _uiState.value.currentScreen
    if (current == screen) return
    if (pushBackStack) backStack.add(current)
    _uiState.update { it.copy(currentScreen = screen, bannerMessage = null) }
  }

  fun navigateBack() {
    val target = if (backStack.isNotEmpty()) {
      backStack.removeAt(backStack.lastIndex)
    } else if (_uiState.value.activePlayer != null) {
      AppScreen.LOBBY
    } else {
      AppScreen.WELCOME
    }
    _uiState.update { it.copy(currentScreen = target, bannerMessage = null) }
  }

  fun continueAsGuest() {
    val existing = _uiState.value.activePlayer?.takeIf { it.isGuest }
      ?: when (val loaded = sessionStore.loadGuestSession()) {
        is GuestSessionStore.SessionLoadResult.Active -> loaded.profile
        else -> null
      }
    val profile = existing ?: sessionStore.createAndSaveGuestProfile()
    sessionStore.saveProfile(profile)
    backStack.clear()
    _uiState.update {
      it.copy(
        currentScreen = AppScreen.LOBBY,
        activePlayer = profile,
        hasSavedGuestSession = true,
        savedGuestPreviewName = profile.username,
        rooms = sessionStore.loadRooms(),
        recentMatches = sessionStore.loadMatches(),
        bannerMessage = if (existing == null) {
          BannerMessage(
            title = "Playing as ${profile.username}",
            body = "Guest ID ${profile.playerId} created. Progress is device-specific—upgrade anytime with Google Sign-In.",
            tone = NoticeTone.INFO,
          )
        } else {
          BannerMessage(
            title = "Welcome back, ${profile.username}",
            body = "Device-local guest session restored.",
            tone = NoticeTone.SUCCESS,
          )
        },
        isOnline = checkNetworkOnline(),
      )
    }
  }

  fun updateUsername(rawUsername: String, onComplete: (String?) -> Unit) {
    val current = _uiState.value.activePlayer ?: run {
      onComplete("No active profile found.")
      return
    }
    val error = AuthValidation.validateUsername(rawUsername, currentUsername = current.username)
    if (error != null) {
      onComplete(error)
      return
    }

    val cleanName = rawUsername.trim()
    if (current.isGuest) {
      val updated = current.copy(username = cleanName, lastActiveMillis = System.currentTimeMillis())
      sessionStore.saveProfile(updated)
      _uiState.update {
        it.copy(
          activePlayer = updated,
          savedGuestPreviewName = updated.username,
          bannerMessage = BannerMessage(
            title = "Username Updated",
            body = "You now appear as ${updated.username}.",
            tone = NoticeTone.SUCCESS,
          ),
        )
      }
      onComplete(null)
    } else {
      viewModelScope.launch {
        val result = firestoreRepo.updateUsername(cleanName, current.username)
        result.fold(
          onSuccess = { savedName ->
            _uiState.update {
              it.copy(
                activePlayer = current.copy(username = savedName),
                bannerMessage = BannerMessage(
                  title = "Username Updated",
                  body = "You now appear as $savedName across all tables.",
                  tone = NoticeTone.SUCCESS,
                ),
              )
            }
            onComplete(null)
          },
          onFailure = { e ->
            onComplete(friendlyFirestoreMessage(e, "Failed to update username."))
          },
        )
      }
    }
  }

  fun updateAvatar(avatar: PlayerAvatar) {
    val current = _uiState.value.activePlayer ?: return
    if (current.isGuest) {
      val updated = current.copy(avatarId = avatar.id, lastActiveMillis = System.currentTimeMillis())
      sessionStore.saveProfile(updated)
      _uiState.update { it.copy(activePlayer = updated) }
    } else {
      _uiState.update { it.copy(activePlayer = current.copy(avatarId = avatar.id)) }
      viewModelScope.launch {
        firestoreRepo.updateAvatar(avatar).onFailure { error ->
          _uiState.update {
            it.copy(
              activePlayer = current,
              bannerMessage = BannerMessage(
                title = "Avatar Update Failed",
                body = friendlyFirestoreMessage(error, "Could not save avatar."),
                tone = NoticeTone.ERROR,
              ),
            )
          }
        }
      }
    }
  }

  fun createPrivateRoom(modeLabel: String, onCreated: (RoomInvite?) -> Unit = {}) {
    val player = _uiState.value.activePlayer ?: run {
      onCreated(null)
      return
    }
    val code = sessionStore.generateRoomCode()

    if (player.isGuest) {
      val room = RoomInvite(
        code = code,
        hostName = player.username,
        modeLabel = modeLabel,
        isHost = true,
        createdAtMillis = System.currentTimeMillis(),
        status = "LOCAL_READY",
      )
      val updatedRooms = (listOf(room) + _uiState.value.rooms.filterNot { it.code == code }).take(8)
      sessionStore.saveRooms(updatedRooms)
      _uiState.update {
        it.copy(
          rooms = updatedRooms,
          activeRoomCode = code,
          bannerMessage = BannerMessage(
            title = "Private Code $code Created",
            body = "Saved on this device. Upgrade with Google Sign-In to share live online rooms across devices.",
            tone = NoticeTone.INFO,
          ),
        )
      }
      onCreated(room)
    } else {
      _uiState.update { it.copy(isRoomLoading = true) }
      viewModelScope.launch {
        val result = firestoreRepo.createPrivateRoom(player.username, modeLabel, code)
        result.fold(
          onSuccess = { room ->
            _uiState.update {
              it.copy(
                isRoomLoading = false,
                activeRoomCode = room.code,
                bannerMessage = BannerMessage(
                  title = "Room ${room.code} Created",
                  body = "Share code ${room.code} with a friend so they can join your private table.",
                  tone = NoticeTone.SUCCESS,
                ),
              )
            }
            onCreated(room)
          },
          onFailure = { e ->
            _uiState.update {
              it.copy(
                isRoomLoading = false,
                bannerMessage = BannerMessage(
                  title = "Could Not Create Room",
                  body = friendlyFirestoreMessage(e, "Failed to create private room."),
                  tone = NoticeTone.ERROR,
                ),
              )
            }
            onCreated(null)
          },
        )
      }
    }
  }

  fun joinPrivateRoom(rawCode: String, onComplete: (String?) -> Unit) {
    val player = _uiState.value.activePlayer ?: run {
      onComplete("No active player session.")
      return
    }
    val code = rawCode.trim().uppercase()
    val err = AuthValidation.validateRoomCode(code)
    if (err != null) {
      onComplete(err)
      return
    }

    if (player.isGuest) {
      val existing = _uiState.value.rooms.firstOrNull { it.code == code }
      val room = existing ?: RoomInvite(
        code = code,
        hostName = "Invited Host",
        modeLabel = "8-Ball Private Room",
        isHost = false,
        createdAtMillis = System.currentTimeMillis(),
        status = "LOCAL_READY",
      )
      val updatedRooms = (listOf(room) + _uiState.value.rooms.filterNot { it.code == code }).take(8)
      sessionStore.saveRooms(updatedRooms)
      _uiState.update {
        it.copy(
          rooms = updatedRooms,
          activeRoomCode = code,
          bannerMessage = BannerMessage(
            title = "Joined Code $code",
            body = "Code saved locally for guest play. Sign in with Google to join live remote hosts.",
            tone = NoticeTone.INFO,
          ),
        )
      }
      onComplete(null)
    } else {
      if (!refreshNetworkStatus()) {
        onComplete("No internet connection detected. Check your network and try again.")
        return
      }
      _uiState.update { it.copy(isRoomLoading = true) }
      viewModelScope.launch {
        val result = firestoreRepo.joinPrivateRoomByCode(code, player.username)
        result.fold(
          onSuccess = { room ->
            _uiState.update {
              it.copy(
                isRoomLoading = false,
                activeRoomCode = room.code,
                bannerMessage = BannerMessage(
                  title = "Joined Table ${room.code}",
                  body = "Connected to ${room.hostName}'s ${room.modeLabel}.",
                  tone = NoticeTone.SUCCESS,
                ),
              )
            }
            onComplete(null)
          },
          onFailure = { e ->
            _uiState.update { it.copy(isRoomLoading = false) }
            onComplete(friendlyFirestoreMessage(e, "Could not join room $code."))
          },
        )
      }
    }
  }

  fun recordMatchCompleted(
    modeLabel: String,
    opponentName: String,
    won: Boolean,
    ballsPotted: Int,
    xpEarned: Int,
  ) {
    val current = _uiState.value.activePlayer ?: return
    if (current.isGuest) {
      val updatedProfile = current.copy(
        xp = (current.xp + xpEarned).coerceAtLeast(0),
        matchesPlayed = current.matchesPlayed + 1,
        matchesWon = current.matchesWon + if (won) 1 else 0,
        matchesLost = current.matchesLost + if (!won) 1 else 0,
        lastActiveMillis = System.currentTimeMillis(),
      )
      val record = MatchRecord(
        id = UUID.randomUUID().toString().take(8),
        modeLabel = modeLabel,
        opponentName = opponentName,
        won = won,
        xpEarned = xpEarned,
        ballsPotted = ballsPotted,
        playedAtMillis = System.currentTimeMillis(),
      )
      val updatedMatches = (listOf(record) + _uiState.value.recentMatches).take(15)
      sessionStore.saveProfile(updatedProfile)
      sessionStore.saveMatches(updatedMatches)
      _uiState.update {
        it.copy(activePlayer = updatedProfile, recentMatches = updatedMatches)
      }
    } else {
      viewModelScope.launch {
        firestoreRepo.recordMatchCompleted(
          currentProfile = current,
          modeLabel = modeLabel,
          opponentName = opponentName,
          won = won,
          ballsPotted = ballsPotted,
          xpEarned = xpEarned,
        ).onSuccess { updated ->
          _uiState.update { it.copy(activePlayer = updated) }
        }
      }
    }
  }

  fun prepareBeforeSignOut() {
    stopCloudListeners()
    listeningUid = null
  }

  fun onSignedOutComplete(clearGuestData: Boolean) {
    stopCloudListeners()
    listeningUid = null
    if (clearGuestData) {
      sessionStore.clearSession()
    }
    backStack.clear()
    val guestResumed = if (!clearGuestData) {
      (sessionStore.loadGuestSession() as? GuestSessionStore.SessionLoadResult.Active)?.profile
    } else null

    _uiState.value = PoolAppUiState(
      currentScreen = AppScreen.WELCOME,
      activePlayer = null,
      hasSavedGuestSession = guestResumed != null,
      savedGuestPreviewName = guestResumed?.username,
      rooms = if (clearGuestData) emptyList() else sessionStore.loadRooms(),
      recentMatches = if (clearGuestData) emptyList() else sessionStore.loadMatches(),
      bannerMessage = BannerMessage(
        title = "Signed Out",
        body = if (clearGuestData) {
          "Your active session and local guest data were cleared."
        } else {
          "You have been signed out safely."
        },
        tone = NoticeTone.INFO,
      ),
      isOnline = checkNetworkOnline(),
    )
  }

  override fun onCleared() {
    super.onCleared()
    auth.removeAuthStateListener(authStateListener)
    stopCloudListeners()
  }
}
