package com.lz.demo.data.repository;

import android.content.Context;

import com.lz.demo.data.local.AppDatabase;
import com.lz.demo.data.local.MessageDao;
import com.lz.demo.data.model.MqttMessage;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MQTT 消息仓库
 * 管理 MQTT 消息的存储和读取
 */
public class MessageRepository {
    
    private static final int DEFAULT_MESSAGE_LIMIT = 100; // 默认消息数量限制
    
    private MessageDao messageDao;
    private ExecutorService executor;
    
    public MessageRepository(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        messageDao = database.messageDao();
        executor = Executors.newSingleThreadExecutor();
    }
    
    /**
     * 插入消息
     * @param message MQTT 消息
     * @param callback 回调
     */
    public void insert(MqttMessage message, InsertCallback callback) {
        executor.execute(() -> {
            long id = messageDao.insert(message);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }
    
    /**
     * 更新消息
     * @param message MQTT 消息
     */
    public void update(MqttMessage message) {
        executor.execute(() -> {
            messageDao.update(message);
        });
    }
    
    /**
     * 删除消息
     * @param message MQTT 消息
     */
    public void delete(MqttMessage message) {
        executor.execute(() -> {
            messageDao.delete(message);
        });
    }
    
    /**
     * 获取最近的消息
     * @param limit 消息数量限制
     * @param callback 回调
     */
    public void getRecentMessages(int limit, GetListCallback callback) {
        executor.execute(() -> {
            List<MqttMessage> messages = messageDao.getRecentMessages(limit);
            if (callback != null) {
                callback.onResult(messages);
            }
        });
    }
    
    /**
     * 获取接收的消息
     * @param limit 消息数量限制
     * @param callback 回调
     */
    public void getReceivedMessages(int limit, GetListCallback callback) {
        executor.execute(() -> {
            List<MqttMessage> messages = messageDao.getReceivedMessages(limit);
            if (callback != null) {
                callback.onResult(messages);
            }
        });
    }
    
    /**
     * 获取发送的消息
     * @param limit 消息数量限制
     * @param callback 回调
     */
    public void getSentMessages(int limit, GetListCallback callback) {
        executor.execute(() -> {
            List<MqttMessage> messages = messageDao.getSentMessages(limit);
            if (callback != null) {
                callback.onResult(messages);
            }
        });
    }
    
    /**
     * 根据主题搜索消息
     * @param keyword 关键字
     * @param callback 回调
     */
    public void searchMessagesByTopic(String keyword, GetListCallback callback) {
        executor.execute(() -> {
            List<MqttMessage> messages = messageDao.searchMessagesByTopic(keyword);
            if (callback != null) {
                callback.onResult(messages);
            }
        });
    }
    
    /**
     * 清除所有消息
     */
    public void deleteAll() {
        executor.execute(() -> {
            messageDao.deleteAll();
        });
    }
    
    /**
     * 清除接收的消息
     */
    public void deleteReceivedMessages() {
        executor.execute(() -> {
            messageDao.deleteReceivedMessages();
        });
    }
    
    /**
     * 清除发送的消息
     */
    public void deleteSentMessages() {
        executor.execute(() -> {
            messageDao.deleteSentMessages();
        });
    }
    
    /**
     * 插入回调接口
     */
    public interface InsertCallback {
        void onInserted(long id);
    }
    
    /**
     * 获取回调接口
     */
    public interface GetCallback {
        void onResult(MqttMessage message);
    }
    
    /**
     * 获取列表回调接口
     */
    public interface GetListCallback {
        void onResult(List<MqttMessage> messages);
    }
}
