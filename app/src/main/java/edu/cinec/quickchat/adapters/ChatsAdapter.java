package edu.cinec.quickchat.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

import edu.cinec.quickchat.R;
import edu.cinec.quickchat.models.Chat;

public class ChatsAdapter extends RecyclerView.Adapter<ChatsAdapter.ChatViewHolder> {

    private final Context context;
    private List<Chat> chatList;
    private final OnChatClickListener listener;

    public interface OnChatClickListener {
        void onChatClick(Chat chat);
        void onChatLongClick(Chat chat);
    }

    public ChatsAdapter(Context context, List<Chat> chatList, OnChatClickListener listener) {
        this.context = context;
        this.chatList = chatList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Chat chat = chatList.get(position);

        // Set contact name
        holder.contactName.setText(chat.getContactName());

        // Set last message
        if (chat.getLastMessage() != null && !chat.getLastMessage().isEmpty()) {
            holder.lastMessage.setText(chat.getLastMessage());
        } else {
            holder.lastMessage.setText(R.string.no_messages_yet);
        }

        // Set timestamp
        if (chat.getLastMessageTime() != null) {
            holder.timeStamp.setText(formatTime(chat.getLastMessageTime()));
        } else {
            holder.timeStamp.setText("");
        }

        // Set unread badge
        if (chat.getUnreadCount() > 0) {
            holder.unreadBadge.setVisibility(View.VISIBLE);
            holder.unreadCount.setText(String.valueOf(chat.getUnreadCount()));
        } else {
            holder.unreadBadge.setVisibility(View.GONE);
        }

        // Set online indicator
        if (chat.isOnline()) {
            holder.onlineIndicator.setVisibility(View.VISIBLE);
        } else {
            holder.onlineIndicator.setVisibility(View.GONE);
        }

        // TODO: Load profile image using Glide or similar
        // For now, use default icon

        // Click listeners
        holder.chatCard.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChatClick(chat);
            }
        });

        holder.chatCard.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onChatLongClick(chat);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    // Format timestamp
    private String formatTime(String timestamp) {
        // TODO: Implement proper time formatting
        // For now, return as is
        try {
            // Extract time from timestamp (e.g., "2024-01-15 14:30:00" -> "14:30")
            String[] parts = timestamp.split(" ");
            if (parts.length > 1) {
                String time = parts[1];
                String[] timeParts = time.split(":");
                if (timeParts.length >= 2) {
                    int hour = Integer.parseInt(timeParts[0]);
                    int minute = Integer.parseInt(timeParts[1]);
                    String ampm = hour >= 12 ? "PM" : "AM";
                    hour = hour % 12;
                    if (hour == 0) hour = 12;
                    return String.format("%d:%02d %s", hour, minute, ampm);
                }
            }
        } catch (Exception e) {
            // Return as is if parsing fails
        }
        return timestamp;
    }

    // Update chat list
    public void updateChats(List<Chat> newChats) {
        this.chatList = newChats;
        notifyDataSetChanged();
    }

    // ViewHolder class
    static class ChatViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView chatCard;
        ImageView profilePicture;
        TextView contactName;
        TextView lastMessage;
        TextView timeStamp;
        MaterialCardView unreadBadge;
        TextView unreadCount;
        View onlineIndicator;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            chatCard = itemView.findViewById(R.id.chatCard);
            profilePicture = itemView.findViewById(R.id.profilePicture);
            contactName = itemView.findViewById(R.id.contactName);
            lastMessage = itemView.findViewById(R.id.lastMessage);
            timeStamp = itemView.findViewById(R.id.timeStamp);
            unreadBadge = itemView.findViewById(R.id.unreadBadge);
            unreadCount = itemView.findViewById(R.id.unreadCount);
            onlineIndicator = itemView.findViewById(R.id.onlineIndicator);
        }
    }
}