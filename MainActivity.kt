package com.jisanbro.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jisanbro.ai.ui.home.HomeScreen
import com.jisanbro.ai.ui.screens.*
import com.jisanbro.ai.ui.theme.JisanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JisanTheme {
                val vm: AppViewModel = viewModel()
                val chat: ChatViewModel = viewModel()
                BackHandler(enabled = vm.screen != Screen.Home) { vm.go(Screen.Home) }
                when (vm.screen) {
                    Screen.Home -> HomeScreen(vm)
                    Screen.ApiKey -> ApiKeyScreen(vm)
                    Screen.Preferences -> PreferencesScreen(vm)
                    Screen.Loan -> LoanScreen(vm)
                    Screen.Mess -> MessScreen(vm)
                    Screen.Chat -> ChatScreen(vm, chat, "chat")
                    Screen.AppBuilder -> ChatScreen(vm, chat, "builder")
                    else -> NotBuiltScreen(vm)
                }
            }
        }
    }
}
