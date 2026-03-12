package com.lz.demo.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.lz.demo.R;

import timber.log.Timber;

/**
 * 设置页面 Fragment
 */
public class SettingsFragment extends Fragment {
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }
    
    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_AUTO_SCROLL = "auto_scroll";
    private SharedPreferences prefs;
    private SwitchMaterial switchAutoScroll;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireActivity().getSharedPreferences(PREFS_NAME, requireActivity().MODE_PRIVATE);
        switchAutoScroll = view.findViewById(R.id.switch_auto_scroll);

        // 读取保存的设置
        boolean autoScrollEnabled = prefs.getBoolean(KEY_AUTO_SCROLL, true);
        switchAutoScroll.setChecked(autoScrollEnabled);
        Timber.d("【SettingsFragment】自动滚动设置: %s", autoScrollEnabled);

        // 监听开关变化
        switchAutoScroll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_AUTO_SCROLL, isChecked).apply();
            Timber.d("【SettingsFragment】自动滚动设置已更新: %s", isChecked);
        });
    }
}
