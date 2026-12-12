# TouchEngine

**中文** ｜ [日本語](README.ja.md) ｜ [English](README.en.md)

**大屏手机单手够不着？用拇指推摇杆，就能点到够不着的地方。**

TouchEngine 是一款 Android 单手操作辅助应用。它不缩小、也不移动画面，而是在拇指旁边放一个悬浮摇杆：往哪边推，选中框就往哪边跳，松手后点一下即可点击。

<p align="center">
  <img src="docs/images/demo-joystick.gif" height="440" alt="动画：向上推摇杆，选中框逐个移动到顶部的搜索按钮，点一下完成点击">
  &nbsp;&nbsp;
  <img src="docs/images/demo-real.gif" height="440" alt="真机录屏：推摇杆选中顶部的图标，再选中一件商品，点一下打开">
</p>
<p align="center"><sub>左：操作示意动画　右：v50 真机录屏</sub></p>

<p align="center">
  <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50"><b>⬇ 下载测试版 v50（APK，约 163 MB）</b></a><br>
  <sub>Android 7.0 及以上 · <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases">全部版本</a></sub>
</p>

> [!NOTE]
> 目前是测试版，主要面向 Redmi K70 Ultra 测试，其他手机不保证完全正常。

## 特点

- **画面保持原样**：不像系统自带的单手模式那样缩小或下移画面。
- **不只依赖应用提供的信息**：结合无障碍信息、图像识别和文字识别，寻找屏幕上可以点的地方。
- **减少多余目标**：图标和下方的文字会合并成一个目标，少推几下就能到。
- **图文教程**：应用内一步一图，支持中文、日语和英语。
- **可以调整**：摇杆的大小和透明度、选中框的颜色和粗细都能改。

## 怎么用

<p align="center">
  <img src="docs/images/usage-zh.png" width="640" alt="四步图解：拖动选择目标；松手后再点一下；在边缘推住可滑动页面；未选中时点一下返回、连点两下回桌面">
</p>

| 操作 | 效果 |
| --- | --- |
| 短拨一下 | 选中框移动一格 |
| 往一个方向按住 | 连续移动，越来越快 |
| 松手后，6 秒内点一下 | 点击选中的目标 |
| 选到屏幕边缘后继续推住 | 滑动或翻页 |
| 没有选中时点一下 | 返回 |
| 没有选中时连点两下 | 回到桌面 |
| 按住约半秒再拖动 | 移动摇杆 |

## 安装

1. 在手机上[下载 APK](https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50) 并安装。测试版安装后，在桌面上显示的名字是 **“TouchEngine 流畅度验证”**。
2. 打开应用，按图文教程开启无障碍服务。
3. 回到应用，打开首页的总服务开关，屏幕上就会出现摇杆。

**无障碍开关是灰色的？** 部分 Android 13 及以上的手机会限制用 APK 安装的应用。打开系统设置里本应用的“应用信息”，在右上角菜单中选择“允许受限制的设置”，再重新开启。应用内的教程也有图解。

## 隐私

- 应用需要无障碍权限来读取屏幕上的控件、截取画面并代为点击。
- 图像识别（YOLO）和文字识别（OCR）都在手机上完成，应用自身的代码不会上传屏幕内容。
- 安装包含有联网等权限，来自所使用的第三方组件。其中 Google ML Kit 可能会向 Google 发送使用情况和性能统计，详见 [ML Kit 的说明](https://developers.google.com/ml-kit/android-data-disclosure)。

## 工作原理

1. **识别**：同时使用无障碍节点、YOLO 界面元素检测和 ML Kit 文字识别。
2. **融合**：去掉重复的结果，把属于同一个按钮的图标和文字合并。
3. **导航**：把目标连成导航网格，根据推动的方向和力度决定下一个目标。
4. **执行**：确认后，通过无障碍服务完成点击或滑动。

<details>
<summary>查看系统架构图</summary>

![TouchEngine 系统整体架构](docs/architecture/system-architecture-zh-cn.png)

</details>

更多图解：[导航网格构建](docs/architecture/navigation-mesh-construction-zh-cn.png) · [目标传染导航算法](docs/architecture/contagion-navigation-flow-zh-cn.png) · [连续导航状态机](docs/architecture/continuous-navigation-state-machine-zh-cn.jpg) · [融合引擎说明](docs/updates/2026-08-12-fusion-overlap/README.md)

## 自己编译

1. 克隆本仓库，用 Android Studio 打开根目录。
2. 等待 Gradle 同步完成。首次同步需要联网，不用另外安装 Gradle。
3. 连接手机，运行 `app`。

识别模型已包含在仓库的 `app/src/main/assets/yolo/` 中，不需要另外下载。

## 反馈

遇到问题或有建议，欢迎提交 [Issue](https://github.com/yu6339096-creator/android-one-hand-mode/issues)。请写明手机型号、Android 版本和出现问题的应用。上传截图前，请先遮住个人信息。

## 许可证与致谢

本项目使用 [AGPL-3.0](LICENSE) 许可证。你可以自由使用、修改和分发；分发修改版，或用它提供网络服务时，需要以同样的许可证公开源码。

界面识别模型来自 yasirfaizahmed 的 [android_ui_detection_yolov8](https://huggingface.co/yasirfaizahmed/android_ui_detection_yolov8)，基于 [Ultralytics YOLOv8](https://github.com/ultralytics/ultralytics) 训练，本项目只转换了格式。感谢作者公开分享。

文字识别使用的 Google ML Kit 不是开源组件，适用它自己的条款。详见[第三方声明](THIRD_PARTY_NOTICES.md)。
