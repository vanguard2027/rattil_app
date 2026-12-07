package com.example.data.local

import android.content.Context
import java.security.KeyStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.model.UserDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionSecurityInstrumentedTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private val manager = SessionManager(context)
  private val tokenKey = stringPreferencesKey("auth_token")
  private val encryptedKey = stringPreferencesKey("auth_token_encrypted_v1")
  private val ivKey = stringPreferencesKey("auth_token_iv_v1")
  private val userKey = stringPreferencesKey("user_json")

  @Before
  fun clearBefore() = runBlocking { manager.clearSession() }

  @After
  fun clearAfter() = runBlocking { manager.clearSession() }

  @Test
  fun keystoreCipherRoundTripsWithFreshIv() {
    val cipher = AndroidKeystoreTokenCipher("rattil_test_session_token")
    val first = cipher.encrypt("test-token-value")
    val second = cipher.encrypt("test-token-value")

    assertEquals("test-token-value", cipher.decrypt(first))
    assertNotEquals(first.iv, second.iv)
  }

  @Test
  fun keystoreCipherRejectsTamperedCiphertext() {
    val cipher = AndroidKeystoreTokenCipher("rattil_test_tamper_token")
    val encrypted = cipher.encrypt("integrity-protected")
    val tampered = encrypted.copy(ciphertext = encrypted.ciphertext.dropLast(2) + "AA")

    org.junit.Assert.assertThrows(Exception::class.java) { cipher.decrypt(tampered) }
  }

  @Test
  fun missingKeystoreKeyClearsUnrecoverableSessionWithoutCrashing() = runBlocking {
    manager.saveSession("unrecoverable-token", UserDto(9, "Test", "test_9", "student"))
    KeyStore.getInstance("AndroidKeyStore").apply {
      load(null)
      deleteEntry("rattil_session_token_v1")
    }

    val recovered = SessionManager(context).initialize()
    val prefs = context.rattilDataStore.data.first()

    assertNull(recovered.token)
    assertEquals(true, recovered.storageError)
    assertNull(prefs[encryptedKey])
    assertNull(prefs[ivKey])
    assertNull(prefs[userKey])
  }

  @Test
  fun migratesLegacyTokenOnlyAfterEncryptedValueCanBeReadBack() = runBlocking {
    val legacyToken = "legacy-session-value"
    val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter(UserDto::class.java)
    context.rattilDataStore.edit { prefs ->
      prefs[tokenKey] = legacyToken
      prefs[userKey] = adapter.toJson(UserDto(7, "Test", "test_user", "student"))
    }

    val snapshot = SessionManager(context).initialize()
    val prefs = context.rattilDataStore.data.first()
    val encrypted = prefs[encryptedKey]
    val iv = prefs[ivKey]

    assertEquals(legacyToken, snapshot.token)
    assertNotNull(encrypted)
    assertNotNull(iv)
    assertNotEquals(legacyToken, encrypted)
    assertNull("Legacy token should be removed after verified migration", prefs[tokenKey])
    assertEquals(legacyToken, AndroidKeystoreTokenCipher().decrypt(EncryptedToken(encrypted!!, iv!!)))
    assertEquals(legacyToken, SessionManager(context).initialize().token)
  }

  @Test
  fun failedKeystoreMigrationKeepsLegacyTokenAndDoesNotCrash() = runBlocking {
    val legacyToken = "legacy-preserved"
    context.rattilDataStore.edit { it[tokenKey] = legacyToken }
    val failingCipher = object : SessionTokenCipher {
      override fun encrypt(token: String): EncryptedToken = error("Keystore unavailable")
      override fun decrypt(encryptedToken: EncryptedToken): String = error("Keystore unavailable")
    }

    val snapshot = SessionManager(context, failingCipher).initialize()
    val prefs = context.rattilDataStore.data.first()

    assertEquals(legacyToken, snapshot.token)
    assertEquals(true, snapshot.migrationPending)
    assertEquals(legacyToken, prefs[tokenKey])
  }

  @Test
  fun concurrentUnauthorizedResponsesQueueOneEventAndClearOnlyThatSession() = runBlocking {
    manager.saveSession("session-to-expire", UserDto(8, "Test", "student_8", "student"))
    val firstEvent = async { manager.sessionExpiredEvents.first() }
    repeat(10) { manager.notifySessionExpired("session-to-expire") }

    assertEquals("session-to-expire", firstEvent.await().token)
    assertNull(manager.peekToken())
    assertEquals(true, manager.clearSessionIfExpired("session-to-expire"))
    assertEquals(null, withTimeoutOrNull(100) { manager.sessionExpiredEvents.first() })
  }

  @Test
  fun temporaryKeystoreFailurePreservesCiphertextAndRequestsRetry() = runBlocking {
    context.rattilDataStore.edit {
      it[encryptedKey] = "stored-ciphertext"
      it[ivKey] = "stored-iv"
      it[userKey] = "cached-user-json"
    }
    val temporarilyUnavailable = object : SessionTokenCipher {
      override fun encrypt(token: String) = error("Not used")
      override fun decrypt(encryptedToken: EncryptedToken): String = throw TransientTokenCipherException()
    }

    val snapshot = SessionManager(context, temporarilyUnavailable).initialize()
    val prefs = context.rattilDataStore.data.first()

    assertEquals(true, snapshot.retryableError)
    assertEquals(true, snapshot.storageError)
    assertEquals("stored-ciphertext", prefs[encryptedKey])
    assertEquals("stored-iv", prefs[ivKey])
    assertEquals("cached-user-json", prefs[userKey])
  }

  @Test
  fun missingInvalidatedOrCorruptKeyMaterialRequiresLoginAndIsCleared() = runBlocking {
    val failures = listOf(
      TokenKeyMissingException(),
      TokenKeyPermanentlyInvalidException(),
      InvalidEncryptedTokenException(),
    )
    failures.forEach { failure ->
      context.rattilDataStore.edit {
        it[encryptedKey] = "unrecoverable-ciphertext"
        it[ivKey] = "unrecoverable-iv"
        it[userKey] = "cached-user-json"
      }
      val failingCipher = object : SessionTokenCipher {
        override fun encrypt(token: String) = error("Not used")
        override fun decrypt(encryptedToken: EncryptedToken): String = throw failure
      }

      val snapshot = SessionManager(context, failingCipher).initialize()
      val prefs = context.rattilDataStore.data.first()
      assertEquals(false, snapshot.retryableError)
      assertEquals(true, snapshot.storageError)
      assertNull(snapshot.token)
      assertNull(prefs[encryptedKey])
      assertNull(prefs[ivKey])
      assertNull(prefs[userKey])
    }
  }

  @Test
  fun cancellationDuringSessionLoadingIsRethrown() {
    val cancelledCipher = object : SessionTokenCipher {
      override fun encrypt(token: String) = error("Not used")
      override fun decrypt(encryptedToken: EncryptedToken): String = throw CancellationException("cancel load")
    }
    runBlocking {
      context.rattilDataStore.edit {
        it[encryptedKey] = "ciphertext"
        it[ivKey] = "iv"
      }
    }

    org.junit.Assert.assertThrows(CancellationException::class.java) {
      runBlocking { SessionManager(context, cancelledCipher).initialize() }
    }
  }

  @Test
  fun cancellationDuringLegacyMigrationIsRethrownAndKeepsLegacyValue() {
    runBlocking { context.rattilDataStore.edit { it[tokenKey] = "legacy-token" } }
    val cancelledCipher = object : SessionTokenCipher {
      override fun encrypt(token: String): EncryptedToken = throw CancellationException("cancel migration")
      override fun decrypt(encryptedToken: EncryptedToken): String = error("Not used")
    }

    org.junit.Assert.assertThrows(CancellationException::class.java) {
      runBlocking { SessionManager(context, cancelledCipher).initialize() }
    }
    val prefs = runBlocking { context.rattilDataStore.data.first() }
    assertEquals("legacy-token", prefs[tokenKey])
  }

  @Test
  fun cancellationDuringSessionSaveIsRethrownWithoutWritingSession() {
    val cancelledCipher = object : SessionTokenCipher {
      override fun encrypt(token: String): EncryptedToken = throw CancellationException("cancel save")
      override fun decrypt(encryptedToken: EncryptedToken): String = error("Not used")
    }

    org.junit.Assert.assertThrows(CancellationException::class.java) {
      runBlocking { SessionManager(context, cancelledCipher).saveSession("not-saved", UserDto(10, "Test", "test_10", "student")) }
    }
    val prefs = runBlocking { context.rattilDataStore.data.first() }
    assertNull(prefs[tokenKey])
    assertNull(prefs[encryptedKey])
    assertNull(prefs[ivKey])
  }
}
