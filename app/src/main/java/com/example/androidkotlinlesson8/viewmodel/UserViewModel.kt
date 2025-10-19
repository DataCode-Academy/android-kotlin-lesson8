package com.example.androidkotlinlesson8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidkotlinlesson8.data.UiState
import com.example.androidkotlinlesson8.data.User
import com.example.androidkotlinlesson8.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    // MutableStateFlow - can be modified internally
    private val _usersState = MutableStateFlow<UiState<List<User>>>(UiState.Idle)
    // StateFlow - read-only for external observers
    val usersState: StateFlow<UiState<List<User>>> = _usersState.asStateFlow()

    private val _selectedUserState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val selectedUserState: StateFlow<UiState<User>> = _selectedUserState.asStateFlow()

    private val _streamingUsers = MutableStateFlow<List<User>>(emptyList())
    val streamingUsers: StateFlow<List<User>> = _streamingUsers.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<User>>>(UiState.Idle)
    val searchResults: StateFlow<UiState<List<User>>> = _searchResults.asStateFlow()

    // Load all users
    fun loadUsers() {
        viewModelScope.launch {
            _usersState.value = UiState.Loading
            try {
                val users = repository.getUsers()
                _usersState.value = UiState.Success(users)
            } catch (e: Exception) {
                _usersState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    // Load user by ID
    fun loadUserById(id: Int) {
        viewModelScope.launch {
            _selectedUserState.value = UiState.Loading
            try {
                val user = repository.getUserById(id)
                if (user != null) {
                    _selectedUserState.value = UiState.Success(user)
                } else {
                    _selectedUserState.value = UiState.Error("User not found")
                }
            } catch (e: Exception) {
                _selectedUserState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    // Stream users using Flow
    fun streamUsers() {
        viewModelScope.launch {
            _streamingUsers.value = emptyList()
            repository.getUsersFlow().collect { user ->
                _streamingUsers.value = _streamingUsers.value + user
            }
        }
    }

    // Search users
    fun searchUsers(query: String) {
        if (query.isBlank()) {
            _searchResults.value = UiState.Idle
            return
        }

        viewModelScope.launch {
            _searchResults.value = UiState.Loading
            try {
                val results = repository.searchUsers(query)
                _searchResults.value = UiState.Success(results)
            } catch (e: Exception) {
                _searchResults.value = UiState.Error(e.message ?: "Search failed")
            }
        }
    }

    // Reset selected user
    fun resetSelectedUser() {
        _selectedUserState.value = UiState.Idle
    }

    // Clear search
    fun clearSearch() {
        _searchResults.value = UiState.Idle
    }
}

