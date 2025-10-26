package edu.cinec.quickchat.models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Message {
    private int id;
    private int chatId;
    private int senderId;
    private String content;
    private long timestamp;
    private boolean isRead;
    private String messageType; // "text", "image", "file", "audio"
    private String senderName;

    // Constructors
    public Message() {
        this.timestamp = System.currentTimeMillis();
        this.messageType = "text";
        this.isRead = false;
    }

    public Message(int chatId, int senderId, String content) {
        this.chatId = chatId;
        this.senderId = senderId;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
        this.messageType = "text";
        this.isRead = false;
    }

    public Message(int id, int chatId, int senderId, String content, long timestamp, boolean isRead, String messageType) {
        this.id = id;
        this.chatId = chatId;
        this.senderId = senderId;
        this.content = content;
        this.timestamp = timestamp;
        this.isRead = isRead;
        this.messageType = messageType;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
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

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    // Helper methods
    public String getFormattedTime() {
        Date date = new Date(timestamp);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(date);
    }

    public String getFormattedDate() {
        Date date = new Date(timestamp);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(date);
    }

    public String getFormattedDateTime() {
        Date date = new Date(timestamp);
        Date today = new Date();
        
        SimpleDateFormat dateSdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String messageDate = dateSdf.format(date);
        String todayDate = dateSdf.format(today);
        
        if (messageDate.equals(todayDate)) {
            // Today - show only time
            return getFormattedTime();
        } else {
            // Other days - show date and time
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            return sdf.format(date);
        }
    }

    public boolean isToday() {
        Date date = new Date(timestamp);
        Date today = new Date();
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(date).equals(sdf.format(today));
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", chatId=" + chatId +
                ", senderId=" + senderId +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", isRead=" + isRead +
                ", messageType='" + messageType + '\'' +
                '}';
    }
}
