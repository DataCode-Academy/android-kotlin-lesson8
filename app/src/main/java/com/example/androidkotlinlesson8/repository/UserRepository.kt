package com.example.androidkotlinlesson8.repository

import com.example.androidkotlinlesson8.data.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepository {

    // Mock data
    private val mockUsers = listOf(
        User(1, "Alice Johnson", "alice@example.com", 28),
        User(2, "Bob Smith", "bob@example.com", 35),
        User(3, "Charlie Brown", "charlie@example.com", 42),
        User(4, "Diana Prince", "diana@example.com", 30),
        User(5, "Eve Wilson", "eve@example.com", 25)
    )

    // Simulates fetching users from API with delay
    suspend fun getUsers(): List<User> {
        delay(2000) // Simulate network delay
        return mockUsers
    }

    // Simulates fetching a single user by ID
    suspend fun getUserById(id: Int): User? {
        delay(1500) // Simulate network delay
        return mockUsers.find { it.id == id }
    }

    // Flow that emits users one by one (streaming data)
    fun getUsersFlow(): Flow<User> = flow {
        mockUsers.forEach { user ->
            delay(500) // Simulate streaming delay
            emit(user)
        }
    }

    // Simulates adding a new user
    suspend fun addUser(user: User): Boolean {
        delay(1000) // Simulate network delay
        // In real app, this would save to database/API
        return true
    }

    // Simulates search with delay
    suspend fun searchUsers(query: String): List<User> {
        delay(800) // Simulate network delay
        return mockUsers.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true)
        }
    }
}

