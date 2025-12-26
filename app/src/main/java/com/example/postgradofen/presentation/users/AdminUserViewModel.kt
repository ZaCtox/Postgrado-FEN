package com.example.postgradofen.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postgradofen.data.repository.UserRepository
import com.example.postgradofen.domain.model.User
import com.example.postgradofen.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminUserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userState = MutableStateFlow(AdminUserState())
    val userState: StateFlow<AdminUserState> = _userState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers(search: String? = null, rol: String? = null) {
        viewModelScope.launch {
            _userState.update { it.copy(isLoading = true, error = null) }

            when (val result = userRepository.getUsers(search, rol)) {
                is Result.Success -> {
                    _userState.update {
                        it.copy(
                            isLoading = false,
                            users = result.data,
                            allUsers = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _userState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {
                    _userState.update { it.copy(isLoading = true) }
                }
            }
        }
    }


    fun createUser(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        rol: String,
        avatarColor: String?
    ) {
        viewModelScope.launch {
            _userState.update { it.copy(isCreating = true, error = null) }

            when (val result = userRepository.createUser(
                name, email, password, passwordConfirmation, rol, avatarColor
            )) {
                is Result.Success -> {
                    _userState.update { it.copy(isCreating = false) }
                    loadUsers()
                }
                is Result.Error -> {
                    _userState.update {
                        it.copy(
                            isCreating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun updateUser(
        id: Int,
        name: String?,
        email: String?,
        password: String?,
        passwordConfirmation: String?,
        rol: String?,
        avatarColor: String?
    ) {
        viewModelScope.launch {
            _userState.update { it.copy(isUpdating = true, error = null) }

            when (val result = userRepository.updateUser(
                id, name, email, password, passwordConfirmation, rol, avatarColor
            )) {
                is Result.Success -> {
                    _userState.update { it.copy(isUpdating = false) }
                    loadUsers()
                }
                is Result.Error -> {
                    _userState.update {
                        it.copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _userState.update { it.copy(isDeleting = true, error = null) }

            when (val result = userRepository.deleteUser(id)) {
                is Result.Success -> {
                    _userState.update { it.copy(isDeleting = false) }
                    loadUsers()
                }
                is Result.Error -> {
                    _userState.update {
                        it.copy(
                            isDeleting = false,
                            error = result.message
                        )
                    }
                }
                is Result.Loading -> {}
            }
        }
    }

    fun setSearchQuery(query: String) {
        _userState.update { currentState ->
            val filteredUsers = currentState.allUsers.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true) ||
                it.rol.contains(query, ignoreCase = true)
            }
            currentState.copy(searchQuery = query, users = filteredUsers)
        }
    }

    fun setRolFilter(rol: String?) {
        _userState.update { it.copy(selectedRol = rol) }
        loadUsers(rol = rol)
    }

    fun refresh() {
        loadUsers()
    }

    fun clearError() {
        _userState.update { it.copy(error = null) }
    }
}

data class AdminUserState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val users: List<User> = emptyList(),
    val allUsers: List<User> = emptyList(), // Para filtros locales
    val searchQuery: String = "",
    val selectedRol: String? = null,
    val error: String? = null
)
