package com.lz.demo;

import android.app.Application;

import timber.log.Timber;

/**
 * 应用类
 * 用于初始化全局组件（如 Timber）
 */
public class MqttApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 初始化 Timber 日志库
        // Debug 模式下启用日志输出
        Timber.plant(new Timber.DebugTree());
    }
}
