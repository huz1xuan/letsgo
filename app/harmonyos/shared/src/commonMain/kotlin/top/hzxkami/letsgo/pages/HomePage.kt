package top.hzxkami.letsgo

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.*
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.*

/**
 * Kuikly 首页。@Page 注解由 core-ksp 处理,
 * 编译后生成 libshared_api.h 中的 kotlin.root.initKuikly 入口,
 * 由鸿蒙侧 napi_init.cpp 的 initKuikly() 调用。
 */
@Page("home", supportInLocal = true)
internal class HomePage : Pager() {
    override fun body(): ViewBuilder {
        return {
            attr {
                backgroundColor(Color.WHITE)
            }
            Text {
                attr {
                    fontSize(15f)
                    text("Letsgo · Home (Kuikly)")
                }
            }
        }
    }
}
