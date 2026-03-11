package com.app.testandroid.data

interface UserDao {
    fun insertUsers(users: List<User>)
}