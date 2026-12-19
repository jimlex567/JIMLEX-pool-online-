package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object AuthValidation {
  private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  private val USERNAME_REGEX = Regex("^[A-Za-z0-9_]+$")
  private val ROOM_CODE_REGEX = Regex("^[A-HJ-NP-Z2-9]{6}$")

  // Simulated existing usernames to demonstrate duplicate username detection in offline/guest mode.
  val RESERVED_USERNAMES = setOf(
    "jimlex",
    "jimlexpro",
    "admin",
    "administrator",
    "moderator",
    "champion8",
    "emeraldshark",
    "goldbreak",
    "velvetcue",
    "poolmaster",
  )

  fun validateEmail(raw: String): String? {
    val email = raw.trim()
    return when {
      email.isEmpty() -> "Please enter your email address."
      !EMAIL_REGEX.matches(email) -> "Enter a valid email address (for example, player@example.com)."
      email.length > 120 -> "Email address is too long."
      else -> null
    }
  }

  fun validateUsername(raw: String, currentUsername: String? = null): String? {
    val name = raw.trim()
    return when {
      name.isEmpty() -> "Please choose a player username."
      name.length < 3 || name.length > 18 -> "Username must be between 3 and 18 characters."
      !USERNAME_REGEX.matches(name) -> "Username can only contain letters, numbers, and underscores."
      name.lowercase() in RESERVED_USERNAMES && !name.equals(currentUsername, ignoreCase = true) ->
        "That username is already taken. Try a different unique name."
      else -> null
    }
  }

  fun evaluatePassword(raw: String): PasswordStrength {
    val hasLength = raw.length >= 8
    val hasUpper = raw.any { it.isUpperCase() }
    val hasLower = raw.any { it.isLowerCase() }
    val hasDigit = raw.any { it.isDigit() }
    val hasSymbol = raw.any { !it.isLetterOrDigit() }

    val checksPassed = listOf(hasLength, hasUpper, hasLower, hasDigit, hasSymbol).count { it }
    val score = when {
      raw.isEmpty() -> 0
      !hasLength -> 1
      checksPassed <= 2 -> 1
      checksPassed == 3 -> 2
      checksPassed == 4 -> 3
      else -> 4
    }
    val label = when (score) {
      0 -> ""
      1 -> "Weak"
      2 -> "Fair"
      3 -> "Good"
      else -> "Strong"
    }
    return PasswordStrength(
      score = score,
      label = label,
      hasLength = hasLength,
      hasUppercase = hasUpper,
      hasLowercase = hasLower,
      hasDigit = hasDigit,
      hasSymbol = hasSymbol,
    )
  }

  fun validateNewPassword(raw: String): String? {
    if (raw.isEmpty()) return "Please create a password."
    val strength = evaluatePassword(raw)
    return if (strength.score < 3 || !strength.hasLength || !strength.hasDigit) {
      "Weak password. Use 8+ characters with uppercase, lowercase, a number, and a symbol."
    } else {
      null
    }
  }

  fun validateLoginPassword(raw: String): String? =
    if (raw.isEmpty()) "Please enter your password." else null

  fun validatePasswordConfirm(password: String, confirm: String): String? = when {
    confirm.isEmpty() -> "Please confirm your password."
    password != confirm -> "Passwords do not match. Re-enter both fields."
    else -> null
  }

  fun validateRoomCode(raw: String): String? {
    val code = raw.trim().uppercase()
    return when {
      code.isEmpty() -> "Enter a 6-character invitation code."
      !ROOM_CODE_REGEX.matches(code) -> "Invalid code. Use 6 letters or numbers (excluding 0, 1, I, O)."
      else -> null
    }
  }

  fun isNetworkAvailable(context: Context): Boolean {
    return try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
      val active = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(active) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } catch (_: SecurityException) {
      false
    } catch (_: Exception) {
      false
    }
  }
}
