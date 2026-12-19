package com.example

import com.example.data.AuthValidation
import com.example.data.RankTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {
  @Test
  fun emailValidation_acceptsValidAndRejectsInvalid() {
    assertNull(AuthValidation.validateEmail("player@jimlexpool.com"))
    assertNotNull(AuthValidation.validateEmail(""))
    assertNotNull(AuthValidation.validateEmail("not-an-email"))
    assertNotNull(AuthValidation.validateEmail("player@"))
  }

  @Test
  fun usernameValidation_blocksDuplicatesAndInvalidCharacters() {
    assertNull(AuthValidation.validateUsername("EmeraldCue_99"))
    assertNotNull(AuthValidation.validateUsername("ab"))
    assertNotNull(AuthValidation.validateUsername("bad name!"))
    assertNotNull(AuthValidation.validateUsername("Jimlex"))
    assertNull(AuthValidation.validateUsername("Jimlex", currentUsername = "Jimlex"))
  }

  @Test
  fun passwordStrength_enforcesStrongPasswordRules() {
    assertNotNull(AuthValidation.validateNewPassword("short"))
    assertNotNull(AuthValidation.validateNewPassword("alllowercase1"))
    assertNull(AuthValidation.validateNewPassword("Emerald!2026"))
    assertTrue(AuthValidation.evaluatePassword("Emerald!2026").score == 4)
  }

  @Test
  fun confirmPassword_checksExactMatch() {
    assertNull(AuthValidation.validatePasswordConfirm("Secret!1", "Secret!1"))
    assertNotNull(AuthValidation.validatePasswordConfirm("Secret!1", "Secret!2"))
  }

  @Test
  fun roomCodeValidation_enforcesSixCharCode() {
    assertNull(AuthValidation.validateRoomCode("K7M9P2"))
    assertNotNull(AuthValidation.validateRoomCode("123"))
    assertNotNull(AuthValidation.validateRoomCode("O0I1AB"))
  }

  @Test
  fun rankTierProgression_mapsXpCorrectly() {
    assertEquals(RankTier.BRONZE, RankTier.fromXp(0))
    assertEquals(RankTier.SILVER, RankTier.fromXp(300))
    assertEquals(RankTier.EMERALD, RankTier.fromXp(900))
    assertEquals(RankTier.GOLD, RankTier.fromXp(1800))
    assertEquals(RankTier.DIAMOND, RankTier.fromXp(3500))
    assertEquals(RankTier.GRANDMASTER, RankTier.fromXp(7500))
  }
}
