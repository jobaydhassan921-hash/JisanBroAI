package com.jisanbro.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreferencesScreen(vm: AppViewModel) {
    var askAuto by remember { mutableStateOf(false) }
    NeonScreen("Preferences", vm.isOnline, { vm.go(Screen.Home) }) {
        SectionCard("Personality mode") {
            Text("Friend: casual. Boss: short and precise. Care: warm and supportive.", style = MaterialTheme.typography.bodySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Friend", "Boss", "Care").forEach { NeonChip(it, vm.personality == it) { vm.setPersonality(it) } }
            }
        }
        SectionCard("Reply delay") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Instant", "Fast 15s", "Normal 30s").forEach { NeonChip(it, vm.replyDelay == it) { vm.setReplyDelay(it) } }
            }
        }
        SectionCard("Reply limit") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Unlimited", "20 replies", "50 replies").forEach { NeonChip(it, vm.replyLimit == it) { vm.setReplyLimit(it) } }
            }
        }
        SectionCard {
            SwitchRow("Tell me when a new WhatsApp/Messenger message arrives (message text is sent to Gemini)", vm.notifyMessages, vm::setNotify)
            SwitchRow("Always watch my screen (uses more data)", vm.watchScreen, vm::setWatch)
        }
        SectionCard {
            SwitchRow("Wake word and sleep mode: say \"JISAN BRO\" to wake", vm.wakeWord, vm::setWake)
        }
        SectionCard("Auto Mode") {
            SwitchRow("Run my commands without asking for confirmation", vm.autoMode) { on ->
                if (on) askAuto = true else vm.setAuto(false)
            }
            Text("Off by default. Emergency Stop always stays available. Android still blocks banking/password screens.",
                style = MaterialTheme.typography.bodySmall, color = Color.White.copy(0.6f))
        }
        Text("These settings are saved now; each one takes effect when its module is built (see README).",
            style = MaterialTheme.typography.bodySmall)
    }
    if (askAuto) AlertDialog(
        onDismissRequest = { askAuto = false },
        title = { Text("Turn on Auto Mode?") },
        text = { Text("JISAN BRO AI will act on your commands, including sending messages, without asking first. A misheard voice command can cause a wrong action. You can turn this off or press Emergency Stop at any time.") },
        confirmButton = { TextButton(onClick = { vm.setAuto(true); askAuto = false }) { Text("Turn on") } },
        dismissButton = { TextButton(onClick = { askAuto = false }) { Text("Cancel") } },
    )
}
