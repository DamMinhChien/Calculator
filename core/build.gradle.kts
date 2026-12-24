// Lõi tính toán thuần Kotlin, dùng chung cho Android (jvm) và iOS, không phụ thuộc Android: test nhanh.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    jvmToolchain(libs.versions.jvmTarget.get().toInt())
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Giữ lệnh quen dùng `:core:test`.
tasks.register("test") { dependsOn("jvmTest") }
