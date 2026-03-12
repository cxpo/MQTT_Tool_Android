# MQTT 调试工具 - Android 应用

<div align="center">

![MQTT](https://img.shields.io/badge/MQTT-3.1.1-green)
![Platform](https://img.shields.io/badge/platform-Android-blue)
![API](https://img.shields.io/badge/API-21%2B-brightgreen)
![License](https://img.shields.io/badge/license-MIT-orange)

一个功能完善的 Android MQTT 客户端调试工具，用于连接 MQTT 服务器、订阅主题和发布消息。

[快速开始](#快速开始) • [功能特性](#功能特性) • [使用指南](#使用指南) • [文档导航](#文档导航)

</div>

## 项目简介

MQTT 调试工具是一个基于 Android 平台开发的 MQTT 客户端应用，采用 Java 语言和 HiveMQ MQTT Client 库实现。该应用提供了完整的 MQTT 协议支持，包括连接管理、主题订阅、消息发布等功能，是学习和调试 MQTT 应用的理想工具。

### 主要特点

- 🚀 **简单易用** - 简洁的 Material Design 界面，操作直观
- 📱 **功能完整** - 支持连接、订阅、发布、消息查看等核心功能
- 💾 **数据持久化** - 使用 Room 数据库保存配置和历史记录
- 🔒 **安全可靠** - 支持 SSL/TLS 加密连接
- 🌐 **多种协议** - 支持 TCP、SSL、WebSocket 等多种连接方式

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| 语言 | Java 11 | 主要开发语言 |
| 最低 SDK | API 21 | Android 5.0+ |
| 目标 SDK | API 36 | 最新 Android 版本 |
| MQTT 客户端 | HiveMQ 1.3.3 | MQTT 协议实现 |
| 架构模式 | MVVM | 分离关注点 |
| 数据库 | Room 2.5.2 | 本地数据持久化 |
| UI 组件 | Material Components | 现代化界面设计 |
| 日志库 | Timber 5.0.1 | 日志记录工具 |

## 功能特性

### 连接管理
- ✅ 支持配置多个连接并保存
- ✅ 完整的连接参数配置
  - Broker 地址（支持 tcp://, ssl://, ws://, wss://）
  - 端口（默认 1883）
  - 客户端 ID（可自动生成）
  - 用户名和密码（可选）
  - 清除会话（Clean Session）选项
  - 连接超时时间设置
  - 自动重连选项
- ✅ 实时连接状态显示

### 订阅管理
- ✅ 添加订阅（输入主题，选择 QoS）
- ✅ 订阅列表显示
- ✅ 取消订阅功能
- ✅ 接收消息实时显示
- ✅ 消息过滤（按主题关键字）
- ✅ 清空消息列表

### 发布消息
- ✅ 自定义发布主题
- ✅ QoS 级别选择（0, 1, 2）
- ✅ 保留标志（Retain）设置
- ✅ 多行文本输入
- ✅ 消息格式支持（文本/十六进制/Base64）

### 数据存储
- ✅ 使用 Room 数据库持久化存储
- ✅ 连接配置保存
- ✅ 订阅配置保存
- ✅ 消息历史记录

### 其他特性
- ✅ 底部导航栏（连接、订阅、发布、消息、设置）
- ✅ Material Design UI
- ✅ Timber 日志记录
- ✅ LiveData 数据观察
- ✅ 遗嘱消息配置预留
- ✅ WebSocket 连接支持

## 快速开始

### 前置要求

- Android Studio Arctic Fox 或更高版本
- JDK 11 或更高版本
- Android SDK 21+

### 构建步骤

1. **克隆或下载项目**
   ```bash
   git clone <repository-url>
   cd Demo
   ```

2. **同步 Gradle 依赖**
   - 打开 Android Studio
   - 点击 "Sync Project with Gradle Files"

3. **运行应用**
   - 连接 Android 设备或启动模拟器
   - 点击 "Run" 按钮

### 快速测试

1. **连接到公共 Broker**
   - Broker 地址：broker.hivemq.com
   - 端口：1883
   - 协议：tcp://

2. **订阅主题**
   - 主题：test/topic
   - QoS：0

3. **发布消息**
   - 主题：test/topic
   - 消息内容：Hello MQTT!

4. **查看消息**
   - 切换到消息页面查看接收到的消息

## 使用指南

### 创建连接

1. 打开应用，默认进入"连接"页面
2. 填写连接配置：
   - 连接名称（自定义）
   - Broker 地址（例如：broker.hivemq.com）
   - 端口（默认 1883）
   - 客户端 ID（可自动生成）
   - 用户名和密码（如果需要认证）
3. 选择协议类型（tcp/ssl/ws/wss）
4. 勾选"清除会话"和"自动重连"选项
5. 点击"保存配置"保存连接信息
6. 点击"连接"按钮连接到 MQTT Broker

### 订阅主题

1. 切换到"订阅"页面
2. 输入要订阅的主题（支持通配符 # 和 +）
3. 选择 QoS 级别（0, 1, 2）
4. 点击"订阅"按钮
5. 订阅成功后会显示在订阅列表中

### 发布消息

1. 切换到"发布"页面
2. 输入发布主题
3. 选择 QoS 级别
4. 输入消息内容（支持多行文本）
5. 勾选"保留"选项（如果需要）
6. 点击"发布"按钮

### 查看消息

1. 切换到"消息"页面
2. 查看所有接收和发送的消息
3. 使用过滤框按主题筛选消息
4. 点击"清空消息"清除所有消息记录

## 项目结构

```
app/src/main/java/com/lz/demo/
├── data/
│   ├── local/          # 本地数据库（DAO, Database）
│   ├── model/          # 数据模型
│   └── repository/     # 仓库类
├── mqtt/
│   └── MqttManager.java    # MQTT 连接管理器
├── ui/                # Fragment（UI 页面）
├── viewmodel/         # ViewModel
├── MainActivity.java  # 主活动
└── MqttApplication.java   # Application 类
```

## 文档导航

### 📚 文档列表

#### 新手入门必读

1. **[QUICK_START.md](QUICK_START.md)** - ⭐⭐⭐⭐⭐
   - **适合人群**: 所有用户
   - **内容**: 快速启动指南，5 分钟内运行应用
   - **阅读时间**: 5 分钟

2. **[MQTT_TOOL_README.md](MQTT_TOOL_README.md)** - ⭐⭐⭐⭐⭐
   - **适合人群**: 所有用户
   - **内容**: 项目介绍、功能特性、构建说明
   - **阅读时间**: 10 分钟

#### 使用指南

3. **[USAGE_GUIDE.md](USAGE_GUIDE.md)** - ⭐⭐⭐⭐
   - **适合人群**: 普通用户、测试人员
   - **内容**: 详细使用方法、测试场景、代码示例
   - **阅读时间**: 20 分钟

#### 开发文档

4. **[DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md)** - ⭐⭐⭐⭐⭐
   - **适合人群**: 开发者、二次开发人员
   - **内容**: 代码结构、API 参考、扩展开发指南
   - **阅读时间**: 30 分钟

5. **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - ⭐⭐⭐
   - **适合人群**: 项目经理、技术负责人
   - **内容**: 项目总结、技术栈、完成情况
   - **阅读时间**: 15 分钟

## 🎯 根据需求选择文档

| 我想... | 推荐文档 |
|---------|----------|
| 快速运行这个应用 | [QUICK_START.md](QUICK_START.md) |
| 了解这个项目有哪些功能 | [MQTT_TOOL_README.md](MQTT_TOOL_README.md) |
| 学习如何使用这个工具 | [USAGE_GUIDE.md](USAGE_GUIDE.md) |
| 修改代码或添加新功能 | [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) |
| 了解项目的整体情况 | [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) |

## 📖 文档详细说明

### QUICK_START.md
**包含内容**:
- 第一步：同步项目
- 第二步：构建项目
- 第三步：运行应用
- 第四步：测试基本功能
- 常见问题解决
- 快速测试脚本

**你将学会**:
- 如何在 5 分钟内让应用跑起来
- 如何测试基本功能
- 如何解决常见问题

---

### MQTT_TOOL_README.md
**包含内容**:
- 功能特性详解
- 技术栈说明
- 项目结构
- 构建说明
- 使用指南
- 注意事项
- 故障排除

**你将学会**:
- 项目的完整功能
- 使用的技术和架构
- 如何构建和打包
- 日常使用方法

---

### USAGE_GUIDE.md
**包含内容**:
- 快速开始教程
- 连接公共 Broker
- 测试场景（5 个场景）
- 代码示例
- 高级功能示例
- 性能优化建议
- 调试技巧

**你将学会**:
- 各种使用场景
- 如何进行 QoS 测试
- 如何编写测试代码
- 调试和优化技巧

---

### DEVELOPER_GUIDE.md
**包含内容**:
- 核心文件位置
- 关键配置说明
- 核心 API 使用
- 数据库表结构
- 常用代码片段
- Fragment 通信
- 调试命令
- 扩展开发建议

**你将学会**:
- 完整的代码结构
- 如何使用核心 API
- 如何进行二次开发
- 调试和监控方法

---

### PROJECT_SUMMARY.md
**包含内容**:
- 项目概述
- 已完成功能清单
- 技术栈详情
- 项目结构
- 关键特性说明
- 后续开发建议
- 代码质量说明

**你将学会**:
- 项目的整体状况
- 功能完成度
- 技术选型理由
- 未来发展方向

## 🔍 快速查找表

| 问题 | 查看文档 | 章节 |
|------|---------|------|
| 如何运行应用？ | QUICK_START.md | 第一步至第三步 |
| 如何连接 Broker？ | USAGE_GUIDE.md | 快速开始 |
| 如何订阅主题？ | USAGE_GUIDE.md | 测试场景 1 |
| 如何发布消息？ | USAGE_GUIDE.md | 测试场景 1 |
| 代码结构是怎样的？ | DEVELOPER_GUIDE.md | 核心文件位置 |
| 如何使用 API？ | DEVELOPER_GUIDE.md | 核心 API 使用 |
| 有哪些功能？ | MQTT_TOOL_README.md | 功能特性 |
| 使用什么技术？ | PROJECT_SUMMARY.md | 技术栈 |
| 如何调试？ | USAGE_GUIDE.md | 调试技巧 |
| 如何扩展功能？ | DEVELOPER_GUIDE.md | 扩展开发建议 |
| 连接参数默认值在哪里设置？ | ConnectionConfig.java | 构造函数 |
| 如何配置 SSL/TLS 连接？ | USAGE_GUIDE.md | SSL/TLS 加密连接 |
| 如何使用通配符订阅？ | USAGE_GUIDE.md | 通配符订阅 |
| 如何测试 QoS 级别？ | USAGE_GUIDE.md | QoS 测试 |

## 📚 推荐阅读顺序

### 对于普通用户
1. [QUICK_START.md](QUICK_START.md) - 快速启动应用
2. [MQTT_TOOL_README.md](MQTT_TOOL_README.md) - 了解功能特性
3. [USAGE_GUIDE.md](USAGE_GUIDE.md) - 学习使用方法

### 对于开发者
1. [QUICK_START.md](QUICK_START.md) - 快速启动应用
2. [MQTT_TOOL_README.md](MQTT_TOOL_README.md) - 了解功能特性
3. [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) - 深入代码结构
4. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - 了解项目整体

### 对于技术经理
1. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - 了解项目整体
2. [MQTT_TOOL_README.md](MQTT_TOOL_README.md) - 了解功能特性
3. [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) - 深入技术细节（选读）

## 💡 使用技巧

### 高效查找
- 使用 Ctrl+F（或 Cmd+F）在文档中搜索关键词
- 查看目录快速定位需要的章节
- 注意文档中的代码示例

### 学习路径
1. 先让应用跑起来
2. 熟悉基本功能
3. 深入理解架构
4. 尝试修改和扩展

### 问题解决
1. 先查看对应文档的故障排除章节
2. 搜索 Logcat 日志
3. 检查代码实现
4. 参考示例代码

### 常用命令

#### 清理项目
```bash
./gradlew clean
```

#### 重新构建
```bash
./gradlew build
```

#### 生成 APK
```bash
./gradlew assembleDebug
```

#### 查看日志
```bash
adb logcat | grep "com.lz.demo"
```

## 🆘 获取帮助

如果文档没有解决你的问题：

1. **检查日志**
   ```bash
   adb logcat | grep "com.lz.demo"
   ```

2. **清理重建**
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

3. **查看示例**
   - 参考文档中的代码示例
   - 查看项目中已有的实现

4. **常见问题**

### 连接失败
1. 检查网络连接
2. 确认 Broker 地址和端口正确
3. 确认防火墙允许 MQTT 端口通过
4. 查看 Logcat 日志获取详细错误信息

### 收不到消息
1. 确认已成功订阅主题
2. 检查主题名称是否匹配（区分大小写）
3. 确认 QoS 级别设置正确
4. 查看 Logcat 日志

### 应用崩溃
1. 清理并重建项目
2. 检查 Logcat 获取堆栈跟踪
3. 确保设备满足最低 SDK 要求

## 📝 文档更新

本文档会随着项目发展持续更新，请关注变更日志。

---

**最后更新**: 2026 年 3 月 12 日
**文档版本**: 2.0
**维护者**: 项目开发团队

## 📄 许可证

本项目仅供学习和参考使用。

## 🙏 致谢

感谢使用以下优秀开源库：
- [HiveMQ MQTT Client](https://github.com/hivemq/hivemq-mqtt-client)
- [Material Design Components](https://material.io/develop/android)
- [Room Persistence Library](https://developer.android.com/topic/libraries/architecture/room)
- [Timber](https://github.com/JakeWharton/timber)

祝你使用愉快！如有任何问题，请参考对应文档章节。
