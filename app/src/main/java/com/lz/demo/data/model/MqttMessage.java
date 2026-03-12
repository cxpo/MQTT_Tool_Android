package com.lz.demo.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * MQTT 消息实体类
 * 用于保存接收和发送的 MQTT 消息
 */
@Entity(tableName = "messages")
public class MqttMessage {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    /**
     * 消息主题
     */
    private String topic;
    
    /**
     * 消息内容（字符串）
     */
    private String payload;
    
    /**
     * 消息内容的字节数组（用于二进制数据）
     */
    private byte[] payloadBytes;
    
    /**
     * QoS 级别
     */
    private int qos;
    
    /**
     * 保留标志
     */
    private boolean retain;
    
    /**
     * 消息方向：0-接收，1-发送
     */
    private int direction;
    
    /**
     * 时间戳
     */
    private long timestamp;
    
    /**
     * 消息格式：0-文本，1-十六进制，2-Base64
     */
    private int format;
    
    // 构造函数
    public MqttMessage() {
        this.topic = "";
        this.payload = "";
        this.qos = 0;
        this.retain = false;
        this.direction = 0;
        this.timestamp = System.currentTimeMillis();
        this.format = 0;
    }
    
    @Ignore
    public MqttMessage(String topic, String payload, int qos, boolean retain, int direction) {
        this.topic = topic;
        this.payload = payload;
        this.qos = qos;
        this.retain = retain;
        this.direction = direction;
        this.timestamp = System.currentTimeMillis();
        this.format = 0;
    }
    
    /**
     * 获取格式化的时间字符串
     * @return 格式化后的时间
     */
    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
    
    /**
     * 将 payload 转换为十六进制字符串
     * @return 十六进制字符串
     */
    public String getPayloadAsHex() {
        if (payloadBytes == null) {
            payloadBytes = payload.getBytes();
        }
        StringBuilder hexString = new StringBuilder();
        for (byte b : payloadBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex).append(' ');
        }
        return hexString.toString().trim().toUpperCase();
    }
    
    /**
     * 将 payload 转换为 Base64 字符串
     * @return Base64 字符串
     */
    public String getPayloadAsBase64() {
        if (payloadBytes == null) {
            payloadBytes = payload.getBytes();
        }
        return android.util.Base64.encodeToString(payloadBytes, android.util.Base64.NO_WRAP);
    }
    
    /**
     * 获取显示用的消息内容（根据格式设置）
     * @return 消息内容
     */
    public String getDisplayPayload() {
        switch (format) {
            case 1: // 十六进制
                return getPayloadAsHex();
            case 2: // Base64
                return getPayloadAsBase64();
            default: // 文本
                return payload;
        }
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
    
    public String getPayload() {
        return payload;
    }
    
    public void setPayload(String payload) {
        this.payload = payload;
    }
    
    public byte[] getPayloadBytes() {
        return payloadBytes;
    }
    
    public void setPayloadBytes(byte[] payloadBytes) {
        this.payloadBytes = payloadBytes;
    }
    
    public int getQos() {
        return qos;
    }
    
    public void setQos(int qos) {
        this.qos = qos;
    }
    
    public boolean isRetain() {
        return retain;
    }
    
    public void setRetain(boolean retain) {
        this.retain = retain;
    }
    
    public int getDirection() {
        return direction;
    }
    
    public void setDirection(int direction) {
        this.direction = direction;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getFormat() {
        return format;
    }
    
    public void setFormat(int format) {
        this.format = format;
    }
}
