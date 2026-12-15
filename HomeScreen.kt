package com.jisanbro.ai.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.GlassCard
import com.jisanbro.ai.ui.components.StatusChip
import com.jisanbro.ai.ui.theme.JisanColors
import kotlinx.coroutines.launch

private data class MenuItem(val screen: Screen, val icon: ImageVector)

private val menu = listOf(
    MenuItem(Screen.Profile, Icons.Filled.Person),
    MenuItem(Screen.CameraVision, Icons.Filled.CenterFocusStrong),
    MenuItem(Screen.Chat, Icons.Filled.Chat),
    MenuItem(Screen.VoiceEngine, Icons.Filled.AutoAwesome),
    MenuItem(Screen.AiModel, Icons.Filled.Psychology),
    MenuItem(Screen.Permissions, Icons.Filled.VerifiedUser),
    MenuItem(Screen.VoicePack, Icons.Filled.GraphicEq),
    MenuItem(Screen.ApiKey, Icons.Filled.Key),
    MenuItem(Screen.Conversation, Icons.Filled.Forum),
    MenuItem(Screen.Preferences, Icons.Filled.Tune),
    MenuItem(Screen.Automation, Icons.Filled.FlashOn),
    MenuItem(Screen.ScreenShare, Icons.Filled.ScreenShare),
    MenuItem(Screen.EdgeGlow, Icons.Filled.Lightbulb),
    MenuItem(Screen.CameraPill, Icons.Filled.CameraAlt),
    MenuItem(Screen.Reminders, Icons.Filled.Alarm),
    MenuItem(Screen.Loan, Icons.Filled.SwapHoriz),
    MenuItem(Screen.Mess, Icons.Filled.ShoppingCart),
    MenuItem(Screen.Apps, Icons.Filled.Apps),
    MenuItem(Screen.AppBuilder, Icons.Filled.Code),
    MenuItem(Screen.Logs, Icons.Filled.History),
    MenuItem(Screen.About, Icons.Filled.Info),
)

@Composable
fun HomeScreen(vm: AppViewModel) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    fun soon(name: String) = scope.launch { snackbar.showSnackbar("$name is not implemented yet.") }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = JisanColors.NavyLight) {
                Column(Modifier.verticalScroll(rememberScrollState()).statusBarsPadding().padding(12.dp)) {
                    Text("JISAN BRO AI", fontSize = 24.sp, fontFamily = FontFamily.Serif, color = Color.White)
                    Text("YOUR AI COMPANION", fontSize = 11.sp, letterSpacing = 2.sp, color = Color.White.copy(0.5f))
                    Spacer(Modifier.height(12.dp))
                    menu.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                                .clickable { scope.launch { drawer.close() }; vm.go(item.screen) }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(item.icon, null, tint = Color(0xFF9FB3D9))
                            Spacer(Modifier.width(16.dp))
                            Text(item.screen.title, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF6C7FA6))
                        }
                    }
                }
            }
        },
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
            modifier = Modifier.background(Brush.verticalGradient(listOf(JisanColors.Navy, Color(0xFF14083A), JisanColors.Navy))),
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                val bgCtx = LocalContext.current
                val bgId = remember { bgCtx.resources.getIdentifier("bg", "drawable", bgCtx.packageName) }
                if (bgId != 0) {
                    Image(painterResource(bgId), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().background(Color(0x66050B1F)))
                }
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassCard(onClick = { scope.launch { drawer.open() } }) {
                        Icon(Icons.Filled.Menu, "Menu", tint = JisanColors.Cyan, modifier = Modifier.padding(12.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text("JISAN BRO AI", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = Color.White)
                    Spacer(Modifier.weight(1f))
                    GlassCard(onClick = { vm.go(Screen.Profile) }) {
                        Icon(Icons.Filled.Person, "Profile", tint = JisanColors.Cyan, modifier = Modifier.padding(12.dp))
                    }
                }
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    AssistantHero()
                    Spacer(Modifier.height(16.dp))
                    StatusChip(vm.isOnline)
                }
                Column(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassCard(onClick = { vm.go(Screen.CameraVision) }) { Icon(Icons.Filled.CameraAlt, "Camera", tint = JisanColors.Cyan, modifier = Modifier.padding(16.dp)) }
                        GlassCard(onClick = { vm.autoMic = true; vm.go(Screen.Chat) }) { Icon(Icons.Filled.Mic, "Speak", tint = JisanColors.Cyan, modifier = Modifier.padding(26.dp).size(34.dp)) }
                        GlassCard(onClick = { vm.go(Screen.Chat) }) { Icon(Icons.Filled.Chat, "Chat", tint = JisanColors.Cyan, modifier = Modifier.padding(16.dp)) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Tap to speak", color = Color.White.copy(0.6f), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun AssistantOrb() {
    val t = rememberInfiniteTransition(label = "orb")
    val pulse by t.animateFloat(0.85f, 1.1f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p")
    val spin by t.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "s")
    Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center; val r = size.minDimension / 2
            drawCircle(Brush.radialGradient(listOf(JisanColors.Purple.copy(0.55f), Color.Transparent), c, r * pulse), r * pulse, c)
            drawCircle(Brush.sweepGradient(listOf(JisanColors.Cyan, JisanColors.Purple, JisanColors.Blue, JisanColors.Cyan), c),
                radius = r * 0.62f, center = c, style = Stroke(5.dp.toPx()))
            drawCircle(Brush.radialGradient(listOf(JisanColors.Cyan, JisanColors.Blue, JisanColors.Navy), c, r * 0.55f), r * 0.5f, c)
            val a = Math.toRadians(spin.toDouble())
            drawCircle(Color.White, 5.dp.toPx(), Offset(c.x + (r * 0.62f * Math.cos(a)).toFloat(), c.y + (r * 0.62f * Math.sin(a)).toFloat()))
        }
        Icon(Icons.Filled.SmartToy, null, tint = Color.White, modifier = Modifier.size(48.dp))
    }
}
