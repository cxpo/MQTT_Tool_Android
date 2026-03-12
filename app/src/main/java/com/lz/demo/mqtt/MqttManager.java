package com.lz.demo.mqtt;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.MqttClientState;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;

import com.lz.demo.data.model.ConnectionConfig;
import com.lz.demo.data.model.MqttMessage;
import com.lz.demo.data.model.Subscription;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import timber.log.Timber;

/**
 * MQTT连接管理器
 * 封装 HiveMQ MQTT客户端，提供连接、订阅、发布和消息接收等功能
 * 使用异步API实现消息接收，支持全局消息回调
 */
public class MqttManager {
    
    private static final String TAG = "MqttManager";
    
    // MQTT 客户端（使用异步 API）
    private Mqtt3AsyncClient mqttClient;
        
    // 当前连接配置
    private ConnectionConfig currentConfig;
        
    // 消息接收监听器
    private MqttMessageListener messageListener;
        
    // 保存已订阅的主题列表，用于重连后重新订阅
    private final List<Subscription> subscriptions = new ArrayList<>();
    
    // 消息接收相关
    // 消息接收功能已集成到subscribe方法中

    


    /**
     * MQTT 消息监听接口
     */
    public interface MqttMessageListener {
        void onMessageReceived(MqttMessage message);
    }
    
    /**
     * 设置消息接收监听器
     * @param listener 消息监听器
     */
    public void setMessageListener(MqttMessageListener listener) {
        this.messageListener = listener;
    }
    
    /**
     * 初始化 MQTT客户端
     * @param config 连接配置
     */
    public void initClient(ConnectionConfig config) {
        this.currentConfig = config;
            
        try {
            // 构建客户端（使用异步 API）
            mqttClient = MqttClient.builder()
                    .useMqttVersion3()
                    .identifier(config.getClientId())
                    .serverHost(config.getHost())
                    .serverPort(config.getPort())
                    .buildAsync();
                
            // 设置消息监听器 - 这会在每次订阅时自动应用

                
            Timber.d("MQTT 客户端初始化完成：%s:%d", config.getHost(), config.getPort());
        } catch (Exception e) {
            Timber.e(e, "初始化 MQTT 客户端失败");
        }
    }
        
    /**
     * 处理接收到的消息
     */
    private void handleReceivedMessage(MqttMessage message) {
        Timber.d("收到消息 - 主题：%s, 内容：%s", message.getTopic(), message.getPayload());
        // 这里可以进一步处理，比如保存到数据库或通知 UI
    }
    
    /**
     * 连接到 MQTT Broker
     * @param config 连接配置
     * @param listener 连接结果回调
     */
    public void connect(ConnectionConfig config, ConnectCallback listener) {
        if (mqttClient == null) {
            initClient(config);
        }
        
        this.currentConfig = config;
        
        // 使用异步API执行连接
        mqttClient.connectWith()
                .simpleAuth()
                .username(config.getUsername())
                .password(config.getPassword() != null ? config.getPassword().getBytes() : null)
                .applySimpleAuth()
                .send()
                .whenComplete((connAck, throwable) -> {
                    if (throwable != null) {
                        Timber.e(throwable, "连接失败：%s", throwable.getMessage());
                        if (listener != null) {
                            listener.onError(throwable.getMessage());
                        }
                    } else {
                        Timber.d("连接成功");
                        if (listener != null) {
                            listener.onSuccess();
                        }
                        // 连接成功后重新订阅之前的主题
                        resubscribe();
                    }
                });
    }
    
    /**
     * 断开 MQTT连接
     */
    public void disconnect() {
        if (mqttClient != null && mqttClient.getState() == MqttClientState.CONNECTED) {
            try {
                mqttClient.disconnect().get();
                Timber.d("MQTT 断开连接成功");
            } catch (Exception e) {
                Timber.e(e, "断开连接失败");
            }
        }
        
        // 清空订阅列表
        subscriptions.clear();
        
        // 消息接收功能已集成到subscribe方法中
        
        // 通知监听器已断开
        if (messageListener != null) {
            Timber.d("连接已断开");
        }
    }
    
    /**
     * 订阅主题
     * @param subscription 订阅配置
     */
    public void subscribe(Subscription subscription) {
        if (!isConnected()) {
            Timber.w("无法订阅：未连接到 MQTT Broker");
            return;
        }
        
        try {
            // 阻塞式 API 的订阅方式
            mqttClient.subscribeWith()
                    .topicFilter(subscription.getTopic())
                    .qos(MqttQos.fromCode(subscription.getQos()))
                    .callback(publish -> {
                        Timber.d("【MqttManager】收到MQTT消息 - 主题：%s", publish.getTopic());

                        // 创建MqttMessage对象
                        MqttMessage message = new MqttMessage();
                        message.setTopic(publish.getTopic().toString());
                        message.setPayload(new String(publish.getPayloadAsBytes(), StandardCharsets.UTF_8));
                        message.setQos(publish.getQos().getCode());
                        message.setRetain(publish.isRetain());
                        message.setDirection(0); // 0表示接收的消息

                        Timber.d("【MqttManager】消息对象创建完成 - 主题：%s, 内容：%s", message.getTopic(), message.getPayload());

                        // 通知监听器
                        if (messageListener != null) {
                            Timber.d("【MqttManager】调用messageListener.onMessageReceived");
                            messageListener.onMessageReceived(message);
                            Timber.d("【MqttManager】messageListener.onMessageReceived调用完成");
                        } else {
                            Timber.w("【MqttManager】messageListener为null，无法通知");
                        }
                    })
                    .send()
                    .whenComplete((subAck, throwable) -> {
                        if (throwable != null) {
                            Timber.e(throwable, "订阅失败：%s", subscription.getTopic());
                        } else {
                            // 添加到订阅列表
                            if (!subscriptions.contains(subscription)) {
                                subscriptions.add(subscription);
                            }
                            Timber.d("订阅成功：%s (QoS: %d)", subscription.getTopic(), subscription.getQos());
                        }
                    });
            

            
        } catch (Exception e) {
            Timber.e(e, "订阅失败：%s", subscription.getTopic());
            Timber.d("订阅成功：%s (QoS: %d)", subscription.getTopic(), subscription.getQos());
        }
    }
    
    /**
     * 取消订阅
     * @param subscription 订阅配置
     */
    public void unsubscribe(Subscription subscription) {
        if (!isConnected()) {
            return;
        }
        
        try {
            mqttClient.unsubscribeWith()
                    .topicFilter(subscription.getTopic())
                    .send();
            Timber.d("取消订阅成功：%s", subscription.getTopic());
        } catch (Exception e) {
            Timber.e(e, "取消订阅失败：%s", subscription.getTopic());
        }
    }
    
    /**
     * 发布消息
     * @param topic 主题
     * @param payload 消息内容
     * @param qos QoS 级别
     * @param retain 保留标志
     * @return CompletableFuture
     */
    public CompletableFuture<Void> publish(String topic, String payload, int qos, boolean retain) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        
        if (!isConnected()) {
            future.completeExceptionally(new IllegalStateException("未连接到 MQTT Broker"));
            return future;
        }
        
        try {
            mqttClient.publishWith()
                    .topic(topic)
                    .payload(payload.getBytes(StandardCharsets.UTF_8))
                    .qos(MqttQos.fromCode(qos))
                    .retain(retain)
                    .send();
            
            Timber.d("消息发布成功：%s", topic);
            future.complete(null);
        } catch (Exception e) {
            Timber.e(e, "消息发布失败");
            future.completeExceptionally(e);
        }
        
        return future;
    }
    

    // 消息接收功能已集成到subscribe方法中,不再需要单独方法


    /**
     * 重新订阅之前的主题（用于重连后）
     */
    private void resubscribe() {
        Timber.d("重新订阅主题，共%d个", subscriptions.size());
        for (Subscription subscription : subscriptions) {
            subscribe(subscription);
        }
    }
    
    /**
     * 检查是否已连接
     * @return 连接状态
     */
    public boolean isConnected() {
        return mqttClient != null && mqttClient.getState() == MqttClientState.CONNECTED;
    }
    
    /**
     * 获取当前连接配置
     * @return 连接配置
     */
    public ConnectionConfig getCurrentConfig() {
        return currentConfig;
    }
    
    /**
     * 获取客户端状态
     * @return 客户端状态
     */
    public MqttClientState getClientState() {
        return mqttClient != null ? mqttClient.getState() : null;
    }
    
    /**
     * 清理资源
     */
    public void cleanup() {
        disconnect();
        mqttClient = null;
    }
    
    /**
     * 连接回调接口
     */
    public interface ConnectCallback {
        void onSuccess();
        void onError(String error);
        void onDisconnected();
    }
}
