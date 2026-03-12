package com.lz.demo.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;

import com.lz.demo.data.model.ConnectionConfig;
import com.lz.demo.data.model.MqttMessage;
import com.lz.demo.data.model.Subscription;
import com.lz.demo.data.repository.ConnectionRepository;
import com.lz.demo.data.repository.MessageRepository;
import com.lz.demo.mqtt.MqttManager;

import java.util.List;

import timber.log.Timber;

/**
 * 连接管理 ViewModel
 * 处理连接相关的业务逻辑和 UI 数据
 */
public class ConnectionViewModel extends AndroidViewModel {
    
    private static final String TAG = "ConnectionViewModel";
    
    // 仓库
    private ConnectionRepository connectionRepository;
    
    // MQTT 管理器(单例)
    private static MqttManager mqttManager = new MqttManager();
    
    // 连接配置列表
    private LiveData<List<ConnectionConfig>> allConnections;
    
    // 当前连接配置
    private LiveData<ConnectionConfig> currentConnection;
    
    // 连接状态 (0-断开，1-连接中，2-已连接)
    private MutableLiveData<Integer> connectionState = new MutableLiveData<>(0);
    
    // 连接状态消息
    private MutableLiveData<String> statusMessage = new MutableLiveData<>("");
    
    public ConnectionViewModel(@NonNull Application application) {
        super(application);

        Timber.d("【ConnectionViewModel】构造函数被调用");
        
        connectionRepository = new ConnectionRepository(application);

        

        
        // 获取连接配置
        allConnections = connectionRepository.getAllConnections();
        currentConnection = connectionRepository.getCurrentConnection();
    }
    
    /**
     * 设置消息监听器
     * @param listener 消息监听器
     */
    public void setMessageListener(MqttManager.MqttMessageListener listener) {
        Timber.d("【ConnectionViewModel】设置消息监听器");
        mqttManager.setMessageListener(listener);
        Timber.d("【ConnectionViewModel】消息监听器设置完成");
    }

    /**
     * 保存接收到的消息到数据库
     * @param message MQTT 消息
     */
    private void saveReceivedMessage(MqttMessage message) {
        Timber.d("【ConnectionViewModel】收到消息 - 主题：%s, 内容：%s", message.getTopic(), message.getPayload());

        // 使用Application级别的ViewModelProvider获取MessageViewModel
        MessageViewModel messageViewModel = new ViewModelProvider.AndroidViewModelFactory(getApplication())
                .create(MessageViewModel.class);
        Timber.d("【ConnectionViewModel】获取MessageViewModel成功,实例: %s", messageViewModel.hashCode());

        messageViewModel.addMessage(message);
        Timber.d("【ConnectionViewModel】已调用MessageViewModel.addMessage");
    }
    
    /**
     * 初始化客户端
     * @param config 连接配置
     */
    public void initClient(ConnectionConfig config) {
        mqttManager.initClient(config);
    }
    
    /**
     * 连接到 MQTT Broker
     * @param config 连接配置
     */
    public void connect(ConnectionConfig config) {
        Integer currentState = connectionState.getValue();
        if (currentState == 1 || currentState == 2) {
            Timber.w("正在连接或已连接，忽略连接请求");
            return;
        }
        
        connectionState.setValue(1); // 连接中
        statusMessage.setValue("正在连接到 " + config.getHost() + ":" + config.getPort());
        
        mqttManager.connect(config, new MqttManager.ConnectCallback() {
            @Override
            public void onSuccess() {
                connectionState.postValue(2); // 已连接
                statusMessage.postValue("连接成功");
                Timber.d("连接成功");
            }
            
            @Override
            public void onError(String error) {
                connectionState.postValue(0); // 断开
                statusMessage.postValue("连接失败：" + (error != null ? error : "未知错误"));
                Timber.e("连接失败：%s", error);
            }
            
            @Override
            public void onDisconnected() {
                connectionState.postValue(0); // 断开
                statusMessage.postValue("连接已断开");
                Timber.d("连接已断开");
            }
        });
    }
    
    /**
     * 断开连接
     */
    public void disconnect() {
        mqttManager.disconnect();
        connectionState.setValue(0);
        statusMessage.setValue("已断开连接");
    }
    
    /**
     * 订阅主题
     * @param topic 主题
     * @param qos QoS 级别
     */
    public void subscribe(String topic, int qos) {
        if (!isConnected()) {
            statusMessage.postValue("无法订阅：未连接");
            return;
        }
        
        // 创建订阅对象并调用 MqttManager 进行实际订阅
        Subscription subscription = new Subscription(topic, qos);
        mqttManager.subscribe(subscription);
        
        statusMessage.postValue("已订阅主题：" + topic);
        Timber.d("订阅主题：%s (QoS: %d)", topic, qos);
    }
    
    /**
     * 取消订阅
     * @param topic 主题
     */
    public void unsubscribe(String topic) {
        if (!isConnected()) {
            return;
        }
        
        // 创建订阅对象并调用 MqttManager 进行取消订阅
        Subscription subscription = new Subscription(topic, 0);
        mqttManager.unsubscribe(subscription);

        statusMessage.postValue("已取消订阅：" + topic);
        Timber.d("取消订阅：%s", topic);
    }
    
    /**
     * 发布消息
     * @param topic 主题
     * @param payload 消息内容
     * @param qos QoS 级别
     * @param retain 保留标志
     */
    public void publish(String topic, String payload, int qos, boolean retain) {
        if (!isConnected()) {
            statusMessage.setValue("无法发布：未连接");
            return;
        }
        
        mqttManager.publish(topic, payload, qos, retain)
                .thenRun(() -> {
                    Timber.d("消息发布成功");
                    // 保存发送的消息到数据库
                    MqttMessage message = new MqttMessage(topic, payload, qos, retain, 1); // 1表示发送的消息
                    MessageViewModel messageViewModel = new MessageViewModel(getApplication());
                    messageViewModel.addMessage(message);
                })
                .exceptionally(throwable -> {
                    Timber.e(throwable, "消息发布失败");
                    return null;
                });
    }
    
    /**
     * 检查是否已连接
     * @return 连接状态
     */
    public boolean isConnected() {
        return connectionState.getValue() != null && connectionState.getValue() == 2;
    }
    
    /**
     * 保存连接配置
     * @param config 连接配置
     */
    public void saveConnection(ConnectionConfig config) {
        connectionRepository.insert(config, id -> {
            Timber.d("保存连接配置成功，ID: %d", id);
        });
    }
    
    /**
     * 更新连接配置
     * @param config 连接配置
     */
    public void updateConnection(ConnectionConfig config) {
        connectionRepository.update(config);
    }
    
    /**
     * 删除连接配置
     * @param config 连接配置
     */
    public void deleteConnection(ConnectionConfig config) {
        connectionRepository.delete(config);
    }
    
    /**
     * 设置当前连接
     * @param config 连接配置
     */
    public void setCurrentConnection(ConnectionConfig config) {
        connectionRepository.setCurrentConnection(config);
        initClient(config);
    }
    
    // Getters
    
    public LiveData<List<ConnectionConfig>> getAllConnections() {
        return allConnections;
    }
    
    public LiveData<ConnectionConfig> getCurrentConnection() {
        return currentConnection;
    }
    
    public LiveData<Integer> getConnectionState() {
        return connectionState;
    }
    
    public LiveData<String> getStatusMessage() {
        return statusMessage;
    }
    
    public MqttManager getMqttManager() {
        return mqttManager;
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        mqttManager.cleanup();
    }
}
