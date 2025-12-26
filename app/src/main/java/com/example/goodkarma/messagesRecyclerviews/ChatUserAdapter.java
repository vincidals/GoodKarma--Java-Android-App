package com.example.goodkarma.messagesRecyclerviews;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.R;

import java.util.List;

public class ChatUserAdapter extends RecyclerView.Adapter<ChatUserViewHolder> {

    private final Context context;
    private final List<ChatUser> chatUsers;
    private final ChatUserViewHolder.OnItemClickListener listener;

    public ChatUserAdapter(Context context, List<ChatUser> chatUsers, ChatUserViewHolder.OnItemClickListener listener) {
        this.context = context;
        this.chatUsers = chatUsers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.messages_card, parent, false);
        return new ChatUserViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatUserViewHolder holder, int position) {
        ChatUser chatUser = chatUsers.get(position);
        Log.d("ChatUserAdapter", "Binding user: " + chatUser.getUserName());

        holder.chatUserName.setText(chatUser.getUserName());
        holder.chatLastMessage.setText(chatUser.getLastMessage());

        Glide.with(context)
                .load(chatUser.getUserProfileImageUrl())
                .placeholder(R.drawable.placeholdergk)
                .into(holder.userProfileImage);

        holder.chatId.setText(chatUser.getChatId());
    }

    @Override
    public int getItemCount() {
        return chatUsers.size();
    }
}