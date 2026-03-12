package com.lz.demo.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.lz.demo.R;
import com.lz.demo.data.model.MqttMessage;
import com.lz.demo.viewmodel.ConnectionViewModel;
import com.lz.demo.viewmodel.MessageViewModel;

import timber.log.Timber;

/**
 * 消息页面 Fragment（包含订阅功能）
 */
public class MessagesFragment extends Fragment {
    
    private MessageViewModel messageViewModel;
    private ConnectionViewModel connectionViewModel;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_AUTO_SCROLL = "auto_scroll";
    private SharedPreferences prefs;
    private boolean autoScrollEnabled = true;
    private int lastMessageCount = 0; // 用于判断是否是新消息
    
    // UI 控件 - 订阅部分
    private TextInputEditText editTopic;
    private Spinner spinnerQos;
    private MaterialButton btnSubscribe;
    private MaterialButton btnUnsubscribe;
    
    // UI 控件 - 消息部分
    private TextInputEditText editFilter;
    private MaterialButton btnClear;
    private RecyclerView recyclerMessages;
    private MessageAdapter adapter;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_messages, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // 初始化SharedPreferences
        prefs = requireActivity().getSharedPreferences(PREFS_NAME, requireActivity().MODE_PRIVATE);
        autoScrollEnabled = prefs.getBoolean(KEY_AUTO_SCROLL, true);
        Timber.d("【MessagesFragment】自动滚动设置: %s", autoScrollEnabled);

        initViews(view);
        setupViewModels();
        setupRecyclerView();
        setupListeners();
        observeData();
    }
    
    private void initViews(View view) {
        // 订阅部分
        editTopic = view.findViewById(R.id.edit_topic);
        spinnerQos = view.findViewById(R.id.spinner_qos);
        btnSubscribe = view.findViewById(R.id.btn_subscribe);
        btnUnsubscribe = view.findViewById(R.id.btn_unsubscribe);
        
        // 消息部分
        editFilter = view.findViewById(R.id.edit_filter);
        btnClear = view.findViewById(R.id.btn_clear);
        recyclerMessages = view.findViewById(R.id.recycler_messages);
    }
    
    private void setupViewModels() {
        messageViewModel = new ViewModelProvider(requireActivity()).get(MessageViewModel.class);
        Timber.d("【MessagesFragment】获取MessageViewModel,实例: %s", messageViewModel.hashCode());

        connectionViewModel = new ViewModelProvider(requireActivity()).get(ConnectionViewModel.class);
        Timber.d("【MessagesFragment】获取ConnectionViewModel,实例: %s", connectionViewModel.hashCode());

        // 设置消息监听器
        Timber.d("【MessagesFragment】设置消息监听器");
        connectionViewModel.setMessageListener(this::handleMessage);
        Timber.d("【MessagesFragment】消息监听器设置完成");
    }

    /**
     * 处理接收到的消息
     * @param message MQTT 消息
     */
    private void handleMessage(MqttMessage message) {
        Timber.d("【MessagesFragment】收到消息 - 主题：%s, 内容：%s", message.getTopic(), message.getPayload());

        // 切换到主线程更新LiveData
        mainHandler.post(() -> {
            messageViewModel.addMessage(message);
        });
    }
    
    private void setupRecyclerView() {
        adapter = new MessageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(false); // 不从底部开始堆叠
        recyclerMessages.setLayoutManager(layoutManager);
        recyclerMessages.setAdapter(adapter);
    }
    
    private void setupListeners() {
        // 订阅按钮
        btnSubscribe.setOnClickListener(v -> subscribe());
        
        // 取消订阅按钮
        btnUnsubscribe.setOnClickListener(v -> unsubscribe());
        
        // 清除按钮
        btnClear.setOnClickListener(v -> clearMessages());
        
        // 过滤器文本变化监听
        editFilter.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                messageViewModel.setFilterKeyword(s.toString());
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }
    
    private void subscribe() {
        String topic = getText(editTopic);
        if (topic.isEmpty()) {
            Snackbar.make(requireView(), R.string.please_enter_topic, Snackbar.LENGTH_SHORT).show();
            return;
        }
        
        int qos = spinnerQos.getSelectedItemPosition();
        connectionViewModel.subscribe(topic, qos);
        
        Snackbar.make(requireView(), "已订阅：" + topic, Snackbar.LENGTH_SHORT).show();
    }
    
    private void unsubscribe() {
        String topic = getText(editTopic);
        if (topic.isEmpty()) {
            Snackbar.make(requireView(), R.string.please_enter_topic, Snackbar.LENGTH_SHORT).show();
            return;
        }
        
        connectionViewModel.unsubscribe(topic);
        Snackbar.make(requireView(), "已取消订阅：" + topic, Snackbar.LENGTH_SHORT).show();
    }
    
    private void clearMessages() {
        messageViewModel.clearAllMessages();
        Snackbar.make(requireView(), "消息已清空", Snackbar.LENGTH_SHORT).show();
    }
    
    private void observeData() {
        // 观察消息列表
        messageViewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            Timber.d("【MessagesFragment】收到消息列表更新，消息数量：%d", messages != null ? messages.size() : 0);

            // 判断是否是新消息
            boolean isNewMessage = messages != null && messages.size() > lastMessageCount;
            lastMessageCount = messages != null ? messages.size() : 0;

            adapter.submitList(messages);
            Timber.d("【MessagesFragment】已提交列表到adapter，是否新消息：%s", isNewMessage);

            // 只在收到新消息且开启自动滚动时才滚动
            if (autoScrollEnabled && isNewMessage) {
                recyclerMessages.smoothScrollToPosition(0);
            }
        });
    }
    
    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }
}
