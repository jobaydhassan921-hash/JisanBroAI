package com.jisanbro.ai.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.ChatViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.GlassCard
import com.jisanbro.ai.ui.components.StatusChip
import com.jisanbro.ai.ui.theme.JisanColors
import java.util.Locale

private val langs = listOf("bn-BD" to "বাংলা", "en-US" to "English", "hi-IN" to "हिन्दी")

/** Used for both Chat (channel "chat") and App Builder (channel "builder"). */
@Composable
fun ChatScreen(vm: AppViewModel, chat: ChatViewModel, channel: String) {
    val ctx = LocalContext.current
    val msgs = chat.list(channel)
    var input by remember { mutableStateOf("") }
    var voiceOn by remember { mutableStateOf(true) }
    var langIdx by remember { mutableIntStateOf(0) }
    var ttsReady by remember { mutableStateOf(false) }
    var firstRun by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val model = if (channel == "builder") vm.activeCodeModel else vm.activeChatModel
    val title = if (channel == "builder") "App Builder" else "Chat"

    val tts = remember { TextToSpeech(ctx) { ttsReady = it == TextToSpeech.SUCCESS } }
    DisposableEffect(Unit) { onDispose { tts.stop(); tts.shutdown() } }

    fun send(t: String) = chat.send(channel, t, vm.geminiKey, model, vm.personality)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val heard = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!heard.isNullOrBlank()) send(heard)
    }
    fun listen() {
        try {
            launcher.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, langs[langIdx].first)
            )
        } catch (e: Exception) {
            chat.error = "Speech recognition is not available on this phone."
        }
    }

    LaunchedEffect(Unit) { if (vm.autoMic) { vm.autoMic = false; listen() } }
    LaunchedEffect(msgs.size) {
        if (msgs.isEmpty()) return@LaunchedEffect
        listState.animateScrollToItem(msgs.size - 1)
        val last = msgs.last()
        if (firstRun) { firstRun = false; return@LaunchedEffect }
        if (!last.fromUser && voiceOn && ttsReady) {
            tts.language = Locale.forLanguageTag(langs[langIdx].first)
            tts.speak(last.text, TextToSpeech.QUEUE_FLUSH, null, "reply")
        }
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(JisanColors.Navy, Color(0xFF030814))))
            .statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCard(onClick = { vm.go(Screen.Home) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = JisanColors.Cyan, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.weight(1f))
            StatusChip(vm.isOnline)
            Spacer(Modifier.weight(1f))
            GlassCard(onClick = { chat.clear(channel) }) {
                Icon(Icons.Filled.DeleteSweep, "Clear", tint = JisanColors.Cyan, modifier = Modifier.padding(12.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 28.sp, fontFamily = FontFamily.Serif, color = Color.White, modifier = Modifier.weight(1f))
            AssistChip(onClick = { langIdx = (langIdx + 1) % langs.size }, label = { Text(langs[langIdx].second) })
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = { voiceOn = !voiceOn; if (!voiceOn) tts.stop() }) {
                Icon(if (voiceOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, "Voice", tint = JisanColors.Cyan)
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (msgs.isEmpty()) item {
                Text(
                    if (channel == "builder") "Tell me what app you want to build. I will ask questions first and build only when you say so."
                    else "Say hi, or tap the mic and speak.",
                    color = Color.White.copy(0.6f), modifier = Modifier.padding(vertical = 24.dp),
                )
            }
            items(msgs) { m ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start) {
                    Box(
                        Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (m.fromUser) Color(0x4400B8D4) else Color(0x22FFFFFF))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) { Text(m.text, color = Color.White, fontSize = 15.sp) }
                }
            }
            if (chat.busy) item { Text("Thinking…", color = JisanColors.Cyan, fontSize = 13.sp) }
        }
        chat.error?.let { Text(it, color = Color(0xFFFF8A80), fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp)) }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                input, { input = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Message") }, maxLines = 4,
            )
            IconButton(onClick = { listen() }) { Icon(Icons.Filled.Mic, "Speak", tint = JisanColors.Cyan) }
            IconButton(onClick = { send(input); input = "" }, enabled = input.isNotBlank() && !chat.busy) {
                Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = JisanColors.Cyan)
            }
        }
    }
}
