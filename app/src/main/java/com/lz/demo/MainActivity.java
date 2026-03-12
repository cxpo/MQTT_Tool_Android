package com.lz.demo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lz.demo.ui.ConnectionFragment;
import com.lz.demo.ui.MessagesFragment;
import com.lz.demo.ui.PublishFragment;
import com.lz.demo.ui.SettingsFragment;

/**
 * 主活动
 * 包含底部导航栏和 Fragment 容器
 */
public class MainActivity extends AppCompatActivity {
    
    private BottomNavigationView bottomNavigation;
    private FragmentManager fragmentManager;
    
    // 当前选中的 Fragment
    private ConnectionFragment connectionFragment;
    private PublishFragment publishFragment;
    private MessagesFragment messagesFragment;
    private SettingsFragment settingsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        setupNavigation();
        
        // 默认显示连接页面
        if (savedInstanceState == null) {
            showFragment(R.id.nav_connection);
        }
    }
    
    /**
     * 初始化视图
     */
    private void initViews() {
        bottomNavigation = findViewById(R.id.bottom_navigation);
        fragmentManager = getSupportFragmentManager();
    }
    
    /**
     * 设置底部导航
     */
    private void setupNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            return true;
        });
    }
    
    /**
     * 显示指定的 Fragment
     * @param itemId 菜单项 ID
     */
    private void showFragment(int itemId) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        
        hideAllFragments(transaction);
        
        if (itemId == R.id.nav_connection) {
            if (connectionFragment == null) {
                connectionFragment = new ConnectionFragment();
                transaction.add(R.id.fragment_container, connectionFragment, "connection");
            } else {
                transaction.show(connectionFragment);
            }
        } else if (itemId == R.id.nav_publish) {
            if (publishFragment == null) {
                publishFragment = new PublishFragment();
                transaction.add(R.id.fragment_container, publishFragment, "publish");
            } else {
                transaction.show(publishFragment);
            }
        } else if (itemId == R.id.nav_messages) {
            if (messagesFragment == null) {
                messagesFragment = new MessagesFragment();
                transaction.add(R.id.fragment_container, messagesFragment, "messages");
            } else {
                transaction.show(messagesFragment);
            }
        } else if (itemId == R.id.nav_settings) {
            if (settingsFragment == null) {
                settingsFragment = new SettingsFragment();
                transaction.add(R.id.fragment_container, settingsFragment, "settings");
            } else {
                transaction.show(settingsFragment);
            }
        }
        
        transaction.commit();
    }
    
    /**
     * 隐藏所有 Fragment
     */
    private void hideAllFragments(FragmentTransaction transaction) {
        if (connectionFragment != null) {
            transaction.hide(connectionFragment);
        }
        if (publishFragment != null) {
            transaction.hide(publishFragment);
        }
        if (messagesFragment != null) {
            transaction.hide(messagesFragment);
        }
        if (settingsFragment != null) {
            transaction.hide(settingsFragment);
        }
    }
}