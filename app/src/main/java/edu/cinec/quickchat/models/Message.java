package edu.cinec.quickchat.models;

import java.text.DateFormat;
import java.util.Date;

public class Message {
    private final String text;
    private final long timestamp;
    private final boolean me;
    private final String imageUri; // nullable

    public Message(String text, long timestamp, boolean me, String imageUri) {
        this.text = text;
        this.timestamp = timestamp;
        this.me = me;
        this.imageUri = imageUri;
    }

    public String getText() { return text; }
    public long getTimestamp() { return timestamp; }
    public boolean isMe() { return me; }
    public String getImageUri() { return imageUri; }

    

    public String getFriendlyTime() {
        return DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(timestamp));
    }
}
