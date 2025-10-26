package edu.cinec.quickchat;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.cinec.quickchat.adapters.ContactsAdapter;
import edu.cinec.quickchat.models.Contact;

public class NewChatActivity extends AppCompatActivity {

    private RecyclerView contactsRecyclerView;
    private TextView emptyStateText;

    private final ArrayList<Contact> contacts = new ArrayList<>();
    private ContactsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_chat);

        contactsRecyclerView = findViewById(R.id.contactsRecyclerView);
        emptyStateText = findViewById(R.id.emptyStateText);

        // sample
        contacts.add(new Contact("Linus", "+1 555-0101"));
        contacts.add(new Contact("Bjarne", "+47 555-0202"));

        adapter = new ContactsAdapter(contacts, contact -> {
            // start a chat (left as a no-op for sample)
        });
        contactsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        contactsRecyclerView.setAdapter(adapter);

        render();
    }

    private void render() {
        if (contacts.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            contactsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            contactsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
}
