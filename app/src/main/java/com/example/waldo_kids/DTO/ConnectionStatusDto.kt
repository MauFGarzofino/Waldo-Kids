package com.example.waldo_kids.DTO

data class ConnectionStatusDto(
    val userId: String,
    val connectionStatus: String,
    val lastChecked: String
)
