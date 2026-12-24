package com.damminhchien.calculator

/** Kho lưu khóa-giá trị của nền tảng. Đọc khóa chưa có hoặc sai kiểu thì trả null. */
interface KeyValueStore {
    fun string(key: String): String?

    fun int(key: String): Int?

    fun long(key: String): Long?

    fun boolean(key: String): Boolean?

    /** value là String, Int, Long, Boolean; null là xóa khóa. */
    fun put(values: Map<String, Any?>)
}
