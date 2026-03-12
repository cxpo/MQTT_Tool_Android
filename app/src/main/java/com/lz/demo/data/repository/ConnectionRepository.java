package com.lz.demo.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.lz.demo.data.local.AppDatabase;
import com.lz.demo.data.local.ConnectionDao;
import com.lz.demo.data.model.ConnectionConfig;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 连接配置仓库
 * 管理连接配置的存储和读取
 */
public class ConnectionRepository {
    
    private static final String PREFS_NAME = "mqtt_prefs";
    private static final String KEY_CURRENT_CONNECTION_ID = "current_connection_id";
    
    private ConnectionDao connectionDao;
    private ExecutorService executor;
    private SharedPreferences sharedPreferences;
    
    // LiveData 用于观察数据变化
    private MutableLiveData<List<ConnectionConfig>> allConnections = new MutableLiveData<>();
    private MutableLiveData<ConnectionConfig> currentConnection = new MutableLiveData<>();
    
    public ConnectionRepository(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        connectionDao = database.connectionDao();
        executor = Executors.newSingleThreadExecutor();
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * 插入连接配置
     * @param connection 连接配置
     * @param callback 回调
     */
    public void insert(ConnectionConfig connection, InsertCallback callback) {
        executor.execute(() -> {
            long id = connectionDao.insert(connection);
            if (callback != null) {
                callback.onInserted(id);
            }
            refreshConnections();
        });
    }
    
    /**
     * 更新连接配置
     * @param connection 连接配置
     */
    public void update(ConnectionConfig connection) {
        executor.execute(() -> {
            connectionDao.update(connection);
            refreshConnections();
            
            // 如果是当前连接，也更新 LiveData
            if (currentConnection.getValue() != null && 
                currentConnection.getValue().getId() == connection.getId()) {
                currentConnection.postValue(connection);
            }
        });
    }
    
    /**
     * 删除连接配置
     * @param connection 连接配置
     */
    public void delete(ConnectionConfig connection) {
        executor.execute(() -> {
            connectionDao.delete(connection);
            refreshConnections();
        });
    }
    
    /**
     * 获取所有连接配置
     * @return LiveData 包含所有连接配置列表
     */
    public LiveData<List<ConnectionConfig>> getAllConnections() {
        refreshConnections();
        return allConnections;
    }
    
    /**
     * 根据 ID 获取连接配置
     * @param id 连接 ID
     * @param callback 回调
     */
    public void getConnectionById(long id, GetCallback callback) {
        executor.execute(() -> {
            ConnectionConfig connection = connectionDao.getConnectionById(id);
            if (callback != null) {
                callback.onResult(connection);
            }
        });
    }
    
    /**
     * 设置当前连接
     * @param connection 连接配置
     */
    public void setCurrentConnection(ConnectionConfig connection) {
        currentConnection.setValue(connection);
        
        // 保存当前连接的 ID
        sharedPreferences.edit()
                .putLong(KEY_CURRENT_CONNECTION_ID, connection.getId())
                .apply();
    }
    
    /**
     * 获取当前连接
     * @return LiveData 包含当前连接配置
     */
    public LiveData<ConnectionConfig> getCurrentConnection() {
        // 尝试从 SharedPreferences 加载
        long savedId = sharedPreferences.getLong(KEY_CURRENT_CONNECTION_ID, -1);
        if (savedId != -1) {
            getConnectionById(savedId, connection -> {
                if (connection != null) {
                    currentConnection.postValue(connection);
                } else {
                    // 如果保存的 ID 不存在，加载最近的连接
                    loadLatestConnection();
                }
            });
        } else {
            // 如果没有保存的 ID，加载最近的连接
            loadLatestConnection();
        }
        return currentConnection;
    }
    
    /**
     * 加载最近的连接配置
     */
    private void loadLatestConnection() {
        executor.execute(() -> {
            List<ConnectionConfig> connections = connectionDao.getAllConnections();
            if (connections != null && !connections.isEmpty()) {
                // 加载最近保存的连接（列表中的第一个）
                ConnectionConfig latest = connections.get(0);
                currentConnection.postValue(latest);
                
                // 同时更新 SharedPreferences
                sharedPreferences.edit()
                        .putLong(KEY_CURRENT_CONNECTION_ID, latest.getId())
                        .apply();
            }
        });
    }
    
    /**
     * 刷新连接列表
     */
    private void refreshConnections() {
        executor.execute(() -> {
            List<ConnectionConfig> connections = connectionDao.getAllConnections();
            allConnections.postValue(connections);
        });
    }
    
    /**
     * 清除所有连接
     */
    public void deleteAll() {
        executor.execute(() -> {
            connectionDao.deleteAll();
            refreshConnections();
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
        void onResult(ConnectionConfig connection);
    }
}
