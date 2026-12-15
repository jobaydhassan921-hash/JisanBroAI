package com.jisanbro.ai.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.NeonScreen
import com.jisanbro.ai.ui.components.SectionCard

/** Honest placeholder: this module is open (not locked) but not implemented yet. */
@Composable
fun NotBuiltScreen(vm: AppViewModel) {
    NeonScreen(vm.screen.title, vm.isOnline, { vm.go(Screen.Home) }) {
        SectionCard("Not built yet") {
            Text("This module is not locked. It simply has not been implemented yet and will arrive in a later phase.")
        }
    }
}
