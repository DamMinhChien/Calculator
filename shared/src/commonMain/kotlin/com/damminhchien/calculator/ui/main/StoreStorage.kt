package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.KeyValueStore

class StoreStorage(private val store: KeyValueStore) : CalcStorage {
    // Giá trị lưu bị hỏng (sai kiểu, NaN, vô cực) thì coi như chưa có.
    override fun load() = Memory(
        expression = store.string("expression").orEmpty(),
        variables = ExpressionEditor.variableNames
            .filter { store.long("var$it") != null }
            .associateWith { double("var$it") },
        ans = double("ans"),
        history = store.string("history").orEmpty().lines().mapNotNull { line ->
            line.split('\t').takeIf { it.size == 2 }?.let { HistoryEntry(it[0], it[1]) }
        },
    )

    override fun save(memory: Memory) = store.put(
        ExpressionEditor.variableNames.associate { "var$it" to memory.variables[it]?.toRawBits() } +
            mapOf(
                "expression" to memory.expression,
                "ans" to memory.ans.toRawBits(),
                "history" to memory.history.joinToString("\n") { "${it.expression}\t${it.result}" },
            ),
    )

    private fun double(key: String) = store.long(key)?.let { Double.fromBits(it) }?.takeIf { it.isFinite() } ?: 0.0
}
