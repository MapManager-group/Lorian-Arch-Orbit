# 编辑器交互测试

这组测试在真实客户端中模拟鼠标和按键事件，检查色轮分组选择、拖动排序、左键选中、右键删除和中键行为。Fabric 还检查默认建筑配色候选与资源统计提示。

| Minecraft | Fabric | NeoForge |
| --- | --- | --- |
| 26.2 | 需要 Radial 3.1.0+26.2 | 本分支未提供这组交互测试 |
| 26.3 | 需要 Radial 3.2.2+26.3 | 仅测试色轮编辑器 |
| 26.4.1 | 可选装 Radial 3.3.1+26.4.1 | 仅测试色轮编辑器 |

26.2 和 26.3 的 Fabric 测试需要 Radial。26.4.1 可以单独运行色轮编辑器测试，安装 Radial 后还会检查共用按键、独立快捷键以及目标物品与图标的设置。普通游戏均可不安装 Radial。

## 准备环境

1. 使用 JDK 25，在目标版本的仓库根目录运行命令。下文的 `<加载器>` 取 `fabric` 或 `neoforge`。
2. 按表将所需 Radial JAR 放在 `fabric/run/mods/`。检查开发目录中没有其他自动运行的测试模组。
3. 用对应版本的开发客户端新建一个专用单人世界，存档目录设为 `<加载器>/run/saves/lorian-interaction-smoke/`。建议直接选择创造模式。测试会打开这个世界，Fabric 测试可自动切换游戏模式。请勿指向日常存档。

## 运行与结果

按表选择对应命令，分别执行。

```powershell
.\gradlew.bat -I scripts/interaction-smoke/smoke.init.gradle :fabric:runClient
.\gradlew.bat -I scripts/interaction-smoke/smoke.init.gradle :neoforge:runClient
```

脚本会以 1280 × 720 启动客户端。完成后查看控制台中的 `INTERACTION_SMOKE PASS` 或 `INTERACTION_SMOKE FAIL`。在 26.4.1 上测试 Radial 联动时，还应看到 `RADIAL_INTERACTION_SMOKE PASS`。未出现通过标记时，先检查存档名、Radial 版本和第一处异常。若客户端关闭后开发启动器仍未退出，应分别记录交互断言与 Gradle 退出结果。

**退出后移除 `<加载器>/run/mods/lorian-interaction-smoke.jar`**，否则下次启动仍会执行测试。测试类输出到 `integration/interaction/`，不参与普通构建或发行包打包。
