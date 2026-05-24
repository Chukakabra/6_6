package com.example.a6_6.data.repository

import com.example.a6_6.data.api.NobelApi
import com.example.a6_6.domain.entity.Laureate
import com.example.a6_6.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val api: NobelApi
) : NobelRepository {

    override suspend fun login(username: String, password: String): String {
        return api.login(username, password)
    }

    override suspend fun getLaureates(token: String, year: String, category: String): List<Laureate> {
        api.setToken(token)
        val laureates = api.getLaureates(year, category)

        return laureates.map { laureateDto ->
            Laureate(
                id = laureateDto.id.toString(),
                year = year,
                category = category,
                categoryFullName = getCategoryFullName(category),
                fullName = laureateDto.fullName,
                motivation = laureateDto.motivation.take(150),
                fullMotivation = laureateDto.motivation,
                country = laureateDto.country,
                portraitUrl = laureateDto.portraitUrl
            )
        }
    }

    private fun getCategoryFullName(category: String): String {
        return when (category.lowercase()) {
            "physics" -> "Physics"
            "chemistry" -> "Chemistry"
            "literature" -> "Literature"
            "peace" -> "Peace"
            "medicine" -> "Physiology or Medicine"
            "economics" -> "Economic Sciences"
            else -> category
        }
    }
}