package com.lz.demo.data.repository;

import android.content.Context;

import com.lz.demo.data.local.AppDatabase;
import com.lz.demo.data.local.SubscriptionDao;
import com.lz.demo.data.model.Subscription;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 订阅配置仓库
 * 管理订阅配置的存储和读取
 */
public class SubscriptionRepository {
    
    private SubscriptionDao subscriptionDao;
    private ExecutorService executor;
    
    public SubscriptionRepository(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        subscriptionDao = database.subscriptionDao();
        executor = Executors.newSingleThreadExecutor();
    }
    
    /**
     * 插入订阅配置
     * @param subscription 订阅配置
     * @param callback 回调
     */
    public void insert(Subscription subscription, InsertCallback callback) {
        executor.execute(() -> {
            long id = subscriptionDao.insert(subscription);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }
    
    /**
     * 更新订阅配置
     * @param subscription 订阅配置
     */
    public void update(Subscription subscription) {
        executor.execute(() -> {
            subscriptionDao.update(subscription);
        });
    }
    
    /**
     * 删除订阅配置
     * @param subscription 订阅配置
     */
    public void delete(Subscription subscription) {
        executor.execute(() -> {
            subscriptionDao.delete(subscription);
        });
    }
    
    /**
     * 获取所有订阅配置
     * @param callback 回调
     */
    public void getAllSubscriptions(GetListCallback callback) {
        executor.execute(() -> {
            List<Subscription> subscriptions = subscriptionDao.getAllSubscriptions();
            if (callback != null) {
                callback.onResult(subscriptions);
            }
        });
    }
    
    /**
     * 获取已激活的订阅
     * @param callback 回调
     */
    public void getActiveSubscriptions(GetListCallback callback) {
        executor.execute(() -> {
            List<Subscription> subscriptions = subscriptionDao.getActiveSubscriptions();
            if (callback != null) {
                callback.onResult(subscriptions);
            }
        });
    }
    
    /**
     * 根据主题获取订阅
     * @param topic 主题
     * @param callback 回调
     */
    public void getSubscriptionByTopic(String topic, GetCallback callback) {
        executor.execute(() -> {
            Subscription subscription = subscriptionDao.getSubscriptionByTopic(topic);
            if (callback != null) {
                callback.onResult(subscription);
            }
        });
    }
    
    /**
     * 清除所有订阅
     */
    public void deleteAll() {
        executor.execute(() -> {
            subscriptionDao.deleteAll();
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
        void onResult(Subscription subscription);
    }
    
    /**
     * 获取列表回调接口
     */
    public interface GetListCallback {
        void onResult(List<Subscription> subscriptions);
    }
}
