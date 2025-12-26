package com.example.postgradofen.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.domain.model.User
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    init {
        checkLoginStatus()
    }
    
    private fun checkLoginStatus() {
        viewModelScope.launch {
            authRepository.isLoggedIn().collect { isLoggedIn ->
                _authState.update { it.copy(isLoggedIn = isLoggedIn) }
                if (isLoggedIn) {
                    fetchUser()
                }
            }
        }
    }
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, error = null) }
            
            when (val result = authRepository.login(email, password)) {
                is Result.Success -> {
                    _authState.update { 
                        it.copy(
                            isLoading = false,
                            user = result.data,
                            isLoggedIn = true,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _authState.update { 
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _authState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true) }
            
            when (authRepository.logout()) {
                is Result.Success -> {
                    _authState.update { 
                        AuthState(isLoggedIn = false)
                    }
                }
                is Result.Error -> {
                    // Clear session anyway
                    _authState.update { 
                        AuthState(isLoggedIn = false)
                    }
                }
                is Result.Loading -> {
                    _authState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
    
    private fun fetchUser() {
        viewModelScope.launch {
            when (val result = authRepository.getUser()) {
                is Result.Success -> {
                    _authState.update { 
                        it.copy(user = result.data)
                    }
                }
                is Result.Error -> {
                    // Token might be invalid, logout
                    authRepository.clearSession()
                    _authState.update { AuthState(isLoggedIn = false) }
                }
                is Result.Loading -> {}
            }
        }
    }
    
    fun clearError() {
        _authState.update { it.copy(error = null) }
    }
}

