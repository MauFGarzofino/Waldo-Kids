package com.example.waldo_kids.DTO

data class ConnectionStatusDto(
    val userId: String,
    val isConnected: Boolean,
    val lastChecked: String
)
