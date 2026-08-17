package top.hzxkami.letsgo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform