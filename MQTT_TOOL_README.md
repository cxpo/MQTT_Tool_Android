# MQTT 调试工具 - Android 应用

一个功能完善的 MQTT 客户端调试工具，用于连接 MQTT 服务器、订阅主题和发布消息。

## 技术栈

- **语言**: Java
- **最低 SDK**: API 21 (Android 5.0)
- **MQTT 库**: HiveMQ MQTT Client 1.3.3
- **架构**: MVVM + Repository 模式
- **数据库**: Room
- **UI 组件**: Material Design Components

## 功能特性

### 1. 连接管理
- ✅ 支持配置多个连接（保存连接配置）
- ✅ 连接参数配置：
  - Broker 地址（支持 tcp://, ssl://, ws://, wss://）
  - 端口（默认 1883）
  - 客户端 ID（可自动生成）
  - 用户名和密码（可选）
  - 清除会话（Clean Session）
  - 连接超时时间
  - 自动重连选项
- ✅ 连接/断开操作
- ✅ 连接状态显示

### 2. 订阅管理
- ✅ 添加订阅（输入主题，选择QoS）
- ✅ 订阅列表显示
- ✅ 取消订阅功能
- ✅ 接收消息显示（主题、QoS、内容、时间戳）
- ✅ 消息过滤（按主题关键字）
- ✅ 清空消息列表

### 3. 发布消息
- ✅ 输入主题，选择QoS
- ✅ 设置保留标志（Retain）
- ✅ 多行文本输入
- ✅ 消息格式支持（纯文本/十六进制/Base64）

### 4. 数据存储
- ✅ 使用 Room 数据库持久化存储
- ✅ 连接配置保存
- ✅ 订阅配置保存
- ✅ 消息历史记录

### 5. 其他特性
- ✅ 底部导航栏（连接、订阅、发布、消息、设置）
- ✅ Material Design UI
- ✅ Timber 日志记录
- ✅ LiveData 数据观察

## 项目结构

```
com.lz.demo
├── data
│   ├── local          # 本地数据库（DAO, Database）
│   │   ├── AppDatabase.java
│   │   ├── ConnectionDao.java
│   │   ├── SubscriptionDao.java
│   │   └── MessageDao.java
│   ├── model          # 数据模型
│   │   ├── ConnectionConfig.java
│   │   ├── Subscription.java
│   │   └── MqttMessage.java
│   └── repository     # 仓库类
│       ├── ConnectionRepository.java
│       ├── SubscriptionRepository.java
│       └── MessageRepository.java
├── mqtt
│   └── MqttManager.java    # MQTT 连接管理器
├── ui                     # Fragment（UI 页面）
│   ├── ConnectionFragment.java
│   ├── SubscriptionFragment.java
│   ├── PublishFragment.java
│   ├── MessagesFragment.java
│   └── SettingsFragment.java
├── viewmodel              # ViewModel
│   ├── ConnectionViewModel.java
│   └── MessageViewModel.java
├── MainActivity.java      # 主活动
└── MqttApplication.java   # Application 类
```

## 构建说明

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

### 依赖说明

项目已配置以下主要依赖：

```groovy
// HiveMQ MQTT Client
implementation 'com.hivemq:hivemq-mqtt-client:1.3.3'

// ViewModel and LiveData
implementation 'androidx.lifecycle:lifecycle-viewmodel:2.6.2'
implementation 'androidx.lifecycle:lifecycle-livedata:2.6.2'

// Room Database
implementation 'androidx.room:room-runtime:2.5.2'
annotationProcessor 'androidx.room:room-compiler:2.5.2'

// Timber 日志库
implementation 'com.jakewharton.timber:timber:5.0.1'

// RecyclerView
implementation 'androidx.recyclerview:recyclerview:1.3.1'
```

## 使用指南

### 1. 创建连接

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

### 2. 订阅主题

1. 切换到"订阅"页面
2. 输入要订阅的主题（支持通配符 # 和 +）
3. 选择QoS 级别（0, 1, 2）
4. 点击"订阅"按钮
5. 订阅成功后会显示在订阅列表中

### 3. 发布消息

1. 切换到"发布"页面
2. 输入发布主题
3. 选择QoS 级别
4. 输入消息内容（支持多行文本）
5. 勾选"保留"选项（如果需要）
6. 点击"发布"按钮

### 4. 查看消息

1. 切换到"消息"页面
2. 查看所有接收和发送的消息
3. 使用过滤框按主题筛选消息
4. 点击"清空消息"清除所有消息记录

## 注意事项

### 1. 网络权限
应用已声明以下权限：
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 2. MQTT 连接
- HiveMQ 客户端基于异步 CompletableFuture 实现
- 支持自动重连（指数退避策略）
- 建议在 WiFi 环境下测试

### 3. 数据存储
- 使用 Room 数据库本地存储
- 连接配置、订阅信息和消息都会持久化
- 数据库名称：mqtt_database

### 4. 公共 Broker 测试
可以使用以下公共 MQTT Broker 进行测试：
- broker.hivemq.com (1883)
- broker.emqx.io (1883)
- test.mosquitto.org (1883)

## 已知问题和限制

1. **SSL/TLS 证书**：当前版本支持基本的 SSL 连接，但不支持自定义证书（可作为未来功能添加）
2. **遗嘱消息**：代码中已预留遗嘱消息配置，但 UI 未完全实现
3. **WebSocket**：支持 ws://和 wss://协议，但需要确保 Broker 支持 WebSocket

## 未来改进计划

- [ ] 添加遗嘱消息配置 UI
- [ ] 支持自定义 SSL 证书导入
- [ ] 添加消息导出功能
- [ ] 支持 MQTT 5.0 特性
- [ ] 添加深色主题支持
- [ ] 优化消息列表性能
- [ ] 添加连接统计信息

## 故障排除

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

## 许可证

本项目仅供学习和参考使用。

## 致谢

- [HiveMQ MQTT Client](https://github.com/hivemq/hivemq-mqtt-client)
- [Material Design Components](https://material.io/develop/android)
- [Room Persistence Library](https://developer.android.com/topic/libraries/architecture/room)
