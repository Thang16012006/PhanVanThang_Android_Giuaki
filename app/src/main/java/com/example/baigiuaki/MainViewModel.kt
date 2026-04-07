package com.example.baigiuaki

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val repo = UserRepository()

    private val _users = MutableStateFlow<List<UserAccount>>(emptyList())
    val users: StateFlow<List<UserAccount>> = _users

    // Quản lý trạng thái người dùng đang đăng nhập
    private val _currentUser = mutableStateOf<UserAccount?>(null)
    val currentUser: State<UserAccount?> = _currentUser

    init {
        // Tự động cập nhật danh sách người dùng mỗi khi Database có thay đổi
        viewModelScope.launch {
            repo.getUsers().collect { list: List<UserAccount> ->
                _users.value = list
            }
        }
    }

    // Logic Đăng nhập
    fun login(user: String, pass: String, onResult: (Boolean) -> Unit) {
        val found = _users.value.find { it.username == user && it.password == pass }
        if (found != null) {
            _currentUser.value = found
            onResult(true)
        } else {
            onResult(false)
        }
    }

    // Chức năng Xóa
    fun deleteUser(userId: String) {
        if (userId.isNotEmpty()) {
            repo.deleteUser(userId)
        }
    }

    // Chức năng Thêm (Đã đưa vào trong class)
    fun addUser(user: UserAccount) {
        repo.addUser(user)
    }

    // Chức năng Sửa (Đã đưa vào trong class)
    fun updateUser(user: UserAccount) {
        repo.updateUser(user)
    }

    // Đăng xuất
    fun logout() {
        _currentUser.value = null
    }
}