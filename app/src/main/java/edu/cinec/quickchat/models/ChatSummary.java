package edu.cinec.quickchat.models;

public class ChatSummary {
    private final String name;
    private final String lastMessage;
    private final long time;

    public ChatSummary(String name, String lastMessage, long time) {
        this.name = name;
        this.lastMessage = lastMessage;
        this.time = time;
    }

    public String getName() { return name; }
    public String getLastMessage() { return lastMessage; }
    public long getTime() { return time; }
}
