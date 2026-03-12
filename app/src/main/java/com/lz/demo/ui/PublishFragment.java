package com.lz.demo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.lz.demo.viewmodel.ConnectionViewModel;

/**
 * 发布页面 Fragment
 */
public class PublishFragment extends Fragment {
    
    private TextInputEditText editTopic;
    private TextInputEditText editMessage;
    private Spinner spinnerQos;
    private MaterialCheckBox checkboxRetain;
    private MaterialButton btnPublish;
    
    private ConnectionViewModel viewModel;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_publish, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupViewModel();
        setupListeners();
    }
    
    private void initViews(View view) {
        editTopic = view.findViewById(R.id.edit_publish_topic);
        editMessage = view.findViewById(R.id.edit_message_content);
        spinnerQos = view.findViewById(R.id.spinner_qos);
        checkboxRetain = view.findViewById(R.id.checkbox_retain);
        btnPublish = view.findViewById(R.id.btn_publish);
        
        // 设置默认主题
        editTopic.setText("/relay/control");
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(ConnectionViewModel.class);
    }
    
    private void setupListeners() {
        btnPublish.setOnClickListener(v -> publishMessage());
    }
    
    private void publishMessage() {
        String topic = getText(editTopic);
        String message = getText(editMessage);
        
        if (topic.isEmpty()) {
            Snackbar.make(requireView(), R.string.please_enter_topic, Snackbar.LENGTH_SHORT).show();
            return;
        }
        
        if (message.isEmpty()) {
            Snackbar.make(requireView(), R.string.please_enter_message, Snackbar.LENGTH_SHORT).show();
            return;
        }
        
        int qos = spinnerQos.getSelectedItemPosition();
        boolean retain = checkboxRetain.isChecked();
        
        viewModel.publish(topic, message, qos, retain);
        
        Snackbar.make(requireView(), R.string.message_published, Snackbar.LENGTH_SHORT).show();
    }
    
    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }
}
