# 快速启动指南

## 第一步：同步项目

1. 打开 Android Studio
2. 选择 "Open an Existing Project"
3. 选择 `G:\AndroidCode\Demo` 目录
4. 等待 Gradle 同步完成

## 第二步：构建项目

如果同步后没有自动构建，手动执行：
```bash
./gradlew build
```

或在 Android Studio 中点击 Build → Make Project

## 第三步：运行应用

### 方式一：使用模拟器
1. 打开 Device Manager
2. 创建一个新的虚拟设备（如果还没有）
   - 推荐：Pixel 5, API 30 或更高
3. 启动模拟器
4. 点击 Run 按钮（绿色三角形）

### 方式二：使用真机
1. 启用开发者选项和 USB 调试
2. 通过 USB 连接电脑
3. 点击 Run 按钮
4. 选择你的设备

## 第四步：测试基本功能

### 测试连接
1. 应用启动后，默认进入"连接"页面
2. 使用默认配置（broker.hivemq.com:1883）
3. 点击"连接"按钮
4. 观察状态变为"已连接"

### 测试订阅
1. 点击底部导航栏的"订阅"
2. 输入主题：`test/topic`
3. QoS 选择：0
4. 点击"订阅"

### 测试发布
1. 点击底部导航栏的"发布"
2. 输入主题：`test/topic`
3. 输入消息：`Hello MQTT!`
4. 点击"发布"

### 查看消息
1. 点击底部导航栏的"消息"
2. 应该能看到刚才发布的消息

## 常见问题解决

### 问题 1: Gradle 同步失败

**错误信息**: Could not resolve all dependencies

**解决方法**:
```bash
# 清理并重新构建
./gradlew clean
./gradlew build --refresh-dependencies
```

或在 Android Studio 中：
File → Invalidate Caches / Restart

### 问题 2: 找不到符号或类

**原因**: 依赖下载不完整

**解决方法**:
1. 删除 `.gradle` 文件夹
2. 重新同步 Gradle
3. 检查网络连接

### 问题 3: 运行时崩溃

**检查 Logcat**:
```
adb logcat | grep "com.lz.demo"
```

**常见原因**:
- Room 数据库初始化失败
- MQTT 客户端初始化异常
- 空指针异常

### 问题 4: 无法连接到 Broker

**排查步骤**:
1. 检查网络连接
2. 尝试更换 Broker（如 broker.emqx.io）
3. 查看 Logcat 中的详细错误
4. 确认防火墙设置

## 快速测试脚本

### 使用 mosquitto_pub/sub 测试

如果你安装了 mosquitto 工具，可以在命令行测试：

**终端 1 - 订阅**:
```bash
mosquitto_sub -h broker.hivemq.com -t "test/topic" -v
```

**终端 2 - 发布**:
```bash
mosquitto_pub -h broker.hivemq.com -t "test/topic" -m "Hello from CLI"
```

同时在 App 中也能看到这条消息！

## 开发环境检查清单

在开始之前，确保：

- [x] Android Studio 已安装（推荐最新稳定版）
- [x] JDK 11 或更高版本已安装
- [x] Android SDK 已安装
- [x] 网络连接正常
- [x] 有足够的磁盘空间（至少 2GB）

## 下一步

项目运行成功后，你可以：

1. 阅读 `USAGE_GUIDE.md` 了解详细使用方法
2. 阅读 `DEVELOPER_GUIDE.md` 了解代码结构
3. 修改代码添加自己的功能
4. 优化 UI 和用户体验

## 获取帮助

如果遇到问题：

1. 查看 Logcat 日志获取详细错误信息
2. 检查 `MQTT_TOOL_README.md` 中的故障排除部分
3. 清理并重建项目
4. 检查所有依赖是否正确下载

## 快捷操作

### 清理项目
```bash
./gradlew clean
```

### 重新构建
```bash
./gradlew rebuild
```

### 查看依赖树
```bash
./gradlew app:dependencies
```

### 生成 APK
```bash
./gradlew assembleDebug
```

APK 位置：`app/build/outputs/apk/debug/app-debug.apk`

---

祝你好运！开始你的 MQTT 之旅吧！ 🚀
