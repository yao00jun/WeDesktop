package com.feng.wedesktop.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.feng.wedesktop.model.User
import com.feng.wedesktop.model.UserForm
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.model.UserStatus
import com.feng.wedesktop.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 用户管理 ViewModel
 */
class UserManagementViewModel {

    private val _users = mutableStateListOf<User>()

    var searchKeyword by mutableStateOf("")
        private set

    var showDialog by mutableStateOf(false)
        private set

    var userForm by mutableStateOf(UserForm())
        private set

    var isLoading by mutableStateOf(false)
        private set

    private var isEditMode = false

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        loadUsers()
    }

    fun loadUsers() {
        scope.launch {
            isLoading = true
            val users = UserRepository.getAllUsers()
            withContext(Dispatchers.Main) {
                _users.clear()
                _users.addAll(users)
                isLoading = false
            }
        }
    }

    fun getFilteredUsers(): List<User> {
        if (searchKeyword.isBlank()) return _users.toList()
        return _users.filter { user ->
            user.name.contains(searchKeyword, ignoreCase = true) ||
                user.email.contains(searchKeyword, ignoreCase = true) ||
                user.phone.contains(searchKeyword, ignoreCase = true)
        }
    }

    fun updateSearchKeyword(keyword: String) {
        searchKeyword = keyword
    }

    fun searchUsers(keyword: String) = updateSearchKeyword(keyword)

    fun openAddDialog() {
        isEditMode = false
        userForm = UserForm()
        showDialog = true
    }

    fun openAddUserDialog() = openAddDialog()

    fun openEditDialog(user: User) {
        isEditMode = true
        userForm = UserForm(
            id = user.id,
            name = user.name,
            email = user.email,
            phone = user.phone,
            role = user.role,
            status = user.status
        )
        showDialog = true
    }

    fun openEditUserDialog(user: User) = openEditDialog(user)

    fun closeDialog() {
        showDialog = false
        userForm = UserForm()
    }

    fun saveUser(): Boolean {
        if (!userForm.isValid()) return false
        scope.launch {
            if (isEditMode && userForm.id != null) {
                UserRepository.updateUser(userForm)
            } else {
                UserRepository.createUser(userForm)
            }
            val users = UserRepository.getAllUsers()
            withContext(Dispatchers.Main) {
                _users.clear()
                _users.addAll(users)
            }
        }
        closeDialog()
        return true
    }

    fun deleteUser(user: User) {
        scope.launch {
            UserRepository.deleteUser(user.id)
            withContext(Dispatchers.Main) {
                _users.remove(user)
            }
        }
    }

    fun updateForm(form: UserForm) {
        userForm = form
    }

    fun getUserStatistics(): UserStatistics {
        return UserStatistics(
            totalUsers = _users.size,
            activeUsers = _users.count { it.status == UserStatus.ACTIVE },
            inactiveUsers = _users.count { it.status == UserStatus.INACTIVE },
            pendingUsers = _users.count { it.status == UserStatus.PENDING },
            adminUsers = _users.count { it.role == UserRole.ADMIN },
            managerUsers = _users.count { it.role == UserRole.MANAGER },
            normalUsers = _users.count { it.role == UserRole.USER }
        )
    }
}

data class UserStatistics(
    val totalUsers: Int,
    val activeUsers: Int,
    val inactiveUsers: Int,
    val pendingUsers: Int,
    val adminUsers: Int,
    val managerUsers: Int,
    val normalUsers: Int
)
