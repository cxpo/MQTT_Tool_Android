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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.snackbar.Snackbar;
import com.lz.demo.R;
import com.lz.demo.data.model.Subscription;
import com.lz.demo.viewmodel.ConnectionViewModel;

import timber.log.Timber;

/**
 * 订阅页面 Fragment
 */
public class SubscriptionFragment extends Fragment {
    
    private TextInputEditText editTopic;
    private Spinner spinnerQos;
    private MaterialButton btnSubscribe;
    
    private ConnectionViewModel viewModel;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subscription, container, false);
        return view;
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupViewModel();
        setupListeners();
    }
    
    private void initViews(View view) {
        editTopic = view.findViewById(R.id.edit_topic);
        spinnerQos = view.findViewById(R.id.spinner_qos);
        btnSubscribe = view.findViewById(R.id.btn_subscribe);
        
        // 设置默认主题
        editTopic.setText("/relay/status");
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(ConnectionViewModel.class);
    }
    
    private void setupListeners() {
        btnSubscribe.setOnClickListener(v -> subscribeToTopic());
    }
    
    private void subscribeToTopic() {
        String topic = getText(editTopic);
        
        if (topic.isEmpty()) {
            Snackbar.make(requireView(), R.string.please_enter_topic, Snackbar.LENGTH_SHORT).show();
            return;
        }
        
        int qos = spinnerQos.getSelectedItemPosition();
        
        Subscription subscription = new Subscription(topic, qos);
        viewModel.subscribe(topic, qos);
        
        Snackbar.make(requireView(), R.string.subscription_added, Snackbar.LENGTH_SHORT).show();
        
        Timber.d("订阅主题：%s, QoS: %d", topic, qos);
    }
    
    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }
}
