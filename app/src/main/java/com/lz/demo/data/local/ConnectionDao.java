package com.lz.demo.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.lz.demo.data.model.ConnectionConfig;

import java.util.List;

/**
 * 连接配置数据访问对象
 */
@Dao
public interface ConnectionDao {
    
    @Insert
    long insert(ConnectionConfig connection);
    
    @Update
    void update(ConnectionConfig connection);
    
    @Delete
    void delete(ConnectionConfig connection);
    
    @Query("SELECT * FROM connections ORDER BY id DESC")
    List<ConnectionConfig> getAllConnections();
    
    @Query("SELECT * FROM connections WHERE id = :id")
    ConnectionConfig getConnectionById(long id);
    
    @Query("DELETE FROM connections")
    void deleteAll();
}
