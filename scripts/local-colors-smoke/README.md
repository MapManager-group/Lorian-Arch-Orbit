# 本地配色资源重载测试

此测试适用于 Minecraft 26.2、26.3、26.4.1 的 Fabric 和 NeoForge 开发客户端。它会临时启用测试资源包，验证[本地配色](../../docs/HUEBLOCKS.md)是否跟随资源变化。无需进入世界或安装 Radial。

## 准备与启动

使用 JDK 25，在目标版本的仓库根目录执行。下文的 `<加载器>` 取 `fabric` 或 `neoforge`。先检查开发目录中没有其他自动运行的测试模组，且 `<加载器>/run/resourcepacks/lorian-local-smoke/` 未被其他资源包占用。脚本会拒绝覆盖同名的无关资源包。

按加载器分别运行以下命令。

```powershell
.\gradlew.bat -I scripts/local-colors-smoke/smoke.init.gradle :fabric:runClient
.\gradlew.bat -I scripts/local-colors-smoke/smoke.init.gradle :neoforge:runClient
```

## 测试内容

1. 等第一次本地扫描完成后，记录初始资源包选择和石头纹理颜色。
2. 启用测试包，检查石头变红、新命名空间中的蓝色纹理可用，以及泥土模型的北面旋转后朝东。
3. 保持包名和文件路径不变，将石头纹理改为绿色，重载后检查缓存是否更新。
4. 恢复原资源包选择并重载。石头应恢复初始颜色，测试纹理应从候选中消失。

控制台输出 `LOCAL_COLOR_SMOKE PASS` 表示断言全部通过。出现 `LOCAL_COLOR_SMOKE FAIL` 时查看随后的异常。若客户端关闭后启动器仍在运行，分别记录断言与 Gradle 退出结果。颜色计算、缓存失效和异步扫描的单元测试见 `LocalHueTest`。

## 退出后清理

从 `<加载器>/run/mods/` 移除 `lorian-local-smoke.jar`，避免下次启动重复执行。确认原资源包选择已恢复，再清理本次生成的 `lorian-local-smoke` 测试包。编译输出位于 `integration/local-colors/`，测试代码不进入发行包。
