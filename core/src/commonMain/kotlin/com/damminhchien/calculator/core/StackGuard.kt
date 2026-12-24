package com.damminhchien.calculator.core

/** Chạy block; nền tảng bắt được lỗi tràn stack thì đổi thành [CalcException]. */
internal expect fun <T> guardStack(block: () -> T): T
