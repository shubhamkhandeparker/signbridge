package com.shubham.signbridge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shubham.signbridge.ml.SpeechHelper
import com.shubham.signbridge.viewmodel.ConversationMessage
import com.shubham.signbridge.viewmodel.ConversationViewModel
import com.shubham.signbridge.viewmodel.SettingsViewModel

@Composable
fun ConversationScreen(vm: ConversationViewModel, settings: SettingsViewModel) {
    var flipped by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val speech = remember { SpeechHelper(context) }
    val scale = settings.textScale

    val quickReplies = listOf("Yes", "No", "Thank you", "Please help", "Wait", "Hello")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .rotate(if (flipped) 180f else 0f)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Conversation", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row {
                // Text size cycle: 1.0 -> 1.5 -> 2.0 -> back to 1.0
                Button(onClick = {
                    val next = when (scale) {
                        1.0f -> 1.5f
                        1.5f -> 2.0f
                        else -> 1.0f
                    }
                    settings.updateTextScale(next)
                }) { Text("A+") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { flipped = !flipped }) { Text("🔄") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { vm.clear() }) { Text("Clear") }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickReplies.forEach { phrase ->
                AssistChip(
                    onClick = {
                        speech.speak(phrase)
                        vm.addSpokenText(phrase)
                    },
                    label = { Text(phrase) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vm.messages) { msg ->
                MessageBubble(msg, scale)
            }
        }
    }
}

@Composable
fun MessageBubble(msg: ConversationMessage, scale: Float) {
    val align = if (msg.fromSigner) Alignment.Start else Alignment.End
    val bubbleColor = if (msg.fromSigner) Color(0xFF1A237E) else Color(0xFF1B5E20)
    val who = if (msg.fromSigner) "Signed" else "Spoken"

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .align(align)
                .clip(RoundedCornerShape(16.dp))
                .background(bubbleColor)
                .padding(14.dp)
        ) {
            Column {
                Text(who, color = Color.White, fontSize = (12 * scale).sp)
                Text(msg.text, color = Color.White, fontSize = (18 * scale).sp)
            }
        }
    }
}