package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppScreen
import com.example.data.AuthValidation
import com.example.data.GoogleAuthHelper
import com.example.data.GuestSessionStore
import com.example.data.PoolFirestoreRepository
import com.example.ui.screens.AuthFlowScreen
import com.example.ui.screens.AuthScreenMode
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.PracticePoolScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.JimlexPoolTheme
import com.example.viewmodel.PoolAppViewModel
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
      navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
    )
    setContent {
      JimlexPoolTheme {
        JimlexPoolApp()
      }
    }
  }
}

@Composable
private fun JimlexPoolApp() {
  val vm: PoolAppViewModel = viewModel(
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        PoolAppViewModel(
          sessionStore = GuestSessionStore(app),
          firestoreRepo = PoolFirestoreRepository(firestore),
          checkNetworkOnline = { AuthValidation.isNetworkAvailable(app) },
        )
      }
    }
  )

  val state by vm.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  // Silent startup Google auto sign-in when no active guest or cloud session is loaded
  LaunchedEffect(Unit) {
    if (state.activePlayer == null) {
      GoogleAuthHelper.attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        scope = scope,
        onAuthSuccess = { user -> vm.onFirebaseUserAuthenticated(user) },
        onUnauthenticated = { },
      )
    }
  }

  AnimatedContent(
    targetState = state.currentScreen,
    transitionSpec = {
      fadeIn(tween(220)) togetherWith fadeOut(tween(180))
    },
    label = "screen_transition",
  ) { screen ->
    when (screen) {
      AppScreen.WELCOME -> {
        WelcomeScreen(
          hasSavedGuest = state.hasSavedGuestSession,
          savedGuestName = state.savedGuestPreviewName,
          bannerMessage = state.bannerMessage,
          onDismissBanner = vm::dismissBanner,
          onContinueAsGuest = vm::continueAsGuest,
          onCreateAccount = { vm.navigateTo(AppScreen.CREATE_ACCOUNT) },
          onSignIn = { vm.navigateTo(AppScreen.SIGN_IN) },
        )
      }

      AppScreen.CREATE_ACCOUNT -> {
        AuthFlowScreen(
          mode = AuthScreenMode.CREATE_ACCOUNT,
          guestProfile = state.activePlayer?.takeIf { it.isGuest },
          isLoading = state.isAuthLoading,
          bannerMessage = state.bannerMessage,
          onDismissBanner = vm::dismissBanner,
          onSetLoading = vm::setAuthLoading,
          onGoogleSignedIn = vm::onFirebaseUserAuthenticated,
          onAuthError = vm::showErrorBanner,
          onContinueAsGuest = vm::continueAsGuest,
          onSwitchMode = { target ->
            vm.navigateTo(
              if (target == AuthScreenMode.SIGN_IN) AppScreen.SIGN_IN else AppScreen.CREATE_ACCOUNT,
              pushBackStack = false,
            )
          },
          onBack = vm::navigateBack,
        )
      }

      AppScreen.SIGN_IN -> {
        AuthFlowScreen(
          mode = AuthScreenMode.SIGN_IN,
          guestProfile = state.activePlayer?.takeIf { it.isGuest },
          isLoading = state.isAuthLoading,
          bannerMessage = state.bannerMessage,
          onDismissBanner = vm::dismissBanner,
          onSetLoading = vm::setAuthLoading,
          onGoogleSignedIn = vm::onFirebaseUserAuthenticated,
          onAuthError = vm::showErrorBanner,
          onContinueAsGuest = vm::continueAsGuest,
          onSwitchMode = { target ->
            vm.navigateTo(
              if (target == AuthScreenMode.CREATE_ACCOUNT) AppScreen.CREATE_ACCOUNT else AppScreen.SIGN_IN,
              pushBackStack = false,
            )
          },
          onBack = vm::navigateBack,
        )
      }

      AppScreen.UPGRADE_ACCOUNT -> {
        AuthFlowScreen(
          mode = AuthScreenMode.UPGRADE_GUEST,
          guestProfile = state.activePlayer?.takeIf { it.isGuest },
          isLoading = state.isAuthLoading,
          bannerMessage = state.bannerMessage,
          onDismissBanner = vm::dismissBanner,
          onSetLoading = vm::setAuthLoading,
          onGoogleSignedIn = vm::onFirebaseUserAuthenticated,
          onAuthError = vm::showErrorBanner,
          onContinueAsGuest = vm::navigateBack,
          onSwitchMode = { },
          onBack = vm::navigateBack,
        )
      }

      AppScreen.LOBBY -> {
        val player = state.activePlayer
        if (player == null) {
          WelcomeScreen(
            hasSavedGuest = state.hasSavedGuestSession,
            savedGuestName = state.savedGuestPreviewName,
            bannerMessage = state.bannerMessage,
            onDismissBanner = vm::dismissBanner,
            onContinueAsGuest = vm::continueAsGuest,
            onCreateAccount = { vm.navigateTo(AppScreen.CREATE_ACCOUNT) },
            onSignIn = { vm.navigateTo(AppScreen.SIGN_IN) },
          )
        } else {
          key(player.playerId) {
            LobbyScreen(
              player = player,
              rooms = state.rooms,
              recentMatches = state.recentMatches,
              isRoomLoading = state.isRoomLoading,
              bannerMessage = state.bannerMessage,
              onDismissBanner = vm::dismissBanner,
              onOpenProfile = { vm.navigateTo(AppScreen.PROFILE) },
              onUpgradeAccount = { vm.navigateTo(AppScreen.UPGRADE_ACCOUNT) },
              onPlayPractice = { vm.navigateTo(AppScreen.PRACTICE_TABLE) },
              onPlayMatchmaking = { vm.navigateTo(AppScreen.AI_MATCH_TABLE) },
              onCreateRoom = { mode -> vm.createPrivateRoom(mode) },
              onJoinRoom = vm::joinPrivateRoom,
            )
          }
        }
      }

      AppScreen.PROFILE -> {
        val player = state.activePlayer
        if (player == null) {
          vm.navigateTo(AppScreen.WELCOME, pushBackStack = false)
        } else {
          key(player.playerId) {
            ProfileScreen(
              player = player,
              bannerMessage = state.bannerMessage,
              onDismissBanner = vm::dismissBanner,
              onUpdateUsername = vm::updateUsername,
              onSelectAvatar = vm::updateAvatar,
              onUpgradeAccount = { vm.navigateTo(AppScreen.UPGRADE_ACCOUNT) },
              onSignOut = { clearGuest ->
                if (player.isGuest) {
                  vm.onSignedOutComplete(clearGuestData = clearGuest)
                } else {
                  vm.prepareBeforeSignOut()
                  GoogleAuthHelper.signOut(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = { vm.onSignedOutComplete(clearGuestData = false) },
                  )
                }
              },
              onBack = vm::navigateBack,
            )
          }
        }
      }

      AppScreen.PRACTICE_TABLE -> {
        PracticePoolScreen(
          isAiMatch = false,
          playerName = state.activePlayer?.username ?: "Guest",
          onMatchFinished = { mode, opp, won, pots, xp ->
            vm.recordMatchCompleted(mode, opp, won, pots, xp)
          },
          onBack = vm::navigateBack,
        )
      }

      AppScreen.AI_MATCH_TABLE -> {
        PracticePoolScreen(
          isAiMatch = true,
          playerName = state.activePlayer?.username ?: "Guest",
          onMatchFinished = { mode, opp, won, pots, xp ->
            vm.recordMatchCompleted(mode, opp, won, pots, xp)
          },
          onBack = vm::navigateBack,
        )
      }
    }
  }
}
