package edu.cinec.quickchat;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImage;
    private TextView nameText;
    private TextView emailText;
    private TextView userPhone;
    private TextView usernameText;
    private TextView aboutText;
    private View btnEditProfilePicture;
    private LinearLayout nameLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileImage = findViewById(R.id.profileImage);
        nameText = findViewById(R.id.nameText);
        emailText = findViewById(R.id.emailText);
        userPhone = findViewById(R.id.userPhone);
        usernameText = findViewById(R.id.usernameText);
        aboutText = findViewById(R.id.aboutText);
        btnEditProfilePicture = findViewById(R.id.btnEditProfilePicture);
        nameLayout = findViewById(R.id.nameLayout);

        profileImage.setImageResource(R.drawable.ic_avatar_placeholder);

        btnEditProfilePicture.setOnClickListener(v -> { /* pick image */ });

        nameLayout.setOnClickListener(v ->
                showEditDialog("Edit name", nameText.getText().toString(),
                        value -> nameText.setText(value))
        );
    }

    private interface OnValue { void on(String v); }

    private void showEditDialog(String title, String initial, OnValue onValue) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_text, null, false);
        TextView input = view.findViewById(R.id.inputField);
        input.setText(initial);
        input.setInputType(InputType.TYPE_CLASS_TEXT);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(view)
                .setPositiveButton("Save", (d, w) -> onValue.on(input.getText().toString()))
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .show();
    }
}
