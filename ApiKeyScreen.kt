package com.jisanbro.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.*

@Composable
fun ApiKeyScreen(vm: AppViewModel) {
    val uri = LocalUriHandler.current
    NeonScreen("API Key", vm.isOnline, { vm.go(Screen.Home) }) {
        KeyCard("Gemini API key", vm.geminiKey, vm::setGemini, "Get free key") { uri.openUri("https://aistudio.google.com/apikey") }
        KeyCard("ElevenLabs API key (second voice)", vm.elevenKey, vm::setEleven, "Get key") { uri.openUri("https://elevenlabs.io") }
        SectionCard("Models") {
            Text("Type exact model names from your provider's console.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.chatModel, vm::setChatModel, label = { Text("Chat model (default: gemini-2.5-flash)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.liveModel, vm::setLiveModel, label = { Text("Live / voice model name") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(vm.codeModel, vm::setCodeModel, label = { Text("Code model (App Builder)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        Text("Keys are stored encrypted on this phone (Android Keystore). They are never shown in logs.",
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun KeyCard(label: String, value: String, onChange: (String) -> Unit, getLabel: String, onGet: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    SectionCard {
        OutlinedTextField(
            value, onChange, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") }
            OutlinedButton(onClick = onGet) { Text(getLabel) }
        }
    }
}
