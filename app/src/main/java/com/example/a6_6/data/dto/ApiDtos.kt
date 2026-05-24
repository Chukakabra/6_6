package com.example.a6_6.data.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@InternalSerializationApi @Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@InternalSerializationApi @Serializable
data class LoginResponse(
    val token: String
)

@Serializable
data class LaureateResponse(
    val id: Int,
    val fullName: String,
    val motivation: String,
    val country: String,
    val portraitUrl: String?
)

@InternalSerializationApi @Serializable
data class ErrorResponse(
    val error: String
)