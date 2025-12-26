package com.example.goodkarma.chatRecyclerViews;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class ChatViewHolder extends RecyclerView.ViewHolder {
    private final TextView senderMessage, receiverMessage;
    private final CardView senderMessageCV, receiverMessageCV;

    public ChatViewHolder(View itemView) {
        super(itemView);
        senderMessageCV = itemView.findViewById(R.id.senderMessageCV);
        receiverMessageCV = itemView.findViewById(R.id.receiverMessageCV);
        senderMessage = itemView.findViewById(R.id.senderMessage);
        receiverMessage = itemView.findViewById(R.id.receiverMessage);
    }

    public void bind(ChatMessage message, String currentUserId) {
        boolean isSender = message.getSenderId().equals(currentUserId);

        senderMessageCV.setVisibility(isSender ? View.VISIBLE : View.GONE);
        receiverMessageCV.setVisibility(isSender ? View.GONE : View.VISIBLE);

        if (isSender) {
            senderMessage.setText(message.getContent());
            Log.d("ChatViewHolder", "Sender Message: " + message.getContent());
        } else {
            receiverMessage.setText(message.getContent());
            Log.d("ChatViewHolder", "Receiver Message: " + message.getContent());
        }
    }
}
