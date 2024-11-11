package com.example.waldo_kids.Models

data class Kid(
    val id: String,
    val familyName: String,
    val givenName: String,
    val photo: String,
    val phone: String,
    val email: String,
    val role: String,
    val token: String? = null
)
