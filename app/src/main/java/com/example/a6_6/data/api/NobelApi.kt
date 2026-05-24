package com.example.a6_6.data.api

import com.example.a6_6.data.dto.LaureateResponse
import com.example.a6_6.data.dto.LoginRequest
import com.example.a6_6.data.dto.LoginResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json

class NobelApi(private val baseUrl: String) {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("🌐 Ktor: $message")
                }
            }
            level = LogLevel.ALL
        }
    }

    private val authClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("🌐 Ktor Auth: $message")
                }
            }
            level = LogLevel.ALL
        }
        install(Auth) {
            bearer {
                loadTokens {
                    BearerTokens(token ?: "", "")
                }
            }
        }
    }

    private var token: String? = null

    fun setToken(newToken: String) {
        token = newToken
    }

    @OptIn(InternalSerializationApi::class)
    suspend fun login(username: String, password: String): String {
        val response = client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(username, password))
        }
        val loginResponse = response.body<LoginResponse>()
        token = loginResponse.token
        return loginResponse.token
    }

    suspend fun getLaureates(year: String, category: String): List<LaureateResponse> {
        val url = "$baseUrl/prizes/$year/${category.lowercase()}/laureates"
        println("📡 Запрос: $url")

        return try {
            val response = authClient.get(url) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $token")
                }
            }

            if (response.status.value == 200) {
                response.body()
            } else {
                println("⚠️ Статус ${response.status}")
                emptyList()
            }
        } catch (e: Exception) {
            println("❌ Ошибка: ${e.message}")
            emptyList()
        }
    }
}