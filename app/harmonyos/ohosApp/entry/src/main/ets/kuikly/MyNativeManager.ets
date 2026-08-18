import { KuiklyNativeManager } from '@kuikly-open/render';
import Napi from 'libentry.so';

class MyNativeManager extends KuiklyNativeManager {
  protected loadNative(): number {
    // 调用 Napi 接口, 初始化 Kuikly Native (桥接到 libshared.so 的 initKuikly)
    return Napi.initKuikly();
  }
}

// 导出全局 KuiklyNativeManager 实例, 供 Kuikly 页面共用
const globalNativeManager = new MyNativeManager();

export default globalNativeManager;
