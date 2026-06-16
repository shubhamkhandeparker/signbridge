package com.shubham.signbridge.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onSignToSpeech: () -> Unit,
    onSpeechToSign: () -> Unit,
    onCollectData: () -> Unit,
    onConversation: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SignBridge",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Translate sign language & speech",
            fontSize = 16.sp
        )
        Spacer(Modifier.height(48.dp))

        Button(
            onClick = onSignToSpeech,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Sign → Speech", fontSize = 18.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSpeechToSign,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Speech → Sign", fontSize = 18.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onConversation,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("💬 Conversation", fontSize = 18.sp)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onCollectData,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("🛠️ Collect Training Data", fontSize = 16.sp)
        }
    }
}