package edu.cinec.quickchat.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.cinec.quickchat.R;
import edu.cinec.quickchat.models.Message;

public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private Context context;
    private List<Message> messages;
    private int currentUserId;

    public MessagesAdapter(Context context, List<Message> messages, int currentUserId) {
        this.context = context;
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messages.get(position);
        // If sender ID matches current user, it's a sent message
        if (message.getSenderId() == currentUserId) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_messsage_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);

        if (holder instanceof SentMessageViewHolder) {
            ((SentMessageViewHolder) holder).bind(message);
        } else if (holder instanceof ReceivedMessageViewHolder) {
            ((ReceivedMessageViewHolder) holder).bind(message);
        }
    }

    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }

    // ViewHolder for sent messages
    static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        TextView timeText;
        ImageView statusIcon;

        SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.messageText);
            timeText = itemView.findViewById(R.id.timeText);
            statusIcon = itemView.findViewById(R.id.statusIcon);
        }

        void bind(Message message) {
            messageText.setText(message.getContent());
            timeText.setText(message.getFormattedTime());

            // Set status icon based on message status
            if (message.isRead()) {
                // Show double check mark (blue/read)
                statusIcon.setImageResource(R.drawable.ic_check_double);
                statusIcon.setColorFilter(0xFF0B93F6); // Blue color
            } else {
                // Show single or double check mark (grey/delivered)
                statusIcon.setImageResource(R.drawable.ic_check_double);
                statusIcon.setColorFilter(0xFF999999); // Grey color
            }
            statusIcon.setVisibility(View.VISIBLE);
        }
    }

    // ViewHolder for received messages
    static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        TextView timeText;
        TextView senderName;

        ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.messageText);
            timeText = itemView.findViewById(R.id.timeText);
            senderName = itemView.findViewById(R.id.senderName);
        }

        void bind(Message message) {
            messageText.setText(message.getContent());
            timeText.setText(message.getFormattedTime());
            
            // Set sender name if available (useful for group chats)
            if (message.getSenderName() != null && !message.getSenderName().isEmpty()) {
                senderName.setText(message.getSenderName());
                senderName.setVisibility(View.VISIBLE);
            } else {
                senderName.setVisibility(View.GONE);
            }
        }
    }

    // Method to add new message
    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    // Method to update messages list
    public void updateMessages(List<Message> newMessages) {
        this.messages = newMessages;
        notifyDataSetChanged();
    }

    // Method to clear all messages
    public void clearMessages() {
        messages.clear();
        notifyDataSetChanged();
    }
}
