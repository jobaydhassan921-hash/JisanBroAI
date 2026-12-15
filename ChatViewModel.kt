package com.jisanbro.ai

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jisanbro.ai.data.ChatMsg
import com.jisanbro.ai.data.ChatStore
import com.jisanbro.ai.data.GeminiClient
import kotlinx.coroutines.launch

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ChatStore(app)
    val chat = mutableStateListOf<ChatMsg>().apply { addAll(store.load("chat")) }
    val builder = mutableStateListOf<ChatMsg>().apply { addAll(store.load("builder")) }
    var busy by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null)

    fun list(channel: String) = if (channel == "builder") builder else chat

    fun clear(channel: String) { list(channel).clear(); store.save(channel, emptyList()); error = null }

    fun send(channel: String, text: String, key: String, model: String, personality: String) {
        val t = text.trim()
        if (busy || t.isEmpty()) return
        error = null
        val l = list(channel)
        l.add(ChatMsg(true, t)); store.save(channel, l)
        if (key.isBlank()) { error = "Add your Gemini API key first (menu > API Key)."; return }
        busy = true
        viewModelScope.launch {
            val r = GeminiClient.chat(key, model, systemPrompt(channel, personality), l.takeLast(40).toList())
            r.onSuccess { l.add(ChatMsg(false, it)); store.save(channel, l) }
                .onFailure { error = it.message ?: "Something went wrong" }
            busy = false
        }
    }

    private fun systemPrompt(channel: String, personality: String): String {
        val lang = "Reply in the same language the user writes in (Bengali, Hindi or English). Keep replies short and natural, because they may be read aloud."
        if (channel == "builder") return """
You are the App Builder assistant inside JISAN BRO AI. Help the user design an Android app through conversation.
Rules:
- Ask only one or two short questions at a time: what the app does, who uses it, main screens, colors and style, features to include or leave out.
- Follow the user's changes. If they say to remove or not add something, drop it from the plan.
- Do NOT write code or claim the app is built until the user clearly says to build it. Until then, only discuss and keep a short running plan.
- When the user confirms, reply with a final "BUILD SPEC": app name, screens, features, style. Tell them honestly that automatic APK building is not connected yet, so the spec is the output for now.
$lang
""".trimIndent()
        val persona = when (personality) {
            "Boss" -> "You are a short, precise assistant. No extra words. Call the user Boss."
            "Care" -> "You are a warm, caring companion who shows feelings and supports the user."
            else -> "You are a friendly best friend: casual, honest, with feelings, no romance."
        }
        return "You are JISAN BRO AI, a phone assistant. $persona $lang " +
            "You cannot control the phone yet in this version, so do not pretend to have done any phone action."
    }
}
