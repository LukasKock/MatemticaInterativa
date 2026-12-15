package com.lk.matemticainterativa.data.repository


import com.lk.matemticainterativa.data.local.User
import com.lk.matemticainterativa.data.local.UserDao


class UserRepository(
    private val userDao: UserDao,
) {
    suspend fun insert(user: User) {
        userDao.insertUser(user)
    }
}