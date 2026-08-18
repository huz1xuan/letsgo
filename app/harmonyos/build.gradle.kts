// 鸿蒙独立构建根。只编译 :shared → libshared.so, 不需要 Android 壳。
plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ksp) apply false
}
