package com.example.authapp.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.authapp.data.local.UserPreferences
import com.example.authapp.ui.viewmodel.AuthState
import com.example.authapp.ui.viewmodel.AuthViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: AuthViewModel) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    // Kita butuh UserPreferences untuk ambil nama user & email yang sedang login
    val userPreferences = remember { UserPreferences(context) }
    // Ambil token/nama dari DataStore (Flow to State)
    val tokenState = userPreferences.accessToken.collectAsState(initial = null)

    // Kalau token null (artinya logout), paksa balik ke Login
    LaunchedEffect(tokenState.value) {
        if (tokenState.value == null) {
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    // Handle Pesan Sukses/Error (Misal hasil tes OTP)
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            is AuthState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "DASHBOARD", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Selamat Datang!", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Anda berhasil Login.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(32.dp))

        // Tombol Tes Request OTP
        Button(
            onClick = {
                // Hardcode email dulu untuk tes, atau ambil dari logic lain
                // Agar simpel, kita coba kirim ke email user sendiri (anggap kita tau emailnya)
                // Di real app, email disimpan di DataStore juga.
                // Untuk tes sekarang: Ganti string ini dengan emailmu
                viewModel.resendOtp("vevenz13@gmail.com")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text("Tes Kirim OTP ke Email")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol Logout
        OutlinedButton(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}