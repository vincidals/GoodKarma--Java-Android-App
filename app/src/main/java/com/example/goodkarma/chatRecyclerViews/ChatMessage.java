package com.example.goodkarma.chatRecyclerViews;

import com.google.firebase.firestore.PropertyName;

public class ChatMessage {
    @PropertyName("senderId")
    private String senderId;

    @PropertyName("receiverId")
    private String receiverId;

    @PropertyName("content")
    private String content;

    @PropertyName("timestamp")
    private long timestamp;

    // Required Firestore no-arg constructor
    public ChatMessage() {}

    public ChatMessage(String senderId, String receiverId, String content, long timestamp) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
