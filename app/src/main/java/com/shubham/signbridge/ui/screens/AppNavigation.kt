package com.shubham.signbridge.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home", modifier = modifier) {
        composable("home") {
            HomeScreen(
                onSignToSpeech = { nav.navigate("signToSpeech") },
                onSpeechToSign = { nav.navigate("speechToSign") },
                onCollectData = { nav.navigate("dataCollector") }
            )
        }
        composable("signToSpeech") {
            SignToSpeechScreen()
        }
        composable("speechToSign") {
            SpeechToSignScreen()
        }
        composable("dataCollector") {
            DataCollectorScreen()
        }
    }
}