package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.data.model.UserDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

internal val Context.rattilDataStore by preferencesDataStore(name = "rattil_session_prefs")

data class EncryptedToken(val ciphertext: String, val iv: String)

interface SessionTokenCipher {
  fun encrypt(token: String): EncryptedToken
  fun decrypt(encryptedToken: EncryptedToken): String
}

data class SessionSnapshot(
  val token: String?,
  val user: UserDto?,
  val migrationPending: Boolean = false,
  val storageError: Boolean = false,
  val retryableError: Boolean = false,
)

data class SessionExpiredEvent(val id: Long, val token: String)

interface SessionStore {
  val currentBaseUrl: StateFlow<String>
  val sessionExpiredEvents: Flow<SessionExpiredEvent>
  fun peekToken(): String?
  fun peekBaseUrl(): String
  suspend fun initialize(): SessionSnapshot
  suspend fun saveSession(token: String, user: UserDto)
  suspend fun updateBaseUrl(rawUrl: String)
  suspend fun clearSession()
  fun notifySessionExpired(tokenUsed: String)
  suspend fun clearSessionIfExpired(token: String): Boolean
}

class SessionManager(
  private val context: Context,
  private val tokenCipher: SessionTokenCipher = AndroidKeystoreTokenCipher(),
) : SessionStore {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val userAdapter = moshi.adapter(UserDto::class.java)

  // Keep auth_token as the legacy key until its encrypted replacement has been verified.
  private val legacyTokenKey = stringPreferencesKey("auth_token")
  private val encryptedTokenKey = stringPreferencesKey("auth_token_encrypted_v1")
  private val tokenIvKey = stringPreferencesKey("auth_token_iv_v1")
  private val userKey = stringPreferencesKey("user_json")
  private val baseUrlKey = stringPreferencesKey("api_base_url")

  private val stateMutex = Mutex()
  private val eventLock = Any()
  private var initialized = false
  @Volatile private var pendingUnauthorizedToken: String? = null
  private var nextEventId = 0L

  private val _currentToken = MutableStateFlow<String?>(null)
  private val _currentBaseUrl = MutableStateFlow(normalizeBaseUrl(BuildConfig.RATTIL_API_BASE_URL))
  private val _isInitialized = MutableStateFlow(false)
  private val expiredEvents = Channel<SessionExpiredEvent>(Channel.UNLIMITED)

  override val currentBaseUrl: StateFlow<String> = _currentBaseUrl.asStateFlow()
  val currentToken: StateFlow<String?> = _currentToken.asStateFlow()
  val tokenFlow: StateFlow<String?> = currentToken
  val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()
  override val sessionExpiredEvents: Flow<SessionExpiredEvent> = expiredEvents.receiveAsFlow()

  val userFlow: Flow<UserDto?> = context.rattilDataStore.data.map { prefs ->
    prefs[userKey]?.let(::parseUserOrNull)
  }

  override suspend fun initialize(): SessionSnapshot = stateMutex.withLock {
    if (initialized) {
      return@withLock snapshotFromCurrentStore()
    }

    try {
      val prefs = context.rattilDataStore.data.first()
      val user = prefs[userKey]?.let(::parseUserOrNull)
      val encrypted = prefs[encryptedTokenKey]
      val iv = prefs[tokenIvKey]

      val snapshot = when {
        encrypted != null && iv != null -> {
          try {
            val decrypted = tokenCipher.decrypt(EncryptedToken(encrypted, iv))
            if (prefs[legacyTokenKey] != null) {
              // Complete a previous interrupted migration only after the encrypted value is valid.
              context.rattilDataStore.edit { it.remove(legacyTokenKey) }
            }
            SessionSnapshot(decrypted, user)
          } catch (e: CancellationException) {
            throw e
          } catch (_: TokenKeyMissingException) {
            val legacy = prefs[legacyTokenKey]
            if (legacy != null) {
              migrateLegacyToken(legacy, user)
            } else {
              clearUnrecoverableEncryptedSession()
              SessionSnapshot(token = null, user = null, storageError = true)
            }
          } catch (_: TokenKeyPermanentlyInvalidException) {
            val legacy = prefs[legacyTokenKey]
            if (legacy != null) migrateLegacyToken(legacy, user)
            else {
              clearUnrecoverableEncryptedSession()
              SessionSnapshot(token = null, user = null, storageError = true)
            }
          } catch (_: InvalidEncryptedTokenException) {
            val legacy = prefs[legacyTokenKey]
            if (legacy != null) migrateLegacyToken(legacy, user)
            else {
              clearUnrecoverableEncryptedSession()
              SessionSnapshot(token = null, user = null, storageError = true)
            }
          } catch (_: TransientTokenCipherException) {
            // Preserve the encrypted material and let the user retry when Keystore is available.
            SessionSnapshot(token = null, user = null, storageError = true, retryableError = true)
          }
        }
        prefs[legacyTokenKey] != null -> migrateLegacyToken(prefs[legacyTokenKey]!!, user)
        else -> SessionSnapshot(token = null, user = null)
      }

      prefs[baseUrlKey]?.let { saved -> _currentBaseUrl.value = normalizeBaseUrl(saved) }
      _currentToken.value = snapshot.token
      initialized = !snapshot.retryableError
      _isInitialized.value = true
      snapshot
    } catch (e: CancellationException) {
      throw e
    } catch (_: IOException) {
      initialized = false
      _isInitialized.value = true
      SessionSnapshot(token = null, user = null, storageError = true, retryableError = true)
    } catch (_: Exception) {
      initialized = false
      _isInitialized.value = true
      SessionSnapshot(token = null, user = null, storageError = true, retryableError = true)
    }
  }

  private fun parseUserOrNull(json: String): UserDto? = try {
    userAdapter.fromJson(json)
  } catch (e: CancellationException) {
    throw e
  } catch (_: Exception) {
    null
  }

  private suspend fun clearUnrecoverableEncryptedSession() {
    context.rattilDataStore.edit { stored ->
      stored.remove(encryptedTokenKey)
      stored.remove(tokenIvKey)
      stored.remove(userKey)
    }
  }

  private suspend fun migrateLegacyToken(token: String, user: UserDto?): SessionSnapshot {
    return try {
      val encrypted = tokenCipher.encrypt(token)
      check(tokenCipher.decrypt(encrypted) == token) { "Encrypted token verification failed" }
      context.rattilDataStore.edit { stored ->
        stored[encryptedTokenKey] = encrypted.ciphertext
        stored[tokenIvKey] = encrypted.iv
      }
      val stored = context.rattilDataStore.data.first()
      val persisted = EncryptedToken(
        stored[encryptedTokenKey] ?: error("Encrypted token was not persisted"),
        stored[tokenIvKey] ?: error("Token IV was not persisted"),
      )
      check(tokenCipher.decrypt(persisted) == token) { "Persisted token verification failed" }
      context.rattilDataStore.edit { it.remove(legacyTokenKey) }
      SessionSnapshot(token, user)
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // Preserve the old token if encryption or verification failed; retry on next startup.
      SessionSnapshot(token, user, migrationPending = true, storageError = true, retryableError = true)
    }
  }

  private suspend fun snapshotFromCurrentStore(): SessionSnapshot {
    val prefs = context.rattilDataStore.data.first()
    val user = prefs[userKey]?.let(::parseUserOrNull)
    val token = _currentToken.value ?: prefs[legacyTokenKey]
    return SessionSnapshot(token, user, migrationPending = prefs[legacyTokenKey] != null)
  }

  override fun peekToken(): String? = _currentToken.value

  override fun peekBaseUrl(): String = _currentBaseUrl.value

  override suspend fun saveSession(token: String, user: UserDto) = stateMutex.withLock {
    val encrypted = tokenCipher.encrypt(token)
    check(tokenCipher.decrypt(encrypted) == token) { "Encrypted token verification failed" }
    context.rattilDataStore.edit { prefs ->
      prefs[encryptedTokenKey] = encrypted.ciphertext
      prefs[tokenIvKey] = encrypted.iv
      prefs[userKey] = userAdapter.toJson(user)
      prefs.remove(legacyTokenKey)
    }
    synchronized(eventLock) { pendingUnauthorizedToken = null }
    _currentToken.value = token
    initialized = true
    _isInitialized.value = true
  }

  suspend fun updateUser(user: UserDto) = stateMutex.withLock {
    context.rattilDataStore.edit { prefs -> prefs[userKey] = userAdapter.toJson(user) }
  }

  override suspend fun updateBaseUrl(rawUrl: String) = stateMutex.withLock {
    val normalized = normalizeBaseUrl(rawUrl)
    context.rattilDataStore.edit { prefs -> prefs[baseUrlKey] = normalized }
    _currentBaseUrl.value = normalized
  }

  override suspend fun clearSession() = stateMutex.withLock {
    context.rattilDataStore.edit { prefs ->
      prefs.remove(legacyTokenKey)
      prefs.remove(encryptedTokenKey)
      prefs.remove(tokenIvKey)
      prefs.remove(userKey)
    }
    synchronized(eventLock) { pendingUnauthorizedToken = null }
    _currentToken.value = null
    initialized = true
    _isInitialized.value = true
  }

  override fun notifySessionExpired(tokenUsed: String) {
    synchronized(eventLock) {
      if (tokenUsed.isBlank() || _currentToken.value != tokenUsed || pendingUnauthorizedToken == tokenUsed) return
      pendingUnauthorizedToken = tokenUsed
      _currentToken.value = null
      nextEventId += 1
      // An unlimited, open channel queues the event if the UI collector is not ready yet.
      check(expiredEvents.trySend(SessionExpiredEvent(nextEventId, tokenUsed)).isSuccess) {
        "Session expiration event channel is closed"
      }
    }
  }

  override suspend fun clearSessionIfExpired(token: String): Boolean = stateMutex.withLock {
    val mayClear = synchronized(eventLock) {
      pendingUnauthorizedToken == token && _currentToken.value == null
    }
    if (!mayClear) return@withLock false

    context.rattilDataStore.edit { stored ->
      stored.remove(legacyTokenKey)
      stored.remove(encryptedTokenKey)
      stored.remove(tokenIvKey)
      stored.remove(userKey)
    }
    synchronized(eventLock) {
      if (pendingUnauthorizedToken == token) pendingUnauthorizedToken = null
    }
    initialized = true
    _isInitialized.value = true
    true
  }

  companion object {
    fun normalizeBaseUrl(raw: String): String {
      val trimmed = raw.trim().ifEmpty { BuildConfig.RATTIL_API_BASE_URL }.trim()
      if (trimmed.isEmpty()) return ""
      val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        trimmed
      } else {
        "https://$trimmed"
      }
      return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
  }
}
