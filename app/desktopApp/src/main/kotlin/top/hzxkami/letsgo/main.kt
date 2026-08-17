package top.hzxkami.letsgo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Letsgo",
    ) {
        App()
    }
}