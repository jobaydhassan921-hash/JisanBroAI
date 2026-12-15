package com.jisanbro.ai

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.jisanbro.ai.data.SecureStore

enum class Screen(val title: String) {
    Home("Home"), ApiKey("API Key"), Preferences("Preferences"),
    Profile("Profile"), CameraVision("Camera Vision"), Chat("Chat"), VoiceEngine("Voice Engine"),
    AiModel("AI Model"), Permissions("Permissions"), VoicePack("Voice Pack"),
    Conversation("Conversation"), Automation("Automation"), ScreenShare("Screen Share"),
    EdgeGlow("Edge Glow"), CameraPill("Camera Pill"), Reminders("Reminders"),
    Loan("Loan Tracker"), Mess("Mess Bazar"), Apps("Installed Apps"), AppBuilder("App Builder"), Logs("Activity Logs"), About("About")
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val secure = SecureStore(app)
    private val prefs = app.getSharedPreferences("settings", 0)

    var screen by mutableStateOf(Screen.Home)
    fun go(s: Screen) { screen = s }

    // --- API keys (encrypted) ---
    var geminiKey by mutableStateOf(secure.get("gemini")); private set
    var elevenKey by mutableStateOf(secure.get("eleven")); private set
    var liveModel by mutableStateOf(prefs.getString("liveModel", "") ?: ""); private set
    var codeModel by mutableStateOf(prefs.getString("codeModel", "") ?: ""); private set
    var chatModel by mutableStateOf(prefs.getString("chatModel", "") ?: ""); private set
    fun setChatModel(v: String) { chatModel = v; prefs.edit().putString("chatModel", v).apply() }
    var autoMic by mutableStateOf(false)
    val activeChatModel get() = chatModel.ifBlank { "gemini-2.5-flash" }
    val activeCodeModel get() = codeModel.ifBlank { activeChatModel }
    fun setGemini(v: String) { geminiKey = v; secure.put("gemini", v) }
    fun setEleven(v: String) { elevenKey = v; secure.put("eleven", v) }
    fun setLiveModel(v: String) { liveModel = v; prefs.edit().putString("liveModel", v).apply() }
    fun setCodeModel(v: String) { codeModel = v; prefs.edit().putString("codeModel", v).apply() }

    // --- Preferences ---
    var personality by mutableStateOf(prefs.getString("personality", "Friend") ?: "Friend"); private set
    var replyDelay by mutableStateOf(prefs.getString("replyDelay", "Instant") ?: "Instant"); private set
    var replyLimit by mutableStateOf(prefs.getString("replyLimit", "Unlimited") ?: "Unlimited"); private set
    var notifyMessages by mutableStateOf(prefs.getBoolean("notifyMessages", false)); private set
    var watchScreen by mutableStateOf(prefs.getBoolean("watchScreen", false)); private set
    var wakeWord by mutableStateOf(prefs.getBoolean("wakeWord", false)); private set
    var autoMode by mutableStateOf(prefs.getBoolean("autoMode", false)); private set

    fun setPersonality(v: String) { personality = v; prefs.edit().putString("personality", v).apply() }
    fun setReplyDelay(v: String) { replyDelay = v; prefs.edit().putString("replyDelay", v).apply() }
    fun setReplyLimit(v: String) { replyLimit = v; prefs.edit().putString("replyLimit", v).apply() }
    fun setNotify(v: Boolean) { notifyMessages = v; prefs.edit().putBoolean("notifyMessages", v).apply() }
    fun setWatch(v: Boolean) { watchScreen = v; prefs.edit().putBoolean("watchScreen", v).apply() }
    fun setWake(v: Boolean) { wakeWord = v; prefs.edit().putBoolean("wakeWord", v).apply() }
    fun setAuto(v: Boolean) { autoMode = v; prefs.edit().putBoolean("autoMode", v).apply() }

    val isOnline get() = geminiKey.isNotBlank()
}
