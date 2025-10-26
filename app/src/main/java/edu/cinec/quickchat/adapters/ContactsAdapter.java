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
import edu.cinec.quickchat.models.Contact;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {

    private Context context;
    private List<Contact> contacts;
    private OnContactClickListener listener;

    public interface OnContactClickListener {
        void onContactClick(Contact contact);
    }

    public ContactsAdapter(Context context, List<Contact> contacts, OnContactClickListener listener) {
        this.context = context;
        this.contacts = contacts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.bind(contact, listener);
    }

    @Override
    public int getItemCount() {
        return contacts != null ? contacts.size() : 0;
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        ImageView contactAvatar;
        TextView contactName;
        TextView contactAbout;
        View onlineIndicator;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            contactAvatar = itemView.findViewById(R.id.contactAvatar);
            contactName = itemView.findViewById(R.id.contactName);
            contactAbout = itemView.findViewById(R.id.contactAbout);
            onlineIndicator = itemView.findViewById(R.id.onlineIndicator);
        }

        void bind(final Contact contact, final OnContactClickListener listener) {
            contactName.setText(contact.getName());

            // Set about text if available
            if (contact.getAbout() != null && !contact.getAbout().isEmpty()) {
                contactAbout.setText(contact.getAbout());
                contactAbout.setVisibility(View.VISIBLE);
            } else {
                contactAbout.setVisibility(View.GONE);
            }

            // Show online indicator (TODO: Implement real online status)
            if (onlineIndicator != null) {
                onlineIndicator.setVisibility(View.VISIBLE); // For now, show all as online
            }

            // Click listener
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onContactClick(contact);
                    }
                }
            });
        }
    }

    // Method to update contacts list
    public void updateContacts(List<Contact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }

    // Method to filter contacts (for search)
    public void filterContacts(List<Contact> filteredContacts) {
        this.contacts = filteredContacts;
        notifyDataSetChanged();
    }
}
