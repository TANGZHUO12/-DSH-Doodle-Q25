# DSH Doodle · Q25

在 **Zinwa / Xelex Q25**（黑莓 Classic 复刻形态：3.5 寸 **720×720** 正方形屏 + 实体全键盘，Android 14）
上运行的 **DeepSeek Harness 独立版**，换成了两档素淡的涂鸦主题。

装一个 APK 就是完整的 DSH，不需要启动器。

<p>
  <img src="screenshots/home-day.png" width="300" alt="白天 · 素纸涂鸦">
  <img src="screenshots/home-night.png" width="300" alt="夜晚 · 炭纸涂鸦">
</p>

## 下载

- **APK**：[`dist/DSH-Doodle-Q25.apk`](dist/DSH-Doodle-Q25.apk)（Git LFS，177 MB）
- **直链下载**：<https://media.githubusercontent.com/media/TANGZHUO12/-DSH-Doodle-Q25/main/dist/DSH-Doodle-Q25.apk>
- 在 GitHub 文件页点 **Download** 也可以；克隆仓库时需要 `git lfs` 拉取大文件
- 版本：`0.2.0`（versionCode 2）
- 包名：`io.github.jackwener.dsh`
- 签名：`DSH-Custom`
- 大小：177,138,949 字节
- SHA-256：`541945f19a2df563bbbf932aa0d1c0e975b12731917cdf8051003e49c929e681`

> **P26 设备请用 [DSH for P26](https://github.com/TANGZHUO12/DSH-for-P26) 的涂鸦版 0.2.0**：同一套代码，贴图按 1440×1440 出，空会话页会显示大图。
>
> 与 [DSH for P26](https://github.com/TANGZHUO12/DSH-for-P26) 0.1.0 **同包名、同签名**，可以直接覆盖安装，
> 登录态和设置都会保留，旧的主题偏好自动迁移（浅色 / 跟随系统 → 白天，深色 / 麦金塔 → 夜晚）。
>
> 如果手机里装的是官方版或其他签名的 DSH，系统会提示签名冲突；请先卸载旧版（会清掉旧登录态）再安装。

## 主题：白天 · 素纸涂鸦 / 夜晚 · 炭纸涂鸦

原来四档皮肤（浅色 / 深色 / 跟随系统 / 麦金塔）收敛成两档，是同一套涂鸦语言：

- **纸面**：暖白素纸 / 深色炭纸，带纸纹；涂鸦只在页边，正中央留给内容。
  贴图由 LibTV（Seedream）生成，压成 1080×1080 打进 APK。
- **手绘描边**：卡片、输入框、对话框、分段控件、开关都带一圈「主笔 + 补笔」的手绘墨线，
  两笔都是确定性的，不随帧变化，也没有逐帧流动的背景。
- **克制的点缀色**：操作色只有一种低饱和钴蓝；珊瑚、芥黄、薄荷、鼠尾草、雾紫只出现在页边涂鸦和状态色里。
- **涂鸦鲸鱼图标**：沿用官方鲸鱼的轮廓，手绘平涂；鲸鱼居中并略上移，圆形遮罩下也不裁尾鳍。
- **切换**：设置 → 通用 → 外观。状态栏图标明暗、窗口底色都跟随当前主题。

<p>
  <img src="screenshots/settings-day.png" width="300" alt="设置 → 通用 → 外观">
  <img src="screenshots/icon.png" width="150" alt="涂鸦鲸鱼图标">
</p>

## Q25 适配

Q25 是 720×720 / 208dpi，整屏约 554dp 见方，扣掉状态栏只剩 530dp 高——真正的限制是高度而不是宽度。

- **触控目标放大**：发送键 34→38dp、加号 28→32dp、按钮 36→40dp、对话框主按钮 46dp、输入框 40→44dp。
- **空会话页**：平时是「涂鸦鲸鱼大图 + 标题 + 输入卡片」；键盘弹出、可用高度不足 400dp 时自动收成一行，
  输入框和整排按钮始终留在屏幕里。
- **实体键盘**：全部跟随系统。App 不注册任何全局快捷键，软键盘是否弹出由系统设置决定。

## 相对 DSH for P26 0.1.0 的修正

- 权限页「位置（始终允许）」现在可以打开（之前清单里缺了对应声明，开关永远是关的）。
- 「关于 → 自检」只列清单里确实声明、仍在使用的项。
- 语音识别服务不再对其他 App 导出。
- 后台定位引导换成应用内对话框；ADB 配对通知点开直达权限页；侧栏「返回桌面」不再有点了没反应的情况。
- 登录页只在带实体键盘的机器上才强制弹出软键盘。
- 窗口底色跟随主题，浅色主题冷启动不再闪深色。
- release 构建不再联网跑 lintVital。

## 源码结构

```
dsh-android/              DSH-Android 源码（Kotlin / Compose + Node 引擎）
  app/src/main/java/      UI、权限、引擎服务
    core/designsystem/    Color.kt 两套配色 · Doodle.kt 纸面与手绘描边 · Primitives.kt 通用控件
  app/src/main/res/       纸面贴图、图标各层、字符串
  js/ native/             引擎侧源码与构建脚本
dist/DSH-Doodle-Q25.apk   安装包（Git LFS）
LICENSE                   MIT（本项目新增代码）
NOTICE                    上游项目与许可证说明
```

设计文档、逐项排查记录和贴图源文件不随仓库分发。

## 构建

环境：JDK 21、Android SDK（compileSdk 37）、Node 24。

```bash
cd dsh-android
./gradlew :app:assembleRelease \
  -Pdsh.engineOut=$PWD/toolchains/out/engine \
  -Pdsh.fetchShizuku=false \
  -Pdsh.signing.storeFile=<keystore> -Pdsh.signing.storePassword=… \
  -Pdsh.signing.keyAlias=… -Pdsh.signing.keyPassword=…
```

`toolchains/out/engine`（`engine.zip`）和 `toolchains/out/jniLibs/arm64-v8a`（`libnode.so` 等原生库）
体积较大，没有放进 Git，需要按 `dsh-android/js` 与 `dsh-android/native` 的脚本生成。

## 许可证

- 本项目新增代码：**MIT**，见 [LICENSE](LICENSE)。
- `dsh-android/` 来自 [DSH-Android](https://github.com/jackwener/DSH-Android)，遵循 **Apache License 2.0**，
  见 [dsh-android/LICENSE](dsh-android/LICENSE)。
- 引擎来自 [DeepSeek Harness](https://github.com/deepseek-ai/deepseek-harness)，遵循 **MIT**。

上游版权与许可声明继续适用于对应代码；详见 [NOTICE](NOTICE)。

## 鸣谢

- [DeepSeek Harness](https://github.com/deepseek-ai/deepseek-harness)
- [DSH-Android / jackwener](https://github.com/jackwener/DSH-Android)
- [DSH for P26](https://github.com/TANGZHUO12/DSH-for-P26)
- 鲸鱼标志参考 DeepSeek Harness 官方图标；贴图由 LibTV 生成。本项目为非官方社区构建，与 DeepSeek 官方无关。
