package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object UserManager {
    private const val PREFS_NAME = "UserPrefs"
    private const val KEY_USERS = "users"
    private const val KEY_CURRENT_USER = "currentUser"
    
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    
    fun init(context: Context, clearData: Boolean = false) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (clearData) {
            clearAllUsers()
        }
        initAdminUser()
    }
    
    private fun clearAllUsers() {
        sharedPreferences.edit().clear().apply()
    }
    
    private fun initAdminUser() {
        val users = getUsers()
        val adminExists = users.any { it.username == "admin" }
        if (!adminExists) {
            val adminUser = User(
                id = "admin_001",
                username = "admin",
                password = "admin",
                email = "admin@example.com",
                phone = "13800138000",
                isAdmin = true
            )
            addUser(adminUser)
            
            // 添加测试用户
            val testUser1 = User(
                id = "user_001",
                username = "test",
                password = "123456",
                email = "test@example.com",
                phone = "13900139000",
                isAdmin = false
            )
            addUser(testUser1)
            
            val testUser2 = User(
                id = "user_002",
                username = "zhangsan",
                password = "123456",
                email = "zhangsan@example.com",
                phone = "13700137000",
                isAdmin = false
            )
            addUser(testUser2)
        }
    }
    
    fun getUsers(): MutableList<User> {
        val usersJson = sharedPreferences.getString(KEY_USERS, null)
        return if (usersJson != null) {
            val type = object : TypeToken<MutableList<User>>() {}.type
            gson.fromJson(usersJson, type)
        } else {
            mutableListOf()
        }
    }
    
    fun saveUsers(users: List<User>) {
        val usersJson = gson.toJson(users)
        sharedPreferences.edit().putString(KEY_USERS, usersJson).apply()
    }
    
    fun addUser(user: User) {
        val users = getUsers()
        users.add(user)
        saveUsers(users)
    }
    
    fun updateUser(updatedUser: User) {
        val users = getUsers()
        val index = users.indexOfFirst { it.id == updatedUser.id }
        if (index != -1) {
            users[index] = updatedUser
            saveUsers(users)
        }
    }
    
    fun deleteUser(userId: String) {
        val users = getUsers()
        users.removeAll { it.id == userId }
        saveUsers(users)
    }
    
    fun getUserByUsername(username: String): User? {
        return getUsers().find { it.username == username }
    }
    
    fun getUserByPhone(phone: String): User? {
        return getUsers().find { it.phone == phone }
    }
    
    fun getUserById(userId: String): User? {
        return getUsers().find { it.id == userId }
    }
    
    fun loginByUsername(username: String, password: String): User? {
        val user = getUserByUsername(username)
        return if (user != null && user.password == password) {
            setCurrentUser(user)
            user
        } else {
            null
        }
    }
    
    fun loginByPhone(phone: String, password: String): User? {
        val user = getUserByPhone(phone)
        return if (user != null && user.password == password) {
            setCurrentUser(user)
            user
        } else {
            null
        }
    }
    
    fun loginByPhoneCode(phone: String): User? {
        val user = getUserByPhone(phone)
        return if (user != null) {
            setCurrentUser(user)
            user
        } else {
            null
        }
    }
    
    fun setCurrentUser(user: User) {
        val userJson = gson.toJson(user)
        sharedPreferences.edit().putString(KEY_CURRENT_USER, userJson).apply()
    }
    
    fun getCurrentUser(): User? {
        val userJson = sharedPreferences.getString(KEY_CURRENT_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, User::class.java)
        } else {
            null
        }
    }
    
    fun logout() {
        sharedPreferences.edit().remove(KEY_CURRENT_USER).apply()
    }
}
