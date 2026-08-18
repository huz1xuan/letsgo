import { hapTasks } from '@ohos/hvigor-ohos-plugin';

export default {
  system: hapTasks, /* Built-in plugin of Hvigor. It cannot be modified. */
  // 可选: Kuikly 编译联动插件 (自动编译 :shared 产物并拷贝)。
  // 启用: 1) hvigor-config.json5 加 "kuikly-ohos-compile-plugin": "latest"
  //       2) 工程根 local.properties 配 kuikly.projectPath / kuikly.moduleName / kuikly.ohosGradleSettings
  //       3) 下方 plugins 改为 [kuiklyCompilePlugin()] (import from 'kuikly-ohos-compile-plugin')
  plugins: []         /* Custom plugin to extend the functionality of Hvigor. */
}
