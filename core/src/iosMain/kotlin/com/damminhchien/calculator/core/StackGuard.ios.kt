package com.damminhchien.calculator.core

// Kotlin/Native không bắt được tràn stack; độ sâu đã được chặn bằng giới hạn độ dài và độ lồng của biểu thức.
internal actual fun <T> guardStack(block: () -> T): T = block()
