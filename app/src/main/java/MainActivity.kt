package com.example.cacaotesouro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cacaotesouro.navigation.AppNavigation
import com.example.cacaotesouro.ui.theme.CacaAoTesouroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CacaAoTesouroTheme {
                // AppNavigation é o ponto central que define todas as rotas do app.
                // O NavController e o NavHost vivem aqui.
                AppNavigation()
            }
        }
    }
}
