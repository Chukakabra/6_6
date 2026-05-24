package com.example.a6_6.domain.usecase

import com.example.a6_6.domain.entity.Laureate
import com.example.a6_6.domain.repository.NobelRepository

class GetLaureatesUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(token: String, year: String, category: String): List<Laureate> {
        return repository.getLaureates(token, year, category)
    }
}