package edu.cinec.quickchat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.cinec.quickchat.R;
import edu.cinec.quickchat.models.ChatSummary;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.VH> {

    public interface Listener { void onClick(ChatSummary chat); }

    private final ArrayList<ChatSummary> data;
    private final Listener listener;

    public ChatListAdapter(ArrayList<ChatSummary> data, Listener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ChatSummary c = data.get(position);
        h.title.setText(c.getName());
        h.subtitle.setText(c.getLastMessage());
        h.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }
    }
}
