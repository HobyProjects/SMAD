package edu.cinec.quickchat.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.cinec.quickchat.R;
import edu.cinec.quickchat.models.Message;

public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;

    private final ArrayList<Message> items;

    public MessagesAdapter(ArrayList<Message> items) {
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isMe() ? TYPE_SENT : TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SENT) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new SentVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int position) {
        Message m = items.get(position);
        if (h instanceof SentVH) ((SentVH) h).bind(m);
        else ((ReceivedVH) h).bind(m);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SentVH extends RecyclerView.ViewHolder {
        TextView body;
        TextView messageTime;
        ImageView image;

        SentVH(@NonNull View itemView) {
            super(itemView);
            body = itemView.findViewById(R.id.messageText);
            messageTime = itemView.findViewById(R.id.messageTime);
            image = itemView.findViewById(R.id.messageImage);
        }

        void bind(Message m) {
            if (m.getImageUri() != null) {
                image.setVisibility(View.VISIBLE);
                image.setImageURI(Uri.parse(m.getImageUri()));
                body.setText(null);
            } else {
                image.setVisibility(View.GONE);
                body.setText(m.getText());
            }
            messageTime.setText(m.getFriendlyTime());
        }
    }

    static class ReceivedVH extends RecyclerView.ViewHolder {
        TextView body;
        TextView messageTime;
        ImageView image;

        ReceivedVH(@NonNull View itemView) {
            super(itemView);
            body = itemView.findViewById(R.id.messageText);
            messageTime = itemView.findViewById(R.id.messageTime);
            image = itemView.findViewById(R.id.messageImage);
        }

        void bind(Message m) {
            if (m.getImageUri() != null) {
                image.setVisibility(View.VISIBLE);
                image.setImageURI(Uri.parse(m.getImageUri()));
                body.setText(null);
            } else {
                image.setVisibility(View.GONE);
                body.setText(m.getText());
            }
            messageTime.setText(m.getFriendlyTime());
        }
    }
}
