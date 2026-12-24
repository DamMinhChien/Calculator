package com.damminhchien.calculator

import android.content.SharedPreferences

/** SharedPreferences trong bộ nhớ; đọc sai kiểu thì ném ClassCastException như Android. */
class FakePreferences(val values: MutableMap<String, Any?> = mutableMapOf()) : SharedPreferences {
    override fun getAll() = values

    override fun getString(key: String, defValue: String?) = values[key]?.let { it as String } ?: defValue

    override fun getStringSet(key: String, defValues: MutableSet<String>?) = defValues

    override fun getInt(key: String, defValue: Int) = values[key]?.let { it as Int } ?: defValue

    override fun getLong(key: String, defValue: Long) = values[key]?.let { it as Long } ?: defValue

    override fun getFloat(key: String, defValue: Float) = values[key]?.let { it as Float } ?: defValue

    override fun getBoolean(key: String, defValue: Boolean) = values[key]?.let { it as Boolean } ?: defValue

    override fun contains(key: String) = key in values

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) = Unit

    private inner class Editor : SharedPreferences.Editor {
        private val changes = mutableListOf<() -> Unit>()

        private fun change(action: () -> Unit) = apply { changes += action }

        override fun putString(key: String, value: String?) = change { values[key] = value }

        override fun putStringSet(key: String, value: MutableSet<String>?) = change { values[key] = value }

        override fun putInt(key: String, value: Int) = change { values[key] = value }

        override fun putLong(key: String, value: Long) = change { values[key] = value }

        override fun putFloat(key: String, value: Float) = change { values[key] = value }

        override fun putBoolean(key: String, value: Boolean) = change { values[key] = value }

        override fun remove(key: String) = change { values.remove(key) }

        override fun clear() = change { values.clear() }

        override fun commit(): Boolean {
            changes.forEach { it() }
            return true
        }

        override fun apply() {
            commit()
        }
    }
}
