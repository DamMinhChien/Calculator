package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.FakePreferences
import kotlin.test.Test
import kotlin.test.assertEquals

class PrefsStorageTest {
    private val prefs = FakePreferences()
    private val storage = PrefsStorage(prefs)

    @Test
    fun emptyIsDefault() = assertEquals(Memory(), storage.load())

    @Test
    fun roundTrip() {
        val memory = Memory(
            expression = "1÷3",
            variables = mapOf("A" to -1.5, "M" to 1.0 / 3),
            ans = 0.1,
            history = listOf(HistoryEntry("1÷3", "0.333"), HistoryEntry("1000000", "1 000 000")),
        )
        storage.save(memory)
        assertEquals(memory, storage.load())
        storage.save(Memory())
        assertEquals(Memory(), storage.load())
    }

    @Test
    fun corruptedValuesAreIgnored() {
        prefs.values.putAll(
            mapOf(
                "expression" to 1,
                "ans" to "x",
                "varA" to Double.NaN.toRawBits(),
                "history" to listOf("hỏng", "1\t1", "a\tb\tc").joinToString(System.lineSeparator()),
            ),
        )
        assertEquals(Memory(variables = mapOf("A" to 0.0), history = listOf(HistoryEntry("1", "1"))), storage.load())
    }
}
