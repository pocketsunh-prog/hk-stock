package com.hkstock.app.data.repository

import com.hkstock.app.data.db.UserDao
import com.hkstock.app.data.model.User
import java.security.MessageDigest

class UserRepository(private val userDao: UserDao) {

    suspend fun register(email: String, password: String, displayName: String): Result<User> {
        return try {
            if (email.isBlank() || password.isBlank() || displayName.isBlank()) {
                return Result.failure(IllegalArgumentException("All fields are required"))
            }
            if (password.length < 6) {
                return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
            }
            val existing = userDao.findByEmail(email)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Email already registered"))
            }
            val user = User(
                email = email,
                passwordHash = hashPassword(password),
                displayName = displayName
            )
            val id = userDao.insert(user)
            Result.success(user.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val user = userDao.authenticate(email, hashPassword(password))
            if (user != null) {
                userDao.updateLastLogin(user.id)
                Result.success(user)
            } else {
                Result.failure(IllegalArgumentException("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(id: Long): User? = userDao.findById(id)

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
