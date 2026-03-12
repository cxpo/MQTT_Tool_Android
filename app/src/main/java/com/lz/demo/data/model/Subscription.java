package com.lz.demo.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * 订阅配置实体类
 * 用于保存 MQTT 主题订阅信息
 */
@Entity(tableName = "subscriptions")
public class Subscription {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    /**
     * 订阅的主题（支持通配符，如 #, +）
     */
    private String topic;
    
    /**
     * QoS 级别 (0, 1, 2)
     * 0: At most once (最多一次)
     * 1: At least once (至少一次)
     * 2: Exactly once (仅一次)
     */
    private int qos;
    
    /**
     * 是否已订阅
     */
    private boolean subscribed;
    
    /**
     * 创建时间戳
     */
    private long timestamp;
    
    // 构造函数
    public Subscription() {
        this.topic = "";
        this.qos = 0;
        this.subscribed = false;
        this.timestamp = System.currentTimeMillis();
    }
    
    @Ignore
    public Subscription(String topic, int qos) {
        this.topic = topic;
        this.qos = qos;
        this.subscribed = false;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getter 和 Setter
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getTopic() {
        return topic;
    }
    
    public void setTopic(String topic) {
        this.topic = topic;
    }
    
    public int getQos() {
        return qos;
    }
    
    public void setQos(int qos) {
        this.qos = qos;
    }
    
    public boolean isSubscribed() {
        return subscribed;
    }
    
    public void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
