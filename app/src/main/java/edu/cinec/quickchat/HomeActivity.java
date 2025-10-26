package edu.cinec.quickchat;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.cinec.quickchat.adapters.ChatListAdapter;
import edu.cinec.quickchat.models.ChatSummary;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView chatsRecyclerView;
    private TextView emptyState;

    private final ArrayList<ChatSummary> chats = new ArrayList<>();
    private ChatListAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        chatsRecyclerView = findViewById(R.id.chatsRecyclerView);
        emptyState = findViewById(R.id.emptyState);

        // seed sample
        chats.add(new ChatSummary("Ada Lovelace", "Let’s compile wonders.", System.currentTimeMillis()));
        chats.add(new ChatSummary("Grace Hopper", "Got any bugs?", System.currentTimeMillis()));

        adapter = new ChatListAdapter(chats, chat -> {
            Intent i = new Intent(this, ChatConversationActivity.class);
            i.putExtra("name", chat.getName());
            startActivity(i);
        });

        chatsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatsRecyclerView.setAdapter(adapter);

        renderState();
    }

    private void renderState() {
        if (chats.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            chatsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            chatsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
}
