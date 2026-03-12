package com.lz.demo.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.lz.demo.data.model.ConnectionConfig;
import com.lz.demo.data.model.MqttMessage;
import com.lz.demo.data.model.Subscription;

/**
 * 应用数据库类
 * 包含所有数据表和数据访问对象
 */
@Database(
    entities = {
        ConnectionConfig.class,
        Subscription.class,
        MqttMessage.class
    },
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    
    private static volatile AppDatabase INSTANCE;
    
    /**
     * 获取数据库单例实例
     * @param context 应用上下文
     * @return 数据库实例
     */
    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "mqtt_database"
                    )
                    .fallbackToDestructiveMigration() // 简单处理迁移，实际项目应该提供 Migration 策略
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * 获取连接配置 DAO
     * @return ConnectionDao
     */
    public abstract ConnectionDao connectionDao();
    
    /**
     * 获取订阅配置 DAO
     * @return SubscriptionDao
     */
    public abstract SubscriptionDao subscriptionDao();
    
    /**
     * 获取消息 DAO
     * @return MessageDao
     */
    public abstract MessageDao messageDao();
}
