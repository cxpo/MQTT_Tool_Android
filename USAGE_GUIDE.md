# MQTT 调试工具 - 使用指南和测试示例

## 快速开始

### 1. 连接到公共 MQTT Broker

推荐使用以下公共 Broker 进行测试：

#### HiveMQ Public Broker
```
Broker 地址：broker.hivemq.com
端口：1883
协议：tcp://
客户端 ID: 自动生成
清除会话：是
自动重连：是
```

#### EMQX Public Broker
```
Broker 地址：broker.emqx.io
端口：1883
协议：tcp://
```

#### Eclipse Mosquitto
```
Broker 地址：test.mosquitto.org
端口：1883
协议：tcp://
```

### 2. 基本使用流程

1. **创建连接** → 2. **订阅主题** → 3. **发布消息** → 4. **查看消息**

## 测试场景

### 场景 1: 基础消息收发

#### 步骤：
1. 连接到 `broker.hivemq.com:1883`
2. 订阅主题：`test/topic`
3. 在另一个设备/客户端上，向 `test/topic` 发布消息 "Hello MQTT"
4. 在消息页面查看接收到的消息

### 场景 2: QoS 测试

#### QoS 0 (At most once)
- 订阅主题：`qos/test`，选择QoS 0
- 发布消息到 `qos/test`，QoS 选择 0
- 观察消息传递（可能丢失，但速度快）

#### QoS 1 (At least once)
- 订阅主题：`qos/test`，选择QoS 1
- 发布消息到 `qos/test`，QoS 选择 1
- 观察消息传递（至少收到一次，可能重复）

#### QoS 2 (Exactly once)
- 订阅主题：`qos/test`，选择QoS 2
- 发布消息到 `qos/test`，QoS 选择 2
- 观察消息传递（仅收到一次，无重复）

### 场景 3: 通配符订阅

#### 多级通配符 #
```
订阅主题：sensors/#
```
将收到所有以 `sensors/` 开头的主题消息：
- sensors/temperature
- sensors/humidity/room1
- sensors/pressure/floor/2

#### 单级通配符 +
```
订阅主题：sensors/+/temperature
```
将收到匹配的消息：
- sensors/room1/temperature ✅
- sensors/room2/temperature ✅
- sensors/room1/humidity ❌

### 场景 4: 保留消息 (Retain)

1. 发布消息到 `home/status`，内容："online"，勾选"保留"
2. 断开连接
3. 重新订阅 `home/status`
4. 立即收到最后一条保留消息："online"

### 场景 5: 多客户端通信

使用两个设备或客户端：

**客户端 A:**
1. 连接 Broker
2. 订阅主题：`chat/userA`

**客户端 B:**
1. 连接 Broker
2. 订阅主题：`chat/userB`
3. 向 `chat/userA` 发布消息

**客户端 A:**
- 收到来自 `chat/userA` 的消息

## 代码示例

### Java 代码中使用 MqttManager

```java
// 获取 ViewModel
ConnectionViewModel viewModel = new ViewModelProvider(activity)
    .get(ConnectionViewModel.class);

// 创建连接配置
ConnectionConfig config = new ConnectionConfig();
config.setName("测试连接");
config.setHost("broker.hivemq.com");
config.setPort(1883);
config.setClientId("android_test_" + System.currentTimeMillis());
config.setProtocol("tcp");
config.setCleanSession(true);
config.setAutoReconnect(true);

// 设置当前连接并连接
viewModel.setCurrentConnection(config);
viewModel.connect(config);

// 观察连接状态
viewModel.getConnectionState().observe(this, state -> {
    switch (state) {
        case 0: // 断开
            Log.d("Connection", "Disconnected");
            break;
        case 1: // 连接中
            Log.d("Connection", "Connecting...");
            break;
        case 2: // 已连接
            Log.d("Connection", "Connected!");
            break;
    }
});

// 订阅主题
viewModel.subscribe("test/topic", 1);

// 发布消息
viewModel.publish("test/topic", "Hello MQTT", 1, false);
```

### 监听接收到的消息

```java
// 在 ViewModel 中设置消息监听器
MqttManager mqttManager = viewModel.getMqttManager();
mqttManager.setMessageListener(message -> {
    // message 包含：topic, payload, qos, retain, timestamp
    String topic = message.getTopic();
    String payload = message.getPayload();
    int qos = message.getQos();
    long time = message.getTimestamp();
    
    Log.d("Message", "收到消息：" + topic + " - " + payload);
    
    // 保存到数据库
    MessageViewModel messageViewModel = ...;
    messageViewModel.addMessage(message);
});
```

### 自定义消息格式

```java
// 文本格式（默认）
message.setFormat(0);
String text = message.getDisplayPayload();

// 十六进制格式
message.setFormat(1);
String hex = message.getDisplayPayload();
// 输出：48 65 6C 6C 6F 20 4D 51 54 54

// Base64 格式
message.setFormat(2);
String base64 = message.getDisplayPayload();
// 输出：SGVsbG8gTVFUVA==
```

## 高级功能示例

### 遗嘱消息 (Last Will and Testament)

```java
ConnectionConfig config = new ConnectionConfig();
config.setWillTopic("client/status");
config.setWillMessage("offline");
config.setWillQoS(1);
config.setWillRetain(true);

// 当客户端异常断开时，Broker 会自动发布这条消息
```

### SSL/TLS 加密连接

```java
ConnectionConfig config = new ConnectionConfig();
config.setHost("secure-broker.com");
config.setPort(8883);
config.setProtocol("ssl");

// 注意：如果使用自签名证书，需要额外配置
```

### WebSocket 连接

```java
ConnectionConfig config = new ConnectionConfig();
config.setHost("broker.com");
config.setPort(8000); // WebSocket 端口
config.setProtocol("ws");

// 或安全的 WebSocket
config.setProtocol("wss");
config.setPort(8001);
```

## 常见问题排查

### 1. 连接超时
```
症状：连接一直显示"连接中..."
解决：
- 检查网络连接
- 确认 Broker 地址和端口正确
- 尝试使用 ping 命令测试连通性
- 查看 Logcat 中的详细错误日志
```

### 2. 订阅失败
```
症状：点击订阅没有反应
解决：
- 确认已成功连接到 Broker
- 检查主题格式是否正确
- 查看是否有权限订阅该主题
```

### 3. 收不到消息
```
症状：已订阅但收不到消息
解决：
- 确认主题名称完全匹配（区分大小写）
- 检查通配符使用是否正确
- 确认发布者使用的 QoS 级别
- 查看 Logcat 日志
```

### 4. 消息乱码
```
症状：收到的消息内容显示为乱码
解决：
- 确认编码格式（默认 UTF-8）
- 如果是二进制数据，切换到十六进制视图
- 检查发送端和接收端的编码一致性
```

## 性能优化建议

### 1. 消息数量限制
```java
// 限制本地存储的消息数量
int MAX_MESSAGES = 500;
messageRepository.getRecentMessages(MAX_MESSAGES, callback);
```

### 2. 批量操作
```java
// 避免频繁写入数据库
// 可以积累一定数量的消息后批量插入
List<MqttMessage> batch = new ArrayList<>();
// ... 添加消息
for (MqttMessage msg : batch) {
    messageRepository.insert(msg, null);
}
```

### 3. 自动滚动控制
```java
// 消息列表自动滚动到最新
recyclerView.scrollToPosition(messages.size() - 1);
```

## 调试技巧

### 1. 启用详细日志
```java
// 在 MqttApplication.java 中
if (BuildConfig.DEBUG) {
    Timber.plant(new Timber.DebugTree());
}
```

### 2. 查看网络流量
```bash
# 使用 adb 抓取网络包
adb shell tcpdump -i any -s 0 -w /sdcard/mqtt.pcap
# 然后用 Wireshark 分析
```

### 3. 监控连接状态
```java
// 在 ViewModel 中添加状态监听
mqttManager.getClientState();
```

## 最佳实践

1. **连接管理**
   - 使用有意义的客户端 ID
   - 启用自动重连
   - 合理设置超时时间

2. **主题设计**
   - 使用层次化的主题结构
   - 避免过长的主题名称
   - 合理使用通配符

3. **QoS 选择**
   - 非关键数据使用 QoS 0
   - 重要数据使用 QoS 1
   - 关键业务数据使用 QoS 2

4. **消息大小**
   - 保持消息简洁
   - 大数据考虑分片
   - 避免频繁发送大消息

5. **资源管理**
   - 及时清理不需要的订阅
   - 定期清理历史消息
   - 断开连接时释放资源
