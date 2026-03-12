# MQTT 调试工具 - 开发者快速参考

## 核心文件位置

### 数据层 (Data Layer)

#### 模型类
```
app/src/main/java/com/lz/demo/data/model/
├── ConnectionConfig.java    // 连接配置实体
├── Subscription.java        // 订阅配置实体
└── MqttMessage.java         // MQTT 消息实体
```

#### 数据库
```
app/src/main/java/com/lz/demo/data/local/
├── AppDatabase.java         // Room 数据库
├── ConnectionDao.java       // 连接配置 DAO
├── SubscriptionDao.java     // 订阅配置 DAO
└── MessageDao.java          // 消息 DAO
```

#### 仓库
```
app/src/main/java/com/lz/demo/data/repository/
├── ConnectionRepository.java
├── SubscriptionRepository.java
└── MessageRepository.java
```

### 业务层 (Business Layer)

#### MQTT 管理
```
app/src/main/java/com/lz/demo/mqtt/
└── MqttManager.java         // MQTT 连接管理器（核心类）
```

#### ViewModel
```
app/src/main/java/com/lz/demo/viewmodel/
├── ConnectionViewModel.java
└── MessageViewModel.java
```

### UI 层 (UI Layer)

#### Fragment
```
app/src/main/java/com/lz/demo/ui/
├── ConnectionFragment.java
├── SubscriptionFragment.java
├── PublishFragment.java
├── MessagesFragment.java
└── SettingsFragment.java
```

#### 布局文件
```
app/src/main/res/layout/
├── activity_main.xml           // 主活动布局
├── fragment_connection.xml     // 连接页面
├── fragment_subscription.xml   // 订阅页面
├── fragment_publish.xml        // 发布页面
├── fragment_messages.xml       // 消息页面
└── fragment_settings.xml       // 设置页面
```

#### 菜单
```
app/src/main/res/menu/
└── bottom_nav_menu.xml      // 底部导航菜单
```

## 关键配置

### build.gradle 依赖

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

### AndroidManifest 权限

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### Application 配置

```java
// MqttApplication.java
public class MqttApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        if (BuildConfig.DEBUG) {
            Timber.plant(new Timber.DebugTree());
        }
    }
}
```

## 核心 API 使用

### MqttManager 主要方法

```java
// 初始化客户端
mqttManager.initClient(ConnectionConfig config);

// 连接
mqttManager.connect(config, new ConnectCallback() {
    void onSuccess();
    void onError(String error);
    void onDisconnected();
});

// 断开连接
mqttManager.disconnect();

// 订阅
mqttManager.subscribe(Subscription subscription);

// 取消订阅
mqttManager.unsubscribe(Subscription subscription);

// 发布消息
mqttManager.publish(topic, payload, qos, retain);

// 检查连接状态
boolean isConnected = mqttManager.isConnected();

// 设置消息监听器
mqttManager.setMessageListener(message -> {
    // 处理接收到的消息
});
```

### ConnectionViewModel 主要方法

```java
// 连接
viewModel.connect(ConnectionConfig config);

// 断开
viewModel.disconnect();

// 订阅
viewModel.subscribe(String topic, int qos);

// 发布
viewModel.publish(String topic, String payload, int qos, boolean retain);

// 保存配置
viewModel.saveConnection(ConnectionConfig config);

// 观察连接状态
LiveData<Integer> connectionState = viewModel.getConnectionState();
// 0=断开，1=连接中，2=已连接

// 观察状态消息
LiveData<String> statusMessage = viewModel.getStatusMessage();
```

### MessageViewModel 主要方法

```java
// 添加消息
viewModel.addMessage(MqttMessage message);

// 加载消息
viewModel.loadMessages(int limit);

// 清空消息
viewModel.clearAllMessages();

// 设置过滤
viewModel.setFilterKeyword(String keyword);

// 获取消息列表
LiveData<List<MqttMessage>> messages = viewModel.getMessages();
```

## 数据库表结构

### connections 表
```sql
CREATE TABLE connections (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT,
    host TEXT,
    port INTEGER,
    clientId TEXT,
    username TEXT,
    password TEXT,
    cleanSession INTEGER,
    timeout INTEGER,
    autoReconnect INTEGER,
    protocol TEXT,
    willTopic TEXT,
    willMessage TEXT,
    willQoS INTEGER,
    willRetain INTEGER
);
```

### subscriptions 表
```sql
CREATE TABLE subscriptions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    topic TEXT,
    qos INTEGER,
    subscribed INTEGER,
    timestamp INTEGER
);
```

### messages 表
```sql
CREATE TABLE messages (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    topic TEXT,
    payload TEXT,
    payloadBytes BLOB,
    qos INTEGER,
    retain INTEGER,
    direction INTEGER,  -- 0=接收，1=发送
    timestamp INTEGER,
    format INTEGER      -- 0=文本，1=十六进制，2=Base64
);
```

## 常用代码片段

### 创建连接配置

```java
ConnectionConfig config = new ConnectionConfig();
config.setName("My Connection");
config.setHost("broker.hivemq.com");
config.setPort(1883);
config.setClientId(ConnectionConfig.generateClientId());
config.setUsername("user");
config.setPassword("pass");
config.setProtocol("tcp");
config.setCleanSession(true);
config.setAutoReconnect(true);
```

### 创建订阅

```java
Subscription subscription = new Subscription();
subscription.setTopic("test/#");
subscription.setQos(1);
subscription.setSubscribed(true);
```

### 创建消息

```java
MqttMessage message = new MqttMessage();
message.setTopic("test/topic");
message.setPayload("Hello MQTT");
message.setQos(1);
message.setRetain(false);
message.setDirection(0);  // 0=接收，1=发送
message.setTimestamp(System.currentTimeMillis());
```

### 观察连接状态

```java
viewModel.getConnectionState().observe(this, state -> {
    switch (state) {
        case 0:
            // 断开
            break;
        case 1:
            // 连接中
            break;
        case 2:
            // 已连接
            break;
    }
});
```

## Fragment 通信

### MainActivity 中的 Fragment 管理

```java
// 显示 Fragment
private void showFragment(int itemId) {
    FragmentTransaction transaction = fragmentManager.beginTransaction();
    hideAllFragments(transaction);
    
    switch (itemId) {
        case R.id.nav_connection:
            if (connectionFragment == null) {
                connectionFragment = new ConnectionFragment();
                transaction.add(R.id.fragment_container, connectionFragment, "connection");
            } else {
                transaction.show(connectionFragment);
            }
            break;
        // ... 其他 Fragment
    }
    transaction.commit();
}
```

## 资源 ID 映射

### 字符串资源
```xml
<string name="app_name">MQTT 调试工具</string>
<string name="nav_connection">连接</string>
<string name="nav_subscription">订阅</string>
<string name="nav_publish">发布</string>
<string name="nav_messages">消息</string>
<string name="nav_settings">设置</string>
```

### 数组资源（Spinner 适配器）
```xml
<string-array name="protocol_arrays">
    <item>tcp://</item>
    <item>ssl://</item>
    <item>ws://</item>
    <item>wss://</item>
</string-array>

<string-array name="qos_arrays">
    <item>0 - 最多一次</item>
    <item>1 - 至少一次</item>
    <item>2 - 仅一次</item>
</string-array>
```

## 调试命令

### Logcat 过滤
```bash
# 查看应用日志
adb logcat -s "MqttManager"
adb logcat -s "ConnectionViewModel"
adb logcat -s "com.lz.demo"

# 查看所有优先级 >= Warning 的日志
adb logcat *:W
```

### 清除应用数据
```bash
adb shell pm clear com.lz.demo
```

### 查看数据库
```bash
adb shell "run-as com.lz.demo ls /data/data/com.lz.demo/databases"
adb pull /data/data/com.lz.demo/databases/mqtt_database
# 用 SQLite Browser 查看
```

## 构建变体

### Debug 版本
- 启用 Timber 日志
- 完整的错误信息
- 未混淆

### Release 版本
- 禁用 Timber 日志
- 代码混淆（如果启用）
- 优化性能

## 测试清单

- [ ] 连接到公共 Broker
- [ ] 保存连接配置
- [ ] 订阅主题
- [ ] 发布消息
- [ ] 接收消息
- [ ] 消息过滤
- [ ] 清空消息
- [ ] 断开重连
- [ ] 自动重连功能
- [ ] 不同 QoS 级别测试
- [ ] 通配符订阅测试
- [ ] 保留消息测试

## 扩展开发建议

### 添加新功能
1. 在 data/model 创建新的实体类
2. 在 data/local 创建对应的 DAO
3. 在 data/repository 创建仓库
4. 在 viewmodel 创建对应的 ViewModel
5. 在 ui 创建 Fragment
6. 在 res/layout 创建布局文件
7. 更新 MainActivity 添加导航项

### 修改现有功能
1. 定位到对应的 ViewModel
2. 修改业务逻辑
3. 更新 UI 绑定
4. 测试功能

## 性能监控

### 内存使用
```java
Runtime runtime = Runtime.getRuntime();
long usedMemory = runtime.totalMemory() - runtime.freeMemory();
```

### 数据库查询优化
- 为常用查询添加索引
- 限制查询结果数量
- 使用异步查询

## 安全建议

1. **不要硬编码敏感信息**
   - 用户名和密码存储在数据库中时应加密
   - 使用 Android Keystore 存储密钥

2. **网络连接**
   - 生产环境使用 SSL/TLS
   - 验证服务器证书

3. **权限最小化**
   - 只申请必要的权限
   - 动态请求危险权限

## 常见问题 FAQ

**Q: 如何修改应用包名？**
A: 重构整个项目的包名，并更新 AndroidManifest 中的 applicationId

**Q: 如何更改最低 SDK 版本？**
A: 修改 build.gradle 中的 minSdk 值

**Q: 如何添加新的语言支持？**
A: 在 res/values-xx/ 目录下创建 strings.xml 文件

**Q: 如何自定义主题颜色？**
A: 修改 res/values/colors.xml 和 res/values/themes.xml
