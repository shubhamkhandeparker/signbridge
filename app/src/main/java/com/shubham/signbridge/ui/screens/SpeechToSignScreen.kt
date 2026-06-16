package com.shubham.signbridge.ui.screens

import android.Manifest
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.shubham.signbridge.ml.VoiceRecognizer
import com.shubham.signbridge.viewmodel.ConversationViewModel

@OptIn(
    ExperimentalPermissionsApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun SpeechToSignScreen(convoVm: ConversationViewModel) {
    val context = LocalContext.current
    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val recognizer = remember { VoiceRecognizer(context) }

    var spokenText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Tap the mic and speak") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Speech → Sign", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(status, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (micPermission.status.isGranted) {
                    status = "Listening..."
                    recognizer.listen(
                        onResult = {
                            spokenText = it.uppercase()
                            status = "Heard: $it"
                            convoVm.addSpokenText(it)
                        },
                        onError = { status = "Try again" }
                    )
                } else {
                    micPermission.launchPermissionRequest()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("🎤 Tap to Speak", fontSize = 18.sp)
        }

        Spacer(Modifier.height(24.dp))

        if (spokenText.isNotEmpty()) {
            val words = spokenText.split(" ").filter { it.isNotBlank() }
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(words) { word ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        Text(
                            word,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
                        )
                        FlowRow {
                            word.filter { it.isLetter() }.forEach { ch ->
                                val letter = ch.toString()
                                Card(
                                    modifier = Modifier.padding(4.dp).size(80.dp)
                                ) {
                                    val resId = context.resources.getIdentifier(
                                        letter.lowercase(), "drawable", context.packageName
                                    )
                                    if (resId != 0) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = "Sign for $letter",
                                            modifier = Modifier.fillMaxSize().padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}