package com.lz.demo.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * MQTT 连接配置实体类
 * 用于保存和管理 MQTT 服务器的连接配置信息
 */
@Entity(tableName = "connections")
public class ConnectionConfig {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    /**
     * 连接名称（用户自定义）
     */
    private String name;
    
    /**
     * Broker 地址（例如：broker.hivemq.com）
     */
    private String host;
    
    /**
     * 端口号（默认 1883）
     */
    private int port;
    
    /**
     * 客户端 ID（可自动生成）
     */
    private String clientId;
    
    /**
     * 用户名（可选）
     */
    private String username;
    
    /**
     * 密码（可选）
     */
    private String password;
    
    /**
     * 清除会话标志（Clean Session）
     * 对应 HiveMQ 的 cleanStart
     */
    private boolean cleanSession;
    
    /**
     * 连接超时时间（秒）
     */
    private int timeout;
    
    /**
     * 自动重连标志
     */
    private boolean autoReconnect;
    
    /**
     * 协议类型（tcp, ssl, ws, wss）
     */
    private String protocol;
    
    /**
     * 遗嘱消息主题（可选）
     */
    private String willTopic;
    
    /**
     * 遗嘱消息内容（可选）
     */
    private String willMessage;
    
    /**
     * 遗嘱消息 QoS（可选）
     */
    private int willQoS;
    
    /**
     * 遗嘱消息保留标志（可选）
     */
    private boolean willRetain;
    
    // 构造函数
    public ConnectionConfig() {
        this.name = "";
        this.host = "";
        this.port = 1883;
        this.clientId = generateClientId();
        this.username = "";
        this.password = "";
        this.cleanSession = true;
        this.timeout = 60;
        this.autoReconnect = true;
        this.protocol = "tcp";
        this.willTopic = "";
        this.willMessage = "";
        this.willQoS = 0;
        this.willRetain = false;
    }
    
    /**
     * 生成唯一的客户端 ID
     * @return 客户端 ID
     */
    public static String generateClientId() {
        return "android_" + System.currentTimeMillis() + "_" + 
               (int)(Math.random() * 1000);
    }
    
    // Getter 和 Setter
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getHost() {
        return host;
    }
    
    public void setHost(String host) {
        this.host = host;
    }
    
    public int getPort() {
        return port;
    }
    
    public void setPort(int port) {
        this.port = port;
    }
    
    public String getClientId() {
        return clientId;
    }
    
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isCleanSession() {
        return cleanSession;
    }
    
    public void setCleanSession(boolean cleanSession) {
        this.cleanSession = cleanSession;
    }
    
    public int getTimeout() {
        return timeout;
    }
    
    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }
    
    public boolean isAutoReconnect() {
        return autoReconnect;
    }
    
    public void setAutoReconnect(boolean autoReconnect) {
        this.autoReconnect = autoReconnect;
    }
    
    public String getProtocol() {
        return protocol;
    }
    
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }
    
    public String getWillTopic() {
        return willTopic;
    }
    
    public void setWillTopic(String willTopic) {
        this.willTopic = willTopic;
    }
    
    public String getWillMessage() {
        return willMessage;
    }
    
    public void setWillMessage(String willMessage) {
        this.willMessage = willMessage;
    }
    
    public int getWillQoS() {
        return willQoS;
    }
    
    public void setWillQoS(int willQoS) {
        this.willQoS = willQoS;
    }
    
    public boolean isWillRetain() {
        return willRetain;
    }
    
    public void setWillRetain(boolean willRetain) {
        this.willRetain = willRetain;
    }
    
    /**
     * 获取完整的服务器地址（包含协议前缀）
     * @return 完整的服务器地址
     */
    public String getFullHost() {
        if (host == null || host.isEmpty()) {
            return "";
        }
        
        // 如果已经包含协议前缀，直接返回
        if (host.startsWith("tcp://") || host.startsWith("ssl://") || 
            host.startsWith("ws://") || host.startsWith("wss://")) {
            return host;
        }
        
        // 添加协议前缀
        return protocol + "://" + host;
    }
}
