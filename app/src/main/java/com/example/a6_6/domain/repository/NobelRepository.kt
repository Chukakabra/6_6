package com.example.a6_6.domain.repository

import com.example.a6_6.domain.entity.Laureate

interface NobelRepository {
    suspend fun login(username: String, password: String): String
    suspend fun getLaureates(token: String, year: String, category: String): List<Laureate>
}