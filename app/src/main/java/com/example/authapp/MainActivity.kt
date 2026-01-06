package com.example.authapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.authapp.ui.screen.LoginScreen
import com.example.authapp.ui.screen.OtpScreen
import com.example.authapp.ui.screen.RegisterScreen
//import com.example.authapp.ui.theme.AuthAppTheme // Pastikan nama theme sesuai project kamu
import com.example.authapp.ui.viewmodel.AuthViewModel
import com.example.authapp.ui.viewmodel.AuthViewModelFactory
import androidx.compose.ui.platform.LocalContext
import com.example.authapp.ui.theme.AuthAppTheme
import com.example.authapp.ui.screen.HomeScreen // Import ini
import com.example.authapp.ui.viewmodel.AuthState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AuthAppTheme {
                // 1. Setup NavController
                val navController = rememberNavController()

                // 2. Setup ViewModel dengan Factory
                val context = LocalContext.current
                val viewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(context)
                )

                // 3. Setup NavHost (Routing)
                NavHost(navController = navController, startDestination = "login") {

                    // 1. UPDATE Route Login (Supaya pindah ke Home kalau sukses)
                    composable("login") {
                        LoginScreen(navController, viewModel)

                        // Cek logic navigasi di LoginScreen.kt atau pantau state disini
                        val authState by viewModel.authState.collectAsState()
                        LaunchedEffect(authState) {
                            if (authState is AuthState.Success && (authState as AuthState.Success).message.contains("Login Berhasil")) {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        }
                    }

                    // Route Register
                    composable("register") {
                        RegisterScreen(navController, viewModel)
                    }

                    // Route OTP (Menerima parameter email)
                    composable(
                        route = "otp/{email}",
                        arguments = listOf(navArgument("email") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val email = backStackEntry.arguments?.getString("email") ?: ""
                        OtpScreen(navController, viewModel, email)
                    }

                    composable("home") {
                        HomeScreen(navController, viewModel)
                    }
                }
            }
        }
    }
}
