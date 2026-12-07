package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionExpiredEvent
import com.example.data.local.SessionManager
import com.example.data.local.SessionStore
import com.example.data.model.UserDto
import com.example.data.remote.ApiResult
import com.example.data.remote.ApiErrorKind
import com.example.data.remote.AuthRepository
import com.example.data.remote.RattilRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class SessionStatus {
  INITIALIZING,
  SIGNED_OUT,
  VERIFYING,
  AUTHENTICATED,
  OFFLINE_UNVERIFIED,
  STORAGE_RETRY_REQUIRED,
  VERIFICATION_FAILED,
  EXPIRED,
}

data class AuthUiState(
  val isInitialized: Boolean = false,
  val currentUser: UserDto? = null,
  val baseUrl: String = "",
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val infoMessage: String? = null,
  val sessionStatus: SessionStatus = SessionStatus.INITIALIZING,
)

class AuthViewModel(
  private val repository: AuthRepository,
  private val sessionManager: SessionStore,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    AuthUiState(baseUrl = sessionManager.peekBaseUrl())
  )
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
  private val verificationMutex = Mutex()
  private var verificationJob: Job? = null

  init {
    viewModelScope.launch {
      sessionManager.sessionExpiredEvents.collect { event -> handleSessionExpired(event) }
    }
    viewModelScope.launch {
      sessionManager.currentBaseUrl.collect { url ->
        _uiState.update { it.copy(baseUrl = url) }
      }
    }
    viewModelScope.launch {
      val snapshot = try {
        sessionManager.initialize()
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
        null
      }
      if (snapshot?.retryableError == true) {
        _uiState.update {
          it.copy(
            isInitialized = true,
            currentUser = null,
            isLoading = false,
            sessionStatus = SessionStatus.STORAGE_RETRY_REQUIRED,
            errorMessage = "تعذر الوصول الآمن إلى الجلسة المحفوظة. أعد المحاولة عند استقرار الجهاز.",
          )
        }
        return@launch
      }
      if (snapshot == null || snapshot.storageError && snapshot.token == null) {
        _uiState.update {
          it.copy(
            isInitialized = true,
            currentUser = null,
            sessionStatus = SessionStatus.SIGNED_OUT,
            errorMessage = "تعذر قراءة بيانات الجلسة المحفوظة. يمكنك تسجيل الدخول مجددًا.",
          )
        }
      } else if (snapshot.token.isNullOrBlank()) {
        _uiState.update {
          it.copy(isInitialized = true, currentUser = null, sessionStatus = SessionStatus.SIGNED_OUT)
        }
      } else {
        _uiState.update {
          it.copy(isInitialized = false, currentUser = null, isLoading = true, sessionStatus = SessionStatus.VERIFYING)
        }
        verifyPersistedSession(snapshot.token, snapshot.user)
      }
    }
  }

  private suspend fun verifyPersistedSession(token: String, cachedUser: UserDto?) = verificationMutex.withLock {
    if (sessionManager.peekToken() != token) return@withLock
    when (val result = repository.refreshMe()) {
      is ApiResult.Success -> {
        if (sessionManager.peekToken() == token) {
          _uiState.update {
            it.copy(
              isInitialized = true,
              currentUser = result.data,
              isLoading = false,
              errorMessage = null,
              sessionStatus = SessionStatus.AUTHENTICATED,
            )
          }
        }
      }
      is ApiResult.Error -> when {
        result.code == 401 -> {
          // Also covers repositories that return the HTTP result without the OkHttp event.
          sessionManager.notifySessionExpired(token)
          _uiState.update {
            it.copy(
              isInitialized = true,
              currentUser = null,
              isLoading = false,
              errorMessage = "انتهت الجلسة. سجّل الدخول مجددًا.",
              sessionStatus = SessionStatus.EXPIRED,
            )
          }
        }
        sessionManager.peekToken() != token -> Unit
        result.kind == ApiErrorKind.NETWORK -> {
          _uiState.update {
            it.copy(
              isInitialized = true,
              currentUser = null,
              isLoading = false,
              errorMessage = "تعذر الاتصال للتحقق من الجلسة. بقيت الجلسة محفوظة؛ أعد المحاولة عند عودة الاتصال.",
              sessionStatus = SessionStatus.OFFLINE_UNVERIFIED,
            )
          }
        }
        else -> {
          _uiState.update {
            it.copy(
              isInitialized = true,
              currentUser = null,
              isLoading = false,
              errorMessage = result.message,
              sessionStatus = SessionStatus.VERIFICATION_FAILED,
            )
          }
        }
      }
    }
  }

  private suspend fun handleSessionExpired(event: SessionExpiredEvent) {
    val cleared = try {
      sessionManager.clearSessionIfExpired(event.token)
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (_: Exception) {
      false
    }
    if (!cleared && sessionManager.peekToken() != null) return
    _uiState.update {
      it.copy(
        isInitialized = true,
        currentUser = null,
        isLoading = false,
        errorMessage = if (cleared) {
          "انتهت الجلسة أو لم تعد صالحة. سجّل الدخول مجددًا."
        } else {
          "انتهت الجلسة، وتعذر مسح بياناتها محليًا. سجّل الدخول مجددًا."
        },
        infoMessage = null,
        sessionStatus = SessionStatus.EXPIRED,
      )
    }
  }

  fun retrySessionVerification() {
    if (verificationJob?.isActive == true) return
    val token = if (_uiState.value.sessionStatus == SessionStatus.STORAGE_RETRY_REQUIRED) {
      null
    } else {
      sessionManager.peekToken()
    }
    val cachedUser = _uiState.value.currentUser
    verificationJob = viewModelScope.launch {
      _uiState.update {
        it.copy(isInitialized = false, isLoading = true, errorMessage = null, sessionStatus = SessionStatus.VERIFYING)
      }
      val restoredToken = token ?: try {
        val snapshot = sessionManager.initialize()
        if (snapshot.retryableError) {
          _uiState.update {
            it.copy(
              isInitialized = true,
              isLoading = false,
              sessionStatus = SessionStatus.STORAGE_RETRY_REQUIRED,
              errorMessage = "تعذر الوصول الآمن إلى الجلسة المحفوظة. أعد المحاولة عند استقرار الجهاز.",
            )
          }
          return@launch
        }
        snapshot.token
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
        _uiState.update {
          it.copy(
            isInitialized = true,
            isLoading = false,
            sessionStatus = SessionStatus.STORAGE_RETRY_REQUIRED,
            errorMessage = "تعذر الوصول الآمن إلى الجلسة المحفوظة. أعد المحاولة لاحقًا.",
          )
        }
        return@launch
      }
      if (restoredToken == null) {
        _uiState.update {
          it.copy(isInitialized = true, isLoading = false, sessionStatus = SessionStatus.SIGNED_OUT)
        }
      } else {
        verifyPersistedSession(restoredToken, cachedUser)
      }
    }
  }

  fun login(username: String, password: String) {
    val trimmedUsername = username.trim()
    if (trimmedUsername.length < 3 || !trimmedUsername.matches(Regex("^[A-Za-z0-9_-]+$"))) {
      _uiState.update {
        it.copy(errorMessage = "أدخل اسم مستخدم صالحًا (٣ أحرف إنجليزية أو أرقام أو - _ على الأقل).")
      }
      return
    }
    if (password.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال كلمة المرور.") }
      return
    }
    if (_uiState.value.isLoading) return

    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
      when (val result = repository.login(trimmedUsername, password)) {
        is ApiResult.Success -> {
          if (!result.data.user.isActive) {
            sessionManager.clearSession()
            _uiState.update {
              it.copy(
                isLoading = false,
                currentUser = null,
                sessionStatus = SessionStatus.SIGNED_OUT,
                errorMessage = "الحساب غير نشط. يرجى التواصل مع إدارة المركز.",
              )
            }
          } else {
            _uiState.update {
              it.copy(
                isInitialized = true,
                isLoading = false,
                currentUser = result.data.user,
                errorMessage = null,
                sessionStatus = SessionStatus.AUTHENTICATED,
              )
            }
          }
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
        }
      }
    }
  }

  fun updateServerBaseUrl(rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال رابط خادم Laravel الصحيح.") }
      return
    }
    viewModelScope.launch {
      sessionManager.updateBaseUrl(trimmed)
      _uiState.update {
        it.copy(
          infoMessage = "تم حفظ رابط الخادم: ${SessionManager.normalizeBaseUrl(trimmed)}",
          errorMessage = null,
        )
      }
    }
  }

  fun logout() {
    if (_uiState.value.isLoading) return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true) }
      val result = try {
        repository.logout() // Repository clears local session even when the remote call fails.
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (_: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = "تعذر مسح بيانات الجلسة محليًا. حاول تسجيل الخروج مجددًا.",
          )
        }
        return@launch
      }
      when (result) {
        is ApiResult.Success -> _uiState.update {
          it.copy(
            isInitialized = true,
            isLoading = false,
            currentUser = null,
            infoMessage = "تم تسجيل الخروج بنجاح.",
            errorMessage = null,
            sessionStatus = SessionStatus.SIGNED_OUT,
          )
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(
            isInitialized = true,
            isLoading = false,
            currentUser = null,
            infoMessage = "تم تسجيل الخروج من هذا الجهاز.",
            errorMessage = "تعذر إنهاء الجلسة على الخادم: ${result.message}",
            sessionStatus = SessionStatus.SIGNED_OUT,
          )
        }
      }
    }
  }

  fun clearMessages() {
    _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
  }

  class Factory(
    private val repository: RattilRepository,
    private val sessionManager: SessionStore,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      AuthViewModel(repository, sessionManager) as T
  }
}
