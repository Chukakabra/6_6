package com.example.a6_6.domain.usecase

import com.example.a6_6.domain.repository.NobelRepository

class LoginUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(username: String, password: String): String {
        return repository.login(username, password)
    }
}