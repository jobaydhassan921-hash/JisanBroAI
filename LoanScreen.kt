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
import java.text.SimpleDateFormat
import java.util.*

private fun fmt(d: Double) = if (d % 1.0 == 0.0) d.toLong().toString() else "%.2f".format(d)
private fun day(t: Long) = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(t))

@Composable
fun LoanScreen(app: AppViewModel, vm: LedgerViewModel = viewModel()) {
    var showAdd by remember { mutableStateOf(false) }
    var deleteId by remember { mutableStateOf<Long?>(null) }
    val toReceive = vm.loans.filter { it.gave && !it.paid }.sumOf { it.amount }
    val toPay = vm.loans.filter { !it.gave && !it.paid }.sumOf { it.amount }

    NeonScreen("Loan Tracker", app.isOnline, { app.go(Screen.Home) }) {
        SectionCard("Summary") {
            Text("To receive: ৳${fmt(toReceive)}", color = Color(0xFF69F0AE), fontSize = 18.sp)
            Text("To pay: ৳${fmt(toPay)}", color = Color(0xFFFF8A80), fontSize = 18.sp)
            Spacer(Modifier.height(10.dp))
            Button(onClick = { showAdd = true }) { Text("Add entry") }
        }
        if (vm.loans.isEmpty()) Text("No entries yet.", color = Color.White.copy(0.6f))
        vm.loans.forEach { l ->
            SectionCard {
                Text(l.person, fontSize = 17.sp, color = Color.White)
                Text(
                    (if (l.gave) "I gave ৳" else "I took ৳") + fmt(l.amount) + if (l.paid) "  (settled)" else "",
                    color = if (l.paid) Color.White.copy(0.5f) else if (l.gave) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                )
                if (l.note.isNotBlank()) Text(l.note, fontSize = 13.sp, color = Color.White.copy(0.7f))
                Text(day(l.date), fontSize = 12.sp, color = Color.White.copy(0.5f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.togglePaid(l.id) }) { Text(if (l.paid) "Undo" else "Mark settled") }
                    OutlinedButton(onClick = { deleteId = l.id }) { Text("Delete") }
                }
            }
        }
    }

    if (showAdd) {
        var person by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var gave by remember { mutableStateOf(true) }
        val value = amount.toDoubleOrNull()
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonChip("I gave", gave) { gave = true }
                        NeonChip("I took", !gave) { gave = false }
                    }
                    OutlinedTextField(person, { person = it }, label = { Text("Person") }, singleLine = true)
                    OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") })
                }
            },
            confirmButton = {
                TextButton(enabled = person.isNotBlank() && value != null && value > 0,
                    onClick = { vm.addLoan(person, value!!, gave, note); showAdd = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Delete this entry?") },
            text = { Text("This cannot be undone.") },
            confirmButton = { TextButton(onClick = { vm.deleteLoan(id); deleteId = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Cancel") } },
        )
    }
}
