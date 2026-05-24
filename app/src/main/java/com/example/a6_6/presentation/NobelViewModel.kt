package com.example.a6_6.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a6_6.data.api.NobelApi
import com.example.a6_6.data.datastore.TokenDataStore
import com.example.a6_6.data.repository.NobelRepositoryImpl
import com.example.a6_6.domain.entity.Laureate
import com.example.a6_6.domain.usecase.GetLaureatesUseCase
import com.example.a6_6.domain.usecase.LoginUseCase
import com.example.a6_6.presentation.list.LaureateListState
import com.example.a6_6.presentation.login.LoginState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NobelViewModel(
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val baseUrl = "http://localhost:3000"

    private val api = NobelApi(baseUrl)
    private val repository = NobelRepositoryImpl(api)
    private val loginUseCase = LoginUseCase(repository)
    private val getLaureatesUseCase = GetLaureatesUseCase(repository)

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _state = MutableStateFlow<LaureateListState>(LaureateListState.Loading)
    val state: StateFlow<LaureateListState> = _state.asStateFlow()

    private var currentToken: String? = null
    private var currentYear = "1901"
    private var currentCategory = "physics"

    init {
        checkSavedToken()
    }

    private fun checkSavedToken() {
        viewModelScope.launch {
            tokenDataStore.tokenFlow.collect { token ->
                if (token != null && currentToken == null) {
                    currentToken = token
                    api.setToken(token)
                    loadLaureates()
                }
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val token = loginUseCase(username, password)
                currentToken = token
                tokenDataStore.saveToken(token)
                api.setToken(token)
                _loginState.value = LoginState.Success(token)
                loadLaureates()
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun loadLaureates(year: String = currentYear, category: String = currentCategory) {
        val token = currentToken
        if (token == null) {
            _state.value = LaureateListState.Error("Not authenticated")
            return
        }

        currentYear = year
        currentCategory = category

        viewModelScope.launch {
            _state.value = LaureateListState.Loading
            try {
                val laureates = getLaureatesUseCase(token, year, category)
                if (laureates.isEmpty()) {
                    _state.value = LaureateListState.Empty
                } else {
                    _state.value = LaureateListState.Success(laureates)
                }
            } catch (e: Exception) {
                _state.value = LaureateListState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenDataStore.clearToken()
            currentToken = null
            _loginState.value = LoginState.Idle
        }
    }
}