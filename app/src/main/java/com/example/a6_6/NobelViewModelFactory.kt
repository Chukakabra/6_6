package com.example.a6_6

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.a6_6.data.datastore.TokenDataStore
import com.example.a6_6.presentation.NobelViewModel

class NobelViewModelFactory(
    private val tokenDataStore: TokenDataStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NobelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NobelViewModel(tokenDataStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}