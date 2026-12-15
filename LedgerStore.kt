package com.jisanbro.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Loan(val id: Long, val person: String, val amount: Double, val gave: Boolean,
                val note: String, val date: Long, val paid: Boolean)
data class MessExpense(val id: Long, val member: String, val amount: Double, val item: String, val date: Long)

/** Local-only storage (stays on the phone). Room migration planned with chat history. */
class LedgerStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("ledger", Context.MODE_PRIVATE)

    private fun arr(key: String) = JSONArray(p.getString(key, "[]"))

    fun loans(): List<Loan> = arr("loans").let { a ->
        (0 until a.length()).map { a.getJSONObject(it) }.map {
            Loan(it.getLong("id"), it.getString("person"), it.getDouble("amount"), it.getBoolean("gave"),
                it.getString("note"), it.getLong("date"), it.getBoolean("paid"))
        }
    }
    fun saveLoans(list: List<Loan>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("id", it.id).put("person", it.person).put("amount", it.amount)
                .put("gave", it.gave).put("note", it.note).put("date", it.date).put("paid", it.paid))
        }
        p.edit().putString("loans", a.toString()).apply()
    }

    fun members(): List<String> = arr("members").let { a -> (0 until a.length()).map { a.getString(it) } }
    fun saveMembers(list: List<String>) =
        p.edit().putString("members", JSONArray(list).toString()).apply()

    fun expenses(): List<MessExpense> = arr("expenses").let { a ->
        (0 until a.length()).map { a.getJSONObject(it) }.map {
            MessExpense(it.getLong("id"), it.getString("member"), it.getDouble("amount"),
                it.getString("item"), it.getLong("date"))
        }
    }
    fun saveExpenses(list: List<MessExpense>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("id", it.id).put("member", it.member).put("amount", it.amount)
                .put("item", it.item).put("date", it.date))
        }
        p.edit().putString("expenses", a.toString()).apply()
    }
}
