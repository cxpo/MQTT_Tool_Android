package com.lz.demo.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.lz.demo.data.model.MqttMessage;

import java.util.List;

/**
 * MQTT 消息数据访问对象
 */
@Dao
public interface MessageDao {
    
    @Insert
    long insert(MqttMessage message);
    
    @Update
    void update(MqttMessage message);
    
    @Delete
    void delete(MqttMessage message);
    
    @Query("SELECT * FROM messages ORDER BY timestamp DESC LIMIT :limit")
    List<MqttMessage> getRecentMessages(int limit);
    
    @Query("SELECT * FROM messages WHERE direction = 0 ORDER BY timestamp DESC LIMIT :limit")
    List<MqttMessage> getReceivedMessages(int limit);
    
    @Query("SELECT * FROM messages WHERE direction = 1 ORDER BY timestamp DESC LIMIT :limit")
    List<MqttMessage> getSentMessages(int limit);
    
    @Query("SELECT * FROM messages WHERE topic LIKE '%' || :keyword || '%' ORDER BY timestamp DESC")
    List<MqttMessage> searchMessagesByTopic(String keyword);
    
    @Query("DELETE FROM messages")
    void deleteAll();
    
    @Query("DELETE FROM messages WHERE direction = 0")
    void deleteReceivedMessages();
    
    @Query("DELETE FROM messages WHERE direction = 1")
    void deleteSentMessages();
}
