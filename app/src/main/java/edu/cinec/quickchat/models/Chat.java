package edu.cinec.quickchat.models;

// ==================== Chat.java ====================
public class Chat {
    private long id;
    private long contactId;
    private String contactName;
    private String contactProfileImage;
    private String lastMessage;
    private String lastMessageTime;
    private int unreadCount;
    private boolean isArchived;
    private boolean isMuted;
    private boolean isOnline;
    private boolean isTyping;
    private String createdAt;
    private String updatedAt;

    // Constructors
    public Chat() {
    }

    public Chat(long contactId, String contactName) {
        this.contactId = contactId;
        this.contactName = contactName;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getContactId() { return contactId; }
    public void setContactId(long contactId) { this.contactId = contactId; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactProfileImage() { return contactProfileImage; }
    public void setContactProfileImage(String contactProfileImage) {
        this.contactProfileImage = contactProfileImage;
    }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public String getLastMessageTime() { return lastMessageTime; }
    public void setLastMessageTime(String lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }

    public boolean isArchived() { return isArchived; }
    public void setArchived(boolean archived) { isArchived = archived; }

    public boolean isMuted() { return isMuted; }
    public void setMuted(boolean muted) { isMuted = muted; }

    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }

    public boolean isTyping() { return isTyping; }
    public void setTyping(boolean typing) { isTyping = typing; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}