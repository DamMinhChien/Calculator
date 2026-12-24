package com.damminhchien.calculator

/** Kho trong bộ nhớ; đọc sai kiểu thì null như các kho thật. */
class FakeStore(val values: MutableMap<String, Any?> = mutableMapOf()) : KeyValueStore {
    override fun string(key: String) = values[key] as? String

    override fun int(key: String) = values[key] as? Int

    override fun long(key: String) = values[key] as? Long

    override fun boolean(key: String) = values[key] as? Boolean

    override fun put(values: Map<String, Any?>) = values.forEach { (key, value) ->
        if (value == null) this.values.remove(key) else this.values[key] = value
    }
}
