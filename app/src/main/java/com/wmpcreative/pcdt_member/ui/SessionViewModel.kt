package com.wmpcreative.pcdt_member.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wmpcreative.pcdt_member.data.api.UserDto
import com.wmpcreative.pcdt_member.data.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SessionState(
    val loading: Boolean = true,
    val user: UserDto? = null,
    val error: String? = null,
)

class SessionViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        restore()
    }

    fun restore() {
        viewModelScope.launch {
            _state.value = SessionState(loading = true)
            try {
                if (authRepository.hasSession()) {
                    val user = authRepository.me()
                    _state.value = SessionState(loading = false, user = user)
                } else {
                    _state.value = SessionState(loading = false)
                }
            } catch (e: Exception) {
                authRepository.clearSession()
                _state.value = SessionState(loading = false, error = e.message)
            }
        }
    }

    fun setUser(user: UserDto?) {
        _state.value = SessionState(loading = false, user = user)
    }

    fun refreshUser() {
        viewModelScope.launch {
            try {
                val user = authRepository.me()
                _state.value = _state.value.copy(user = user, error = null)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _state.value = SessionState(loading = false)
            onDone()
        }
    }

    companion object {
        fun factory(authRepository: AuthRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SessionViewModel(authRepository) as T
            }
        }
    }
}
