package com.jisanbro.ai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jisanbro.ai.AppViewModel
import com.jisanbro.ai.LedgerViewModel
import com.jisanbro.ai.Screen
import com.jisanbro.ai.ui.components.*

private fun f(d: Double) = if (d % 1.0 == 0.0) d.toLong().toString() else "%.2f".format(d)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessScreen(app: AppViewModel, vm: LedgerViewModel = viewModel()) {
    var addMember by remember { mutableStateOf(false) }
    var addExpense by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val total = vm.expenses.sumOf { it.amount }
    val share = if (vm.members.isEmpty()) 0.0 else total / vm.members.size

    NeonScreen("Mess Bazar", app.isOnline, { app.go(Screen.Home) }) {
        SectionCard("Members") {
            if (vm.members.isEmpty()) Text("Add the people sharing the mess first.", color = Color.White.copy(0.6f))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.members.forEach { m -> AssistChip(onClick = { vm.removeMember(m) }, label = { Text("$m  ✕") }) }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { addMember = true }) { Text("Add member") }
            Text("Tap a name to remove it.", fontSize = 12.sp, color = Color.White.copy(0.5f))
        }
        SectionCard("This month") {
            Text("Total: ৳${f(total)}", fontSize = 18.sp, color = Color.White)
            Text("Per head: ৳${f(share)}", color = Color.White.copy(0.8f))
            Spacer(Modifier.height(8.dp))
            vm.members.forEach { m ->
                val paid = vm.expenses.filter { it.member == m }.sumOf { it.amount }
                val bal = paid - share
                Text(
                    "$m: paid ৳${f(paid)}  •  " + if (bal >= 0) "gets ৳${f(bal)}" else "owes ৳${f(-bal)}",
                    color = if (bal >= 0) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = vm.members.isNotEmpty(), onClick = { addExpense = true }) { Text("Add bazar") }
                OutlinedButton(enabled = vm.expenses.isNotEmpty(), onClick = { confirmReset = true }) { Text("Reset month") }
            }
        }
        vm.expenses.forEach { e ->
            SectionCard {
                Text("${e.member}  ৳${f(e.amount)}", color = Color.White, fontSize = 16.sp)
                if (e.item.isNotBlank()) Text(e.item, fontSize = 13.sp, color = Color.White.copy(0.7f))
                OutlinedButton(onClick = { vm.deleteExpense(e.id) }) { Text("Delete") }
            }
        }
    }

    if (addMember) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addMember = false },
            title = { Text("New member") },
            text = { OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true) },
            confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { vm.addMember(name); addMember = false }) { Text("Add") } },
            dismissButton = { TextButton(onClick = { addMember = false }) { Text("Cancel") } },
        )
    }
    if (addExpense) {
        var who by remember { mutableStateOf(vm.members.first()) }
        var amount by remember { mutableStateOf("") }
        var item by remember { mutableStateOf("") }
        val v = amount.toDoubleOrNull()
        AlertDialog(
            onDismissRequest = { addExpense = false },
            title = { Text("Add bazar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        vm.members.forEach { m -> NeonChip(m, who == m) { who = m } }
                    }
                    OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(item, { item = it }, label = { Text("What was bought (optional)") })
                }
            },
            confirmButton = { TextButton(enabled = v != null && v > 0, onClick = { vm.addExpense(who, v!!, item); addExpense = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { addExpense = false }) { Text("Cancel") } },
        )
    }
    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text("Reset this month?") },
        text = { Text("All bazar entries will be deleted. Members stay. This cannot be undone.") },
        confirmButton = { TextButton(onClick = { vm.resetMonth(); confirmReset = false }) { Text("Reset") } },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
    )
}
