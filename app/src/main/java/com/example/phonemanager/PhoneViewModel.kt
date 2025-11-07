package com.example.phonemanager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phonemanager.data.Phone
import com.example.phonemanager.data.PhoneItem
import com.example.phonemanager.data.PhoneRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PhoneViewModel(
    private val repo: PhoneRepo = PhoneRepo()
) : ViewModel() {
    // Danh sách tài khoản với username, password, và role
    private val accounts = mapOf(
        "admin" to Pair("123456", "admin"),      // admin / 123456 -> Quản trị viên
        "user" to Pair("123456", "user"),        // user / 123456 -> Nhân viên
        "nhanvien" to Pair("123456", "user"),    // nhanvien / 123456 -> Nhân viên
        "manager" to Pair("123456", "admin")     // manager / 123456 -> Quản trị viên
    )

    private val _loggedIn = MutableStateFlow(false)
    val loggedIn: StateFlow<Boolean> = _loggedIn

    private val _currentRole = MutableStateFlow<String?>(null)
    val currentRole: StateFlow<String?> = _currentRole

    private val _currentUsername = MutableStateFlow<String?>(null)
    val currentUsername: StateFlow<String?> = _currentUsername

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    fun login(username: String, password: String) {
        _loginError.value = null

        // Tìm tài khoản trong danh sách
        val account = accounts[username]

        if (account != null && account.first == password) {
            // Đăng nhập thành công
            _loggedIn.value = true
            _currentRole.value = account.second // Tự động gán role từ tài khoản
            _currentUsername.value = username
            _loginError.value = null
            // khi login thành công thì tải danh sách
            loadPhones()
        } else {
            // Đăng nhập thất bại
            _loggedIn.value = false
            _currentRole.value = null
            _currentUsername.value = null
            _loginError.value = "Sai tài khoản hoặc mật khẩu"
        }
    }

    fun logout() {
        _loggedIn.value = false
        _currentRole.value = null
        _currentUsername.value = null
        _loginError.value = null
        _phones.value = emptyList()
    }

    // Kiểm tra quyền admin
    fun isAdmin(): Boolean = _currentRole.value == "admin"

    // Kiểm tra quyền user
    fun isUser(): Boolean = _currentRole.value == "user"

    private val _phones = MutableStateFlow<List<PhoneItem>>(emptyList())
    val phones: StateFlow<List<PhoneItem>> = _phones

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadPhones() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _phones.value = repo.getPhones()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun addPhone(name: String, category: String, price: String, image: String?) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                repo.addPhone(Phone(name, category, price, image))
                loadPhones()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun updatePhone(
        docId: String,
        name: String?,
        category: String?,
        price: String?,
        image: String?
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                repo.updatePhone(docId, name, category, price, image)
                loadPhones()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun deletePhone(docId: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                repo.deletePhone(docId)
                loadPhones()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}
