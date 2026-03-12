package com.lz.demo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.lz.demo.R;
import com.lz.demo.data.model.MqttMessage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 消息列表适配器
 */
public class MessageAdapter extends ListAdapter<MqttMessage, MessageAdapter.MessageViewHolder> {
    
    private static final SimpleDateFormat TIME_FORMAT = 
            new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    
    public MessageAdapter() {
        super(new DiffCallback());
    }
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        MqttMessage message = getItem(position);
        holder.bind(message);
    }
    
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        private TextView textTime;
        private TextView textDirection;
        private TextView textTopic;
        private TextView textPayload;
        private TextView textQos;
        
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            textTime = itemView.findViewById(R.id.text_time);
            textDirection = itemView.findViewById(R.id.text_direction);
            textTopic = itemView.findViewById(R.id.text_topic);
            textPayload = itemView.findViewById(R.id.text_payload);
            textQos = itemView.findViewById(R.id.text_qos);
        }
        
        public void bind(MqttMessage message) {
            // 时间
            String time = TIME_FORMAT.format(new Date(message.getTimestamp()));
            textTime.setText(time);
            
            // 方向（发送/接收）
            int directionRes = message.getDirection() == 1 ? 
                    R.string.direction_sent : R.string.direction_received;
            textDirection.setText(directionRes);
            
            // 主题
            textTopic.setText(message.getTopic());
            
            // 消息内容
            textPayload.setText(message.getPayload());
            
            // QoS
            textQos.setText("QoS: " + message.getQos());
        }
    }
    
    static class DiffCallback extends DiffUtil.ItemCallback<MqttMessage> {
        @Override
        public boolean areItemsTheSame(@NonNull MqttMessage oldItem, @NonNull MqttMessage newItem) {
            return oldItem.getId() == newItem.getId();
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull MqttMessage oldItem, @NonNull MqttMessage newItem) {
            return oldItem.getTopic().equals(newItem.getTopic()) &&
                   oldItem.getPayload().equals(newItem.getPayload()) &&
                   oldItem.getQos() == newItem.getQos() &&
                   oldItem.getDirection() == newItem.getDirection();
        }
    }
}
