package com.lz.demo.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.lz.demo.data.model.Subscription;

import java.util.List;

/**
 * 订阅配置数据访问对象
 */
@Dao
public interface SubscriptionDao {
    
    @Insert
    long insert(Subscription subscription);
    
    @Update
    void update(Subscription subscription);
    
    @Delete
    void delete(Subscription subscription);
    
    @Query("SELECT * FROM subscriptions ORDER BY id DESC")
    List<Subscription> getAllSubscriptions();
    
    @Query("SELECT * FROM subscriptions WHERE subscribed = 1")
    List<Subscription> getActiveSubscriptions();
    
    @Query("SELECT * FROM subscriptions WHERE topic = :topic")
    Subscription getSubscriptionByTopic(String topic);
    
    @Query("DELETE FROM subscriptions")
    void deleteAll();
}
