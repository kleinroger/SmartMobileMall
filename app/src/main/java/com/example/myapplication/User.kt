package com.example.myapplication

data class User(
    val id: String,
    val username: String,
    val password: String,
    val email: String = "",
    val phone: String = "",
    val isAdmin: Boolean = false,
    val createTime: Long = System.currentTimeMillis()
)
