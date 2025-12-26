package com.example.goodkarma.messagesRecyclerviews;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class ChatUserViewHolder extends RecyclerView.ViewHolder {
    CardView itemListingCard;
    ImageView userProfileImage;
    TextView chatUserName, chatLastMessage, chatId;

    public ChatUserViewHolder(@NonNull View itemView, final OnItemClickListener listener) {
        super(itemView);
        userProfileImage = itemView.findViewById(R.id.UserProfileImage);
        chatUserName = itemView.findViewById(R.id.chatUserName);
        chatLastMessage = itemView.findViewById(R.id.chatLastMessage);
        chatId = itemView.findViewById(R.id.ChatId);

        itemListingCard = itemView.findViewById(R.id.itemListingCardView);
        itemListingCard.setOnClickListener(v -> {
            if (listener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(position, chatId.getText().toString());
                    Log.d("ChatUserViewHolder", "Item clicked at position: " + position + " | Chat ID: " + chatId.getText().toString());
                }
            }
        });
    }

    // Interface for item click listener
    public interface OnItemClickListener {
        void onItemClick(int position, String chatId);
    }
}