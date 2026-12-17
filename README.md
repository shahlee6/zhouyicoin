# 周易铜钱起卦（ZhouYiCoin）

面向 Android 15 的原生 Kotlin 应用：三枚铜钱六次起卦、自动识别本卦/动爻/变卦，并提供周易传统文化解读与本机历史记录。

## 功能
- 三枚铜钱模拟投掷，也可手动选择每枚铜钱正反面。
- 按传统三钱法计数：正面记 3，反面记 2；6/7/8/9 分别为老阴、少阳、少阴、老阳。
- 六爻自下而上生成，展示本卦、动爻和变卦。
- 展示六十四卦卦名、卦象、卦意摘要及爻位提示。
- 保存起卦历史到设备本地。

> 本应用用于周易学习与传统文化体验。卦象解读不构成对现实事件的确定预测，也不替代专业意见。

## 构建
使用 Android Studio 打开项目，或通过 GitHub Actions 自动构建 Debug APK。
- Android compile/target SDK：35
- minSdk：35（Android 15）
- JDK：17
- Gradle：8.9

GitHub Actions 成功后，在 Actions 对应运行记录的 Artifacts 中下载 `ZhouYiCoin-debug-apk`。

## 项目结构
`app/src/main`：Kotlin 源码、Manifest、主题资源。
