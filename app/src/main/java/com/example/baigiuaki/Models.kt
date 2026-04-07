package com.example.baigiuaki

data class UserAccount(
    val id: String = "",
    val username: String = "",
    val password: String = "",
    val role: String = "user",
    val imageUrl: String = ""
)