package com.lz.demo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.snackbar.Snackbar;
import com.lz.demo.R;
import com.lz.demo.data.model.ConnectionConfig;
import com.lz.demo.viewmodel.ConnectionViewModel;

import timber.log.Timber;

/**
 * 连接页面 Fragment
 */
public class ConnectionFragment extends Fragment {
    
    private TextInputEditText editConnectionName;
    private TextInputEditText editBrokerAddress;
    private TextInputEditText editPort;
    private TextInputEditText editClientId;
    private TextInputEditText editUsername;
    private TextInputEditText editPassword;
    private Spinner spinnerProtocol;
    private MaterialCheckBox checkboxCleanSession;
    private MaterialCheckBox checkboxAutoReconnect;
    private MaterialButton btnSaveConfig;
    private MaterialButton btnConnect;
    private android.widget.TextView textConnectionStatus;
    private android.widget.TextView textStatusMessage;
    
    private ConnectionViewModel viewModel;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_connection, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupViewModel();
        setupListeners();
        loadSavedConfig();
    }
    
    /**
     * 初始化视图
     */
    private void initViews(View view) {
        editConnectionName = view.findViewById(R.id.edit_connection_name);
        editBrokerAddress = view.findViewById(R.id.edit_broker_address);
        editPort = view.findViewById(R.id.edit_port);
        editClientId = view.findViewById(R.id.edit_client_id);
        editUsername = view.findViewById(R.id.edit_username);
        editPassword = view.findViewById(R.id.edit_password);
        spinnerProtocol = view.findViewById(R.id.spinner_protocol);
        checkboxCleanSession = view.findViewById(R.id.checkbox_clean_session);
        checkboxAutoReconnect = view.findViewById(R.id.checkbox_auto_reconnect);
        btnSaveConfig = view.findViewById(R.id.btn_save_config);
        btnConnect = view.findViewById(R.id.btn_connect);
        textConnectionStatus = view.findViewById(R.id.text_connection_status);
        textStatusMessage = view.findViewById(R.id.text_status_message);
    }
    
    /**
     * 设置 ViewModel
     */
    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(ConnectionViewModel.class);
        Timber.d("【ConnectionFragment】获取ConnectionViewModel,实例: %s", viewModel.hashCode());
        
        // 观察连接状态
        viewModel.getConnectionState().observe(getViewLifecycleOwner(), state -> {
            updateConnectionUI(state);
        });
        
        // 观察状态消息
        viewModel.getStatusMessage().observe(getViewLifecycleOwner(), message -> {
            // 更新状态消息显示
            if (textStatusMessage != null) {
                textStatusMessage.setText(message);
            }
            Timber.d("状态消息：%s", message);
        });
    }
    
    /**
     * 设置监听器
     */
    private void setupListeners() {
        btnSaveConfig.setOnClickListener(v -> saveConnectionConfig());
        
        btnConnect.setOnClickListener(v -> {
            if (viewModel.isConnected()) {
                viewModel.disconnect();
            } else {
                connectToBroker();
            }
        });
    }
    
    /**
     * 加载保存的配置
     */
    private void loadSavedConfig() {
        viewModel.getCurrentConnection().observe(getViewLifecycleOwner(), config -> {
            if (config != null) {
                fillConnectionConfig(config);
            }
        });
    }
    
    /**
     * 填充连接配置到表单
     */
    private void fillConnectionConfig(ConnectionConfig config) {
        editConnectionName.setText(config.getName());
        editBrokerAddress.setText(config.getHost());
        editPort.setText(String.valueOf(config.getPort()));
        editClientId.setText(config.getClientId());
        editUsername.setText(config.getUsername());
        editPassword.setText(config.getPassword());
        
        // 设置协议
        int protocolIndex = getProtocolIndex(config.getProtocol());
        spinnerProtocol.setSelection(protocolIndex);
        
        checkboxCleanSession.setChecked(config.isCleanSession());
        checkboxAutoReconnect.setChecked(config.isAutoReconnect());
    }
    
    /**
     * 获取协议索引
     */
    private int getProtocolIndex(String protocol) {
        switch (protocol) {
            case "ssl":
                return 1;
            case "ws":
                return 2;
            case "wss":
                return 3;
            default:
                return 0;
        }
    }
    
    /**
     * 保存连接配置
     */
    private void saveConnectionConfig() {
        ConnectionConfig config = getConnectionConfigFromUI();
        
        if (!validateConfig(config)) {
            return;
        }
        
        viewModel.saveConnection(config);
        
        Snackbar.make(requireView(), R.string.connection_saved, Snackbar.LENGTH_SHORT).show();
    }
    
    /**
     * 从 UI 获取连接配置
     */
    private ConnectionConfig getConnectionConfigFromUI() {
        ConnectionConfig config = new ConnectionConfig();
        
        String nameText = getText(editConnectionName);
        config.setName(nameText.isEmpty() ? "默认连接" : nameText);
        
        config.setHost(getText(editBrokerAddress));
        
        String portText = getText(editPort);
        config.setPort(portText.isEmpty() ? 1883 : Integer.parseInt(portText));
        
        String clientIdText = getText(editClientId);
        config.setClientId(clientIdText.isEmpty() ? ConnectionConfig.generateClientId() : clientIdText);
        
        config.setUsername(getText(editUsername));
        config.setPassword(getText(editPassword));
        
        // 获取协议
        String protocol = spinnerProtocol.getSelectedItem().toString();
        protocol = protocol.replace("://", "");
        config.setProtocol(protocol);
        
        config.setCleanSession(checkboxCleanSession.isChecked());
        config.setAutoReconnect(checkboxAutoReconnect.isChecked());
        
        return config;
    }
    
    /**
     * 验证配置
     */
    private boolean validateConfig(ConnectionConfig config) {
        if (config.getHost() == null || config.getHost().isEmpty()) {
            Snackbar.make(requireView(), "请输入 Broker 地址", Snackbar.LENGTH_SHORT).show();
            return false;
        }
        
        if (config.getPort() <= 0 || config.getPort() > 65535) {
            Snackbar.make(requireView(), "请输入有效的端口号", Snackbar.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * 连接到 Broker
     */
    private void connectToBroker() {
        ConnectionConfig config = getConnectionConfigFromUI();
        
        if (!validateConfig(config)) {
            return;
        }
        
        viewModel.setCurrentConnection(config);
        viewModel.connect(config);
    }
    
    /**
     * 更新连接 UI
     */
    private void updateConnectionUI(int state) {
        if (textConnectionStatus == null || btnConnect == null) {
            return;
        }
        
        switch (state) {
            case 0: // 断开
                textConnectionStatus.setText(R.string.disconnected);
                btnConnect.setText(R.string.connect);
                btnConnect.setEnabled(true);
                break;
            case 1: // 连接中
                textConnectionStatus.setText(R.string.connecting);
                btnConnect.setText(R.string.connecting);
                btnConnect.setEnabled(false);
                break;
            case 2: // 已连接
                textConnectionStatus.setText(R.string.connected);
                btnConnect.setText(R.string.disconnect);
                btnConnect.setEnabled(true);
                break;
        }
    }
    
    /**
     * 获取文本内容
     */
    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }
}
