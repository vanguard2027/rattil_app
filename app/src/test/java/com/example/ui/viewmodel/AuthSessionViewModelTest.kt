package com.example.ui.viewmodel

import com.example.data.local.SessionExpiredEvent
import com.example.data.local.SessionStore
import com.example.data.local.SessionSnapshot
import com.example.data.model.ApiMessageResponse
import com.example.data.model.LoginResponse
import com.example.data.model.UserDto
import com.example.data.remote.ApiResult
import com.example.data.remote.ApiErrorKind
import com.example.data.remote.AuthRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthSessionViewModelTest {
  private val dispatcher = StandardTestDispatcher()
  private lateinit var sessions: FakeSessionStore
  private lateinit var repository: FakeAuthRepository

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
    sessions = FakeSessionStore()
    repository = FakeAuthRepository(sessions)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun restoresOnlyAfterSuccessfulMeCheck() = runTest(dispatcher) {
    sessions.saveSession("restored-token", testUser)
    repository.refreshResult = ApiResult.Success(testUser)

    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()

    assertEquals(SessionStatus.AUTHENTICATED, viewModel.uiState.value.sessionStatus)
    assertEquals(testUser, viewModel.uiState.value.currentUser)
    assertEquals(1, repository.refreshCalls)
  }

  @Test
  fun offlineVerificationKeepsTokenAndDoesNotExposeAuthenticatedUser() = runTest(dispatcher) {
    sessions.saveSession("offline-token", testUser)
    repository.refreshResult = ApiResult.Error("offline", kind = ApiErrorKind.NETWORK)

    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()

    assertEquals(SessionStatus.OFFLINE_UNVERIFIED, viewModel.uiState.value.sessionStatus)
    assertNull(viewModel.uiState.value.currentUser)
    assertEquals("offline-token", sessions.peekToken())
    viewModel.retrySessionVerification()
    viewModel.retrySessionVerification()
    advanceUntilIdle()
    assertEquals(2, repository.refreshCalls)
    assertEquals("offline-token", sessions.peekToken())
  }

  @Test
  fun storageRecoveryRetryReloadsAndMigratesInsteadOfOnlyCallingMe() = runTest(dispatcher) {
    sessions.initializeResults.add(SessionSnapshot("legacy-token", testUser, migrationPending = true, retryableError = true))
    sessions.initializeResults.add(SessionSnapshot("encrypted-token", testUser))
    repository.refreshResult = ApiResult.Success(testUser)

    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()
    assertEquals(SessionStatus.STORAGE_RETRY_REQUIRED, viewModel.uiState.value.sessionStatus)
    assertEquals("legacy-token", sessions.peekToken())

    viewModel.retrySessionVerification()
    advanceUntilIdle()

    assertEquals(SessionStatus.AUTHENTICATED, viewModel.uiState.value.sessionStatus)
    assertEquals("encrypted-token", sessions.peekToken())
    assertEquals(1, repository.refreshCalls)
  }

  @Test
  fun unauthorizedVerificationExpiresAndClearsTheSession() = runTest(dispatcher) {
    sessions.saveSession("expired-token", testUser)
    repository.refreshResult = ApiResult.Error("unauthorized", 401)

    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()

    assertEquals(SessionStatus.EXPIRED, viewModel.uiState.value.sessionStatus)
    assertNull(viewModel.uiState.value.currentUser)
    assertNull(sessions.peekToken())
  }

  @Test
  fun expiredOldTokenCannotClearANewerLoginAndLogoutClearsLocally() = runTest(dispatcher) {
    sessions.saveSession("old-token", testUser)
    repository.refreshResult = ApiResult.Success(testUser)
    repository.loginResult = ApiResult.Success(LoginResponse("new-token", testUser))
    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()

    sessions.notifySessionExpired("old-token")
    sessions.saveSession("new-token", testUser)
    advanceUntilIdle()
    assertEquals("new-token", sessions.peekToken())

    viewModel.login("student_1", "password")
    advanceUntilIdle()
    assertEquals("new-token", sessions.peekToken())
    assertEquals(SessionStatus.AUTHENTICATED, viewModel.uiState.value.sessionStatus)

    viewModel.logout()
    advanceUntilIdle()
    assertNull(sessions.peekToken())
    assertEquals(SessionStatus.SIGNED_OUT, viewModel.uiState.value.sessionStatus)
    assertTrue(repository.logoutCalls > 0)
  }

  @Test
  fun remoteLogoutFailureStillSignsOutLocallyAndIsReportedAsPartialSuccess() = runTest(dispatcher) {
    sessions.saveSession("logout-token", testUser)
    repository.refreshResult = ApiResult.Success(testUser)
    repository.logoutResult = ApiResult.Error("offline", kind = ApiErrorKind.NETWORK)
    val viewModel = AuthViewModel(repository, sessions)
    advanceUntilIdle()

    viewModel.logout()
    advanceUntilIdle()

    assertNull(sessions.peekToken())
    assertEquals(SessionStatus.SIGNED_OUT, viewModel.uiState.value.sessionStatus)
    assertEquals("تم تسجيل الخروج من هذا الجهاز.", viewModel.uiState.value.infoMessage)
    assertTrue(viewModel.uiState.value.errorMessage!!.contains("offline"))
  }

  private class FakeAuthRepository(private val sessions: SessionStore) : AuthRepository {
    var refreshResult: ApiResult<UserDto> = ApiResult.Success(testUser)
    var loginResult: ApiResult<LoginResponse> = ApiResult.Error("not configured")
    var logoutResult: ApiResult<ApiMessageResponse> = ApiResult.Success(ApiMessageResponse("ok"))
    var refreshCalls = 0
    var logoutCalls = 0
    var refreshGate: CompletableDeferred<Unit>? = null

    override suspend fun login(username: String, password: String): ApiResult<LoginResponse> {
      val result = loginResult
      if (result is ApiResult.Success) sessions.saveSession(result.data.token, result.data.user)
      return result
    }

    override suspend fun logout(): ApiResult<ApiMessageResponse> {
      logoutCalls += 1
      sessions.clearSession()
      return logoutResult
    }

    override suspend fun refreshMe(): ApiResult<UserDto> {
      refreshCalls += 1
      refreshGate?.await()
      return refreshResult
    }
  }

  private class FakeSessionStore : SessionStore {
    private val token = MutableStateFlow<String?>(null)
    private val baseUrl = MutableStateFlow("")
    private val events = Channel<SessionExpiredEvent>(Channel.UNLIMITED)
    private var user: UserDto? = null
    private var pendingToken: String? = null
    private var eventId = 0L
    val initializeResults = ArrayDeque<SessionSnapshot>()

    override val currentBaseUrl = baseUrl.asStateFlow()
    override val sessionExpiredEvents: Flow<SessionExpiredEvent> = events.receiveAsFlow()

    override fun peekToken(): String? = token.value
    override fun peekBaseUrl(): String = baseUrl.value
    override suspend fun initialize(): SessionSnapshot {
      if (initializeResults.isEmpty()) return SessionSnapshot(token.value, user)
      val snapshot = initializeResults.removeFirst()
      token.value = snapshot.token
      user = snapshot.user
      return snapshot
    }

    override suspend fun saveSession(token: String, user: UserDto) {
      this.user = user
      pendingToken = null
      this.token.value = token
    }

    override suspend fun updateBaseUrl(rawUrl: String) {
      baseUrl.value = rawUrl
    }

    override suspend fun clearSession() {
      token.value = null
      user = null
      pendingToken = null
    }

    override fun notifySessionExpired(tokenUsed: String) {
      if (token.value != tokenUsed || pendingToken == tokenUsed) return
      pendingToken = tokenUsed
      token.value = null
      events.trySend(SessionExpiredEvent(++eventId, tokenUsed))
    }

    override suspend fun clearSessionIfExpired(token: String): Boolean {
      if (pendingToken != token || this.token.value != null) return false
      user = null
      pendingToken = null
      return true
    }
  }

  private companion object {
    val testUser = UserDto(1, "Test User", "student_1", "student")
  }
}
