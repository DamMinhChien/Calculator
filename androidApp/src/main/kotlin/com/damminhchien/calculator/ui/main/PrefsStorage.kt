package com.damminhchien.calculator.ui.main

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PrefsStorage(private val prefs: SharedPreferences) : CalcStorage {
    constructor(context: Context) : this(context.getSharedPreferences("calculator", Context.MODE_PRIVATE))

    override fun load() = Memory(
        expression = string("expression"),
        variables = ExpressionEditor.variableNames.filter { prefs.contains("var$it") }.associateWith { double("var$it") },
        ans = double("ans"),
        history = string("history").lines().mapNotNull { line ->
            line.split('\t').takeIf { it.size == 2 }?.let { HistoryEntry(it[0], it[1]) }
        },
    )

    override fun save(memory: Memory) = prefs.edit {
        putString("expression", memory.expression)
        ExpressionEditor.variableNames.forEach { name ->
            val value = memory.variables[name]
            if (value == null) remove("var$name") else putLong("var$name", value.toRawBits())
        }
        putLong("ans", memory.ans.toRawBits())
        putString("history", memory.history.joinToString("\n") { "${it.expression}\t${it.result}" })
    }

    // Giá trị lưu bị hỏng (sai kiểu, NaN, vô cực) thì coi như chưa có.
    private fun string(key: String) = runCatching { prefs.getString(key, null) }.getOrNull().orEmpty()

    private fun double(key: String) =
        runCatching { Double.fromBits(prefs.getLong(key, 0L)) }.getOrNull()?.takeIf { it.isFinite() } ?: 0.0
}
