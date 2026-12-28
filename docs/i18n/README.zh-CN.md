# HearthCycle (Simplified Chinese)

**季节性房屋维护计划、暖通与阳极棒寿命计时器、家电序列号资料夹 — 为业主打造的离线优先年鉴。**

## 核心功能
- **季节性保养轮盘与系统区域年鉴：** 追踪春、夏、秋、冬四季在暖通与空气、管道与水务、屋顶与外墙、电气与安全领域的维护工作。
- **可操作的维护提醒：** 提醒包含精确的滤网与耗材规格（例如 `16x25x1 MERV 11`），并在通知栏中直接提供**标记为完成**和**推迟 7 天**按钮。
- **剩余有效寿命（RUL）仪表盘：** 监控暖气炉、热水器阳极棒、建筑屋顶和排水泵的设备年限、健康状况及预计更换年份。
- **家电规格资料夹与 CSV/JSON 便携导出：** 存储型号、序列号、保修备注，并可随时导出便携的 CSV 或 JSON 备份，零锁定。
- **Jetpack Glance 桌面小组件：** 在 Android 主屏幕上一目了然地查看接下来的 3 项家居维护任务。
- **HearthCycle Pro（可选）：** 解锁 Gemini 2.5 Flash CameraX 铭牌 OCR、多房产家庭云同步、品牌化买家/转售 PDF 住宅服务档案袋以及 10 年 CapEx 预测。

## 隐私保证
- 核心维护追踪、寿命仪表盘、提醒和 CSV/JSON 备份均为 **100% 离线运行**，无广告且无强制注册。
- 可选的 Google 登录和 Firebase 云同步在设置中严格采用自愿加入（Opt-in）机制。

## 从源码构建
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 许可证
Apache License 2.0 — Northfield Software LTD (`maanindersinghsidhu@gmail.com`).
