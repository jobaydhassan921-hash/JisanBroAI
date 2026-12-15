package com.jisanbro.ai

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.jisanbro.ai.data.*

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LedgerStore(app)
    val loans = mutableStateListOf<Loan>().apply { addAll(store.loans()) }
    val members = mutableStateListOf<String>().apply { addAll(store.members()) }
    val expenses = mutableStateListOf<MessExpense>().apply { addAll(store.expenses()) }

    fun addLoan(person: String, amount: Double, gave: Boolean, note: String) {
        loans.add(0, Loan(System.currentTimeMillis(), person.trim(), amount, gave, note.trim(), System.currentTimeMillis(), false))
        store.saveLoans(loans)
    }
    fun togglePaid(id: Long) {
        val i = loans.indexOfFirst { it.id == id }; if (i < 0) return
        loans[i] = loans[i].copy(paid = !loans[i].paid); store.saveLoans(loans)
    }
    fun deleteLoan(id: Long) { loans.removeAll { it.id == id }; store.saveLoans(loans) }

    fun addMember(name: String) {
        val n = name.trim()
        if (n.isNotEmpty() && n !in members) { members.add(n); store.saveMembers(members) }
    }
    fun removeMember(name: String) { members.remove(name); store.saveMembers(members) }
    fun addExpense(member: String, amount: Double, item: String) {
        expenses.add(0, MessExpense(System.currentTimeMillis(), member, amount, item.trim(), System.currentTimeMillis()))
        store.saveExpenses(expenses)
    }
    fun deleteExpense(id: Long) { expenses.removeAll { it.id == id }; store.saveExpenses(expenses) }
    fun resetMonth() { expenses.clear(); store.saveExpenses(expenses) }
}
