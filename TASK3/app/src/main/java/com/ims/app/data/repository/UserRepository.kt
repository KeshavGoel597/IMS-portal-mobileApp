package com.ims.app.data.repository

import com.ims.app.data.db.UserDao
import com.ims.app.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    suspend fun login(email: String, password: String, role: String): User? {
        return userDao.login(email, password, role)
    }

    suspend fun register(user: User): Long {
        return userDao.insert(user)
    }

    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }
}
