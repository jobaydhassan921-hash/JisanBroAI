package com.jisanbro.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Saves each chat on this phone. Oldest messages are dropped when the file passes ~20 MB. */
class ChatStore(private val ctx: Context) {
    private fun file(channel: String) = File(ctx.filesDir, "chat_$channel.json")

    fun load(channel: String): List<ChatMsg> = runCatching {
        val arr = JSONArray(file(channel).takeIf { it.exists() }?.readText() ?: "[]")
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            ChatMsg(o.getBoolean("u"), o.getString("t"), o.optLong("ts"))
        }
    }.getOrDefault(emptyList())

    fun save(channel: String, msgs: List<ChatMsg>) {
        var list = msgs
        while (true) {
            val arr = JSONArray()
            list.forEach { arr.put(JSONObject().put("u", it.fromUser).put("t", it.text).put("ts", it.time)) }
            val s = arr.toString()
            if (s.length <= 20_000_000 || list.size <= 2) { file(channel).writeText(s); return }
            list = list.drop(maxOf(1, list.size / 10))
        }
    }
}
