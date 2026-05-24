package com.example.a6_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a6_6.data.datastore.TokenDataStore
import com.example.a6_6.presentation.NobelViewModel
import com.example.a6_6.presentation.detail.LaureateDetailScreen
import com.example.a6_6.presentation.list.LaureateListScreen
import com.example.a6_6.presentation.login.LoginScreen
import com.example.a6_6.presentation.login.LoginState

class MainActivity : ComponentActivity() {

    private lateinit var tokenDataStore: TokenDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tokenDataStore = TokenDataStore(this)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NobelApp(tokenDataStore)
                }
            }
        }
    }
}

@Composable
fun NobelApp(tokenDataStore: TokenDataStore) {
    val navController = rememberNavController()
    val viewModel: NobelViewModel = viewModel(
        factory = NobelViewModelFactory(tokenDataStore)
    )

    var isLoggedIn by remember { mutableStateOf(false) }
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        isLoggedIn = loginState is LoginState.Success
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "list" else "login"
    ) {
        composable("login") {
            LoginScreen(navController, viewModel)
        }
        composable("list") {
            LaureateListScreen(navController, viewModel)
        }
        composable(
            "detail/{laureateId}",
            arguments = listOf(navArgument("laureateId") { type = NavType.StringType })
        ) { backStackEntry ->
            val laureateId = backStackEntry.arguments?.getString("laureateId") ?: return@composable
            LaureateDetailScreen(laureateId, navController, viewModel)
        }
    }
}