package com.impuls.solar_invertor_kmp.ui.screens.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.impuls.solar_invertor_kmp.data.remote.dto.InverterConfigDto
import com.impuls.solar_invertor_kmp.data.remote.dto.SyncUserInvertersRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserCreateRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserDto
import com.impuls.solar_invertor_kmp.data.remote.dto.UserEditRequest
import com.impuls.solar_invertor_kmp.data.remote.dto.UserInvertorDto
import com.impuls.solar_invertor_kmp.domain.repository.InverterManagementRepository
import com.impuls.solar_invertor_kmp.domain.repository.TokenRepository
import com.impuls.solar_invertor_kmp.domain.repository.UserRepository
import com.impuls.solar_invertor_kmp.domain.utils.Result
import com.impuls.solar_invertor_kmp.domain.utils.decodeJwt
import com.impuls.solar_invertor_kmp.ui.uikit.UiText
import com.impuls.solar_invertor_kmp.ui.uikit.asUiText
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsersUiState(
    val isLoading: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val allInverters: List<InverterConfigDto> = emptyList(),
    val userInverters: List<UserInvertorDto> = emptyList(),
    val isAddDialogOpen: Boolean = false,
    val userToEdit: UserDto? = null,
    val userToManageInverters: UserDto? = null,
    val selectedUserInverterIds: Set<String> = emptySet(),
    val userToDelete: UserDto? = null,
    val currentUserId: String? = null,
    val currentUsername: String? = null,
    val currentUserEmail: String? = null,
) {
    fun isCurrentUser(user: UserDto): Boolean {
        if (!currentUserId.isNullOrBlank() && user.id == currentUserId) return true
        if (!currentUsername.isNullOrBlank() && user.username.equals(currentUsername, ignoreCase = true)) return true
        if (!currentUserEmail.isNullOrBlank() && user.email.equals(currentUserEmail, ignoreCase = true)) return true
        return false
    }
}

sealed interface UsersUiEvent {
    data class ShowError(val uiText: UiText) : UsersUiEvent
    data class ShowMessage(val message: String) : UsersUiEvent
}

sealed interface UsersUiAction {
    data object OnRefresh : UsersUiAction
    data class ToggleAddDialog(val isOpen: Boolean) : UsersUiAction
    data class SubmitCreateUser(
        val username: String,
        val email: String,
        val password: String,
        val role: String,
        val isDisabled: Boolean
    ) : UsersUiAction
    data class OpenEditDialog(val user: UserDto?) : UsersUiAction
    data class SubmitUpdateUser(
        val id: String,
        val username: String?,
        val email: String?,
        val password: String?,
        val role: String?,
        val isDisabled: Boolean?
    ) : UsersUiAction
    data class OpenInvertersDialog(val user: UserDto?) : UsersUiAction
    data class ToggleUserInverterSelection(val deviceId: String) : UsersUiAction
    data class SubmitSyncUserInverters(val userId: String, val inverterIds: List<String>) : UsersUiAction
    data class OpenDeleteConfirmation(val user: UserDto?) : UsersUiAction
    data class ConfirmDeleteUser(val id: String) : UsersUiAction
}

class UsersViewModel(
    private val userRepository: UserRepository,
    private val inverterManagementRepository: InverterManagementRepository,
    private val tokenRepository: TokenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersUiState())
    val uiState = _uiState
        .onStart {
            checkCurrentUser()
            loadUsers()
            loadInverters()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UsersUiState()
        )

    private val _eventFlow = MutableSharedFlow<UsersUiEvent>()
    val eventFlow: SharedFlow<UsersUiEvent> = _eventFlow.asSharedFlow()

    fun onAction(action: UsersUiAction) {
        when (action) {
            UsersUiAction.OnRefresh -> {
                checkCurrentUser()
                loadUsers()
                loadInverters()
            }
            is UsersUiAction.ToggleAddDialog -> {
                _uiState.update { it.copy(isAddDialogOpen = action.isOpen) }
            }
            is UsersUiAction.SubmitCreateUser -> {
                createUser(
                    username = action.username,
                    email = action.email,
                    password = action.password,
                    role = action.role,
                    isDisabled = action.isDisabled
                )
            }
            is UsersUiAction.OpenEditDialog -> {
                _uiState.update { it.copy(userToEdit = action.user) }
            }
            is UsersUiAction.SubmitUpdateUser -> {
                updateUser(
                    id = action.id,
                    username = action.username,
                    email = action.email,
                    password = action.password,
                    role = action.role,
                    isDisabled = action.isDisabled
                )
            }
            is UsersUiAction.OpenInvertersDialog -> {
                val initialSelectedIds = if (action.user != null) {
                    val userInverterIds = _uiState.value.userInverters
                        .filter { it.userId == action.user.id || it.userId == action.user.username }
                        .map { it.invertorId }
                        .toSet()

                    if (userInverterIds.isNotEmpty()) {
                        userInverterIds
                    } else {
                        _uiState.value.allInverters.filter { inverter ->
                            inverter.bindings.any { it.userId == action.user.id }
                        }.map { it.deviceId }.toSet()
                    }
                } else {
                    emptySet()
                }
                _uiState.update {
                    it.copy(
                        userToManageInverters = action.user,
                        selectedUserInverterIds = initialSelectedIds
                    )
                }
            }
            is UsersUiAction.ToggleUserInverterSelection -> {
                _uiState.update { state ->
                    val updatedSet = if (state.selectedUserInverterIds.contains(action.deviceId)) {
                        state.selectedUserInverterIds - action.deviceId
                    } else {
                        state.selectedUserInverterIds + action.deviceId
                    }
                    state.copy(selectedUserInverterIds = updatedSet)
                }
            }
            is UsersUiAction.SubmitSyncUserInverters -> {
                syncUserInverters(action.userId, action.inverterIds)
            }
            is UsersUiAction.OpenDeleteConfirmation -> {
                _uiState.update { it.copy(userToDelete = action.user) }
            }
            is UsersUiAction.ConfirmDeleteUser -> {
                deleteUser(action.id)
            }
        }
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            try {
                val tokenPair = tokenRepository.getCurrentTokenPair()
                val accessToken = tokenPair?.accessToken
                if (!accessToken.isNullOrBlank()) {
                    val jwt = decodeJwt(accessToken)
                    if (jwt != null) {
                        _uiState.update { state ->
                            val updatedState = state.copy(
                                currentUserId = jwt.sub,
                                currentUsername = jwt.username,
                                currentUserEmail = jwt.email
                            )
                            val sortedUsers = sortUsersWithCurrentUserFirst(state.users, updatedState)
                            updatedState.copy(users = sortedUsers)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = userRepository.getUsers()) {
                is Result.Success -> {
                    val sorted = sortUsersWithCurrentUserFirst(res.data, _uiState.value)
                    _uiState.update { it.copy(isLoading = false, users = sorted) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(UsersUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun sortUsersWithCurrentUserFirst(usersList: List<UserDto>, state: UsersUiState): List<UserDto> {
        if (usersList.isEmpty()) return usersList
        return usersList.sortedWith { u1, u2 ->
            val is1Current = state.isCurrentUser(u1)
            val is2Current = state.isCurrentUser(u2)
            when {
                is1Current && !is2Current -> -1
                !is1Current && is2Current -> 1
                else -> 0
            }
        }
    }

    private fun loadInverters() {
        viewModelScope.launch {
            when (val res = inverterManagementRepository.getAllInvertersAll()) {
                is Result.Success -> {
                    _uiState.update { it.copy(allInverters = res.data) }
                }
                is Result.Error -> {}
            }
            when (val res = inverterManagementRepository.getUsersInverters()) {
                is Result.Success -> {
                    _uiState.update { it.copy(userInverters = res.data) }
                }
                is Result.Error -> {}
            }
        }
    }

    private fun createUser(
        username: String,
        email: String,
        password: String,
        role: String,
        isDisabled: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isAddDialogOpen = false) }
            val req = UserCreateRequest(
                username = username,
                email = email,
                password = password,
                role = role,
                isDisabled = isDisabled
            )
            when (val res = userRepository.createUser(req)) {
                is Result.Success -> {
                    _eventFlow.emit(UsersUiEvent.ShowMessage("Пользователь успешно создан"))
                    loadUsers()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(UsersUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun updateUser(
        id: String,
        username: String?,
        email: String?,
        password: String?,
        role: String?,
        isDisabled: Boolean?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, userToEdit = null) }
            val req = UserEditRequest(
                username = username.takeIf { !it.isNullProgrammaticallyEmpty() },
                email = email.takeIf { !it.isNullProgrammaticallyEmpty() },
                password = password.takeIf { !it.isNullProgrammaticallyEmpty() },
                role = role,
                isDisabled = isDisabled
            )

            when (val res = userRepository.updateUser(id, req)) {
                is Result.Success -> {
                    _eventFlow.emit(UsersUiEvent.ShowMessage("Данные пользователя обновлены"))
                    loadUsers()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(UsersUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun syncUserInverters(userId: String, inverterIds: List<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, userToManageInverters = null) }
            val req = SyncUserInvertersRequest(inverterIds)
            when (val res = userRepository.syncUserInverters(userId, req)) {
                is Result.Success -> {
                    _eventFlow.emit(UsersUiEvent.ShowMessage("Привязанные инверторы успешно обновлены"))
                    loadUsers()
                    loadInverters()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(UsersUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun deleteUser(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, userToDelete = null) }
            when (val res = userRepository.deleteUser(id)) {
                is Result.Success -> {
                    _eventFlow.emit(UsersUiEvent.ShowMessage("Пользователь удален"))
                    loadUsers()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _eventFlow.emit(UsersUiEvent.ShowError(res.error.asUiText()))
                }
            }
        }
    }

    private fun String?.isNullProgrammaticallyEmpty(): Boolean {
        return this == null || this.trim().isEmpty()
    }
}
