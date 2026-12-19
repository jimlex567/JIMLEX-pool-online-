package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AuthValidation
import com.example.data.BannerMessage
import com.example.data.GoogleAuthHelper
import com.example.data.NoticeTone
import com.example.data.PlayerProfile
import com.example.ui.components.BannerNotice
import com.example.ui.components.EmeraldActionButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JimlexBrandLogo
import com.example.ui.components.LuxuryOutlineButton
import com.example.ui.components.PasswordStrengthMeter
import com.example.ui.components.PremiumTextField
import com.example.ui.theme.DeepBaize
import com.example.ui.theme.ElevatedBaize
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.SageSecondary
import com.google.firebase.auth.FirebaseUser

enum class AuthScreenMode {
  CREATE_ACCOUNT,
  SIGN_IN,
  UPGRADE_GUEST,
}

@Composable
fun AuthFlowScreen(
  mode: AuthScreenMode,
  guestProfile: PlayerProfile?,
  isLoading: Boolean,
  bannerMessage: BannerMessage?,
  onDismissBanner: () -> Unit,
  onSetLoading: (Boolean) -> Unit,
  onGoogleSignedIn: (FirebaseUser) -> Unit,
  onAuthError: (String, String) -> Unit,
  onContinueAsGuest: () -> Unit,
  onSwitchMode: (AuthScreenMode) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var localNotice by remember(mode) { mutableStateOf<BannerMessage?>(null) }
  var username by remember(mode) { mutableStateOf(guestProfile?.username.orEmpty()) }
  var email by remember(mode) { mutableStateOf("") }
  var password by remember(mode) { mutableStateOf("") }
  var confirmPassword by remember(mode) { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }

  var usernameError by remember { mutableStateOf<String?>(null) }
  var emailError by remember { mutableStateOf<String?>(null) }
  var passwordError by remember { mutableStateOf<String?>(null) }
  var confirmError by remember { mutableStateOf<String?>(null) }

  val passwordStrength = remember(password) { AuthValidation.evaluatePassword(password) }

  val title = when (mode) {
    AuthScreenMode.CREATE_ACCOUNT -> "Create Your Account"
    AuthScreenMode.SIGN_IN -> "Welcome Back"
    AuthScreenMode.UPGRADE_GUEST -> "Upgrade Guest Account"
  }
  val subtitle = when (mode) {
    AuthScreenMode.CREATE_ACCOUNT -> "Register with Google to verify your identity, sync rankings, and unlock live private rooms."
    AuthScreenMode.SIGN_IN -> "Sign in with Google to restore your rank, XP, match history, and private tables."
    AuthScreenMode.UPGRADE_GUEST -> "Keep your guest XP, wins, and rank when you link your Google account."
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(listOf(DeepBaize, ObsidianFelt, ObsidianFelt))
      ),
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
          .widthIn(max = 520.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("auth_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = GoldLight,
          )
        }
        Spacer(Modifier.weight(1f))
        JimlexBrandLogo(compact = true)
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(48.dp))
      }

      Spacer(Modifier.height(14.dp))

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 480.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
          color = IvoryText,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = SageSecondary,
          textAlign = TextAlign.Center,
        )

        if (mode == AuthScreenMode.UPGRADE_GUEST && guestProfile != null) {
          Spacer(Modifier.height(16.dp))
          GuestProgressPreserveCard(guestProfile)
        }

        val activeBanner = localNotice ?: bannerMessage
        if (activeBanner != null) {
          Spacer(Modifier.height(14.dp))
          BannerNotice(
            message = activeBanner,
            onDismiss = {
              if (localNotice != null) localNotice = null else onDismissBanner()
            },
          )
        }

        Spacer(Modifier.height(20.dp))

        // Primary Provisioned Firebase Auth Provider: Google Sign-In via Jetpack Credential Manager
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = DeepBaize,
          border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "RECOMMENDED • INSTANT CLOUD SYNC",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = EmeraldBright,
              )
            }

            GoldPrimaryButton(
              text = when {
                isLoading -> "CONNECTING..."
                mode == AuthScreenMode.UPGRADE_GUEST -> "UPGRADE WITH GOOGLE"
                mode == AuthScreenMode.CREATE_ACCOUNT -> "CONTINUE WITH GOOGLE"
                else -> "SIGN IN WITH GOOGLE"
              },
              leadingIcon = if (isLoading) null else Icons.Filled.AccountCircle,
              enabled = !isLoading,
              modifier = Modifier.testTag("google_sign_in_button"),
              onClick = {
                localNotice = null
                onSetLoading(true)
                GoogleAuthHelper.onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = scope,
                  onAuthSuccess = { user ->
                    onGoogleSignedIn(user)
                  },
                  onAuthError = { msg ->
                    onSetLoading(false)
                    onAuthError("Google Sign-In Failed", msg)
                  },
                  onAuthCancelled = {
                    onSetLoading(false)
                  },
                )
              },
            )

            if (isLoading) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  color = GoldLight,
                  strokeWidth = 2.dp,
                )
                Text(
                  text = "Syncing your billiards profile...",
                  style = MaterialTheme.typography.bodyMedium,
                  color = SageSecondary,
                )
              }
            } else {
              Text(
                text = "Uses Firebase Authentication with verified Google credentials. No plain-text passwords are ever stored.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = SageSecondary,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        Spacer(Modifier.height(20.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(modifier = Modifier.weight(1f), color = EmeraldBorder)
          Text(
            text = "EMAIL PREVIEW & VALIDATION",
            style = MaterialTheme.typography.labelSmall,
            color = SageSecondary,
          )
          HorizontalDivider(modifier = Modifier.weight(1f), color = EmeraldBorder)
        }

        Spacer(Modifier.height(14.dp))

        // Transparent email validation card (does NOT fake Firebase Email/Password auth)
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = ElevatedBaize.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, EmeraldBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier
                  .padding(top = 2.dp)
                  .size(18.dp),
              )
              Text(
                text = "Email/Password sign-in is not provisioned automatically in this environment (enable it in the Firebase Console if needed). Use the form below to validate your details or continue instantly with Google Sign-In above.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = SageSecondary,
              )
            }

            if (mode != AuthScreenMode.SIGN_IN) {
              PremiumTextField(
                value = username,
                onValueChange = {
                  username = it
                  usernameError = null
                },
                label = stringResource(R.string.label_username),
                placeholder = "e.g., EmeraldCue_99",
                leadingIcon = Icons.Outlined.AlternateEmail,
                errorText = usernameError,
                modifier = Modifier.testTag("username_input"),
              )
            }

            PremiumTextField(
              value = email,
              onValueChange = {
                email = it
                emailError = null
              },
              label = stringResource(R.string.label_email),
              placeholder = "player@example.com",
              leadingIcon = Icons.Outlined.Email,
              errorText = emailError,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              modifier = Modifier.testTag("email_input"),
            )

            PremiumTextField(
              value = password,
              onValueChange = {
                password = it
                passwordError = null
              },
              label = stringResource(R.string.label_password),
              leadingIcon = Icons.Filled.Lock,
              errorText = passwordError,
              isPassword = true,
              passwordVisible = showPassword,
              onTogglePasswordVisibility = { showPassword = !showPassword },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              modifier = Modifier.testTag("password_input"),
            )

            if (mode != AuthScreenMode.SIGN_IN && password.isNotEmpty()) {
              PasswordStrengthMeter(strength = passwordStrength)
            }

            if (mode != AuthScreenMode.SIGN_IN) {
              PremiumTextField(
                value = confirmPassword,
                onValueChange = {
                  confirmPassword = it
                  confirmError = null
                },
                label = stringResource(R.string.label_confirm_password),
                leadingIcon = Icons.Filled.Lock,
                errorText = confirmError,
                isPassword = true,
                passwordVisible = showPassword,
                onTogglePasswordVisibility = { showPassword = !showPassword },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.testTag("confirm_password_input"),
              )
            }

            EmeraldActionButton(
              text = if (mode == AuthScreenMode.SIGN_IN) "CHECK LOGIN DETAILS" else "VALIDATE DETAILS",
              modifier = Modifier.testTag("validate_email_button"),
              onClick = {
                val uErr = if (mode != AuthScreenMode.SIGN_IN) {
                  AuthValidation.validateUsername(username, guestProfile?.username)
                } else null
                val eErr = AuthValidation.validateEmail(email)
                val pErr = if (mode == AuthScreenMode.SIGN_IN) {
                  AuthValidation.validateLoginPassword(password)
                } else {
                  AuthValidation.validateNewPassword(password)
                }
                val cErr = if (mode != AuthScreenMode.SIGN_IN) {
                  AuthValidation.validatePasswordConfirm(password, confirmPassword)
                } else null

                usernameError = uErr
                emailError = eErr
                passwordError = pErr
                confirmError = cErr

                if (uErr == null && eErr == null && pErr == null && cErr == null) {
                  // Clear sensitive password from memory immediately; never store locally
                  password = ""
                  confirmPassword = ""
                  localNotice = if (!AuthValidation.isNetworkAvailable(context)) {
                    BannerMessage(
                      title = "No Internet Connection",
                      body = "Check your network connection and try again.",
                      tone = NoticeTone.ERROR,
                    )
                  } else {
                    BannerMessage(
                      title = "Use Google Sign-In to Finish",
                      body = "Your inputs passed validation (password was not saved). To authenticate with Firebase now, tap ${if (mode == AuthScreenMode.SIGN_IN) "Sign in with Google" else "Continue with Google"} above—or enable Email/Password Auth in the Firebase Console.",
                      tone = NoticeTone.INFO,
                    )
                  }
                }
              },
            )

            if (mode == AuthScreenMode.SIGN_IN) {
              TextButton(
                onClick = {
                  val eErr = AuthValidation.validateEmail(email)
                  emailError = eErr
                  localNotice = if (eErr != null) {
                    BannerMessage("Invalid Email", eErr, NoticeTone.ERROR)
                  } else if (!AuthValidation.isNetworkAvailable(context)) {
                    BannerMessage(
                      "No Internet Connection",
                      "Connect to the internet to check password reset options.",
                      NoticeTone.ERROR,
                    )
                  } else {
                    BannerMessage(
                      "Password Reset Notice",
                      "Google-authenticated accounts manage passwords via Google Account recovery. Email/Password reset links require enabling Email/Password Auth in the Firebase Console.",
                      NoticeTone.INFO,
                    )
                  }
                },
                modifier = Modifier.align(Alignment.End),
              ) {
                Text(
                  text = stringResource(R.string.label_forgot_password),
                  color = GoldLight,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }

        if (mode != AuthScreenMode.UPGRADE_GUEST) {
          Spacer(Modifier.height(14.dp))
          LuxuryOutlineButton(
            text = "CONTINUE AS GUEST",
            leadingIcon = Icons.Filled.PlayArrow,
            accentColor = EmeraldPrimary,
            onClick = onContinueAsGuest,
            modifier = Modifier.testTag("auth_guest_fallback_button"),
          )

          Spacer(Modifier.height(8.dp))
          TextButton(
            onClick = {
              onSwitchMode(
                if (mode == AuthScreenMode.SIGN_IN) AuthScreenMode.CREATE_ACCOUNT
                else AuthScreenMode.SIGN_IN
              )
            },
          ) {
            Text(
              text = if (mode == AuthScreenMode.SIGN_IN) {
                "New to Jimlex? Create an account"
              } else {
                "Already have an account? Sign in"
              },
              color = GoldLight,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            )
          }
        }
        Spacer(Modifier.height(18.dp))
      }
    }
  }
}

@Composable
private fun GuestProgressPreserveCard(guest: PlayerProfile) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = DeepBaize,
    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.TrendingUp,
          contentDescription = null,
          tint = EmeraldBright,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Progress That Will Be Preserved",
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
          color = EmeraldBright,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        MiniPreserveStat("Guest ID", guest.playerId.takeLast(9))
        MiniPreserveStat("XP", guest.xp.toString())
        MiniPreserveStat("Matches", guest.matchesPlayed.toString())
        MiniPreserveStat("Rank", guest.rank.label.substringBefore(" "))
      }
    }
  }
}

@Composable
private fun MiniPreserveStat(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
      ),
      color = IvoryText,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = SageSecondary,
    )
  }
}
