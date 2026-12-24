plugins {
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.detekt)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(file("config/detekt/detekt.yml"))
    source.setFrom("androidApp/src", "shared/src", "core/src")
    parallel = true
}

dependencies {
    detektPlugins(libs.detekt.ktlint)
    detektPlugins(libs.compose.rules.detekt)
}

// Cảnh báo của trình biên dịch làm hỏng build, để không tích lũy nợ kỹ thuật.
subprojects {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>>().configureEach {
        compilerOptions.allWarningsAsErrors.set(true)
    }
}
