package com.example.waldo_kids.Models

data class EnrollmentParent(
    val id: Number,
    val id_Parent: String,
    val id_kid: String,
    val familyName: String,
    val givenName: String,
    val photo: String,
    val phone: String,
    val role: String,
    val email: String,
    val isActive: String,
)
