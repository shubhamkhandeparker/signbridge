package com.shubham.signbridge.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shubham.signbridge.viewmodel.ConversationViewModel

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    // Shared conversation, lives across all screens
    val convoVm: ConversationViewModel = viewModel()

    NavHost(navController = nav, startDestination = "home", modifier = modifier) {
        composable("home") {
            HomeScreen(
                onSignToSpeech = { nav.navigate("signToSpeech") },
                onSpeechToSign = { nav.navigate("speechToSign") },
                onCollectData = { nav.navigate("dataCollector") },
                onConversation = { nav.navigate("conversation") }
            )
        }
        composable("signToSpeech") {
            SignToSpeechScreen(convoVm = convoVm)
        }
        composable("speechToSign") {
            SpeechToSignScreen(convoVm = convoVm)
        }
        composable("dataCollector") {
            DataCollectorScreen()
        }
        composable("conversation") {
            ConversationScreen(vm = convoVm)
        }
    }
}