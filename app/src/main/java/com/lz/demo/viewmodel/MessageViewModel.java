package com.lz.demo.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.lz.demo.data.model.MqttMessage;
import com.lz.demo.data.repository.MessageRepository;

import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

/**
 * 消息 ViewModel
 * 处理消息相关的业务逻辑和 UI 数据
 */
public class MessageViewModel extends AndroidViewModel {
    
    private MessageRepository messageRepository;
    
    // 消息列表
    private MutableLiveData<List<MqttMessage>> messages = new MutableLiveData<>();
    
    // 过滤关键字
    private MutableLiveData<String> filterKeyword = new MutableLiveData<>("");
    
    public MessageViewModel(@NonNull Application application) {
        super(application);

        Timber.d("【MessageViewModel】构造函数被调用,实例: %s", this.hashCode());
        
        messageRepository = new MessageRepository(application);
        
        // 不再自动加载历史消息,只显示实时接收的消息
        // 如需加载历史消息,可以手动调用 loadMessages(100)
    }
    
    /**
     * 加载消息
     * @param limit 消息数量限制
     */
    public void loadMessages(int limit) {
        messageRepository.getRecentMessages(limit, list -> {
            // 使用 postValue 在后台线程更新 LiveData
            messages.postValue(list);
        });
    }
    
    /**
     * 添加消息
     * @param message MQTT 消息
     */
    public void addMessage(MqttMessage message) {
        Timber.d("【MessageViewModel】addMessage被调用 - 主题：%s, 内容：%s", message.getTopic(), message.getPayload());

        // 直接添加到消息列表,实时显示
        List<MqttMessage> currentList = messages.getValue();
        Timber.d("【MessageViewModel】当前消息列表大小：%d", currentList != null ? currentList.size() : 0);

        // 创建新的列表,确保LiveData能检测到变化
        List<MqttMessage> newList = new ArrayList<>();
        if (currentList != null) {
            newList.addAll(currentList);
        }
        newList.add(0, message); // 添加到列表开头
        Timber.d("【MessageViewModel】消息已添加到列表，新大小：%d", newList.size());

        messages.setValue(newList);
        Timber.d("【MessageViewModel】已更新LiveData");

        // 保存到数据库(异步)
        messageRepository.insert(message, id -> {
            Timber.d("【MessageViewModel】保存消息成功，ID: %d", id);
        });
    }
    
    /**
     * 清除所有消息
     */
    public void clearAllMessages() {
        messageRepository.deleteAll();
        loadMessages(100);
    }
    
    /**
     * 设置过滤关键字
     * @param keyword 关键字
     */
    public void setFilterKeyword(String keyword) {
        filterKeyword.setValue(keyword);
        if (keyword == null || keyword.isEmpty()) {
            loadMessages(100);
        } else {
            messageRepository.searchMessagesByTopic(keyword, list -> {
                // 使用 postValue 在后台线程更新 LiveData
                messages.postValue(list);
            });
        }
    }
    
    /**
     * 获取消息列表
     * @return LiveData 包含消息列表
     */
    public LiveData<List<MqttMessage>> getMessages() {
        return messages;
    }
    
    /**
     * 获取过滤关键字
     * @return LiveData 包含过滤关键字
     */
    public LiveData<String> getFilterKeyword() {
        return filterKeyword;
    }
}
