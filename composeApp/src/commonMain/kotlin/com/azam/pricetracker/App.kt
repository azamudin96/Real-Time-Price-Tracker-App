package com.azam.pricetracker

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.azam.pricetracker.navigation.NavigationRoot

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme()

@Composable
fun App() {
    val navController = rememberNavController()

    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
    ) {
        NavigationRoot(navController = navController)
    }
}
