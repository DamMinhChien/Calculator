package com.damminhchien.calculator

/** Những việc mỗi nền tảng làm một kiểu. */
interface Device {
    val versionName: String

    /** Rung nhẹ khi bấm phím. */
    fun tap()

    fun copy(text: String)

    fun paste(): String?

    fun keepScreenOn(on: Boolean)
}
