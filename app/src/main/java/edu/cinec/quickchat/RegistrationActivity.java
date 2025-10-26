package edu.cinec.quickchat;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class RegistrationActivity extends AppCompatActivity {

    private EditText inputFullName;
    private EditText inputEmail;
    private EditText inputPassword;
    private EditText inputConfirmPassword;
    private EditText inputPhone;
    private View btnRegister;
    private TextView btnGoToLogin;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        inputFullName = findViewById(R.id.inputFullName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirmPassword = findViewById(R.id.inputConfirmPassword);
        inputPhone = findViewById(R.id.inputPhone);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        btnRegister.setOnClickListener(v -> submit());
        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void submit() {
        String name = inputFullName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String pass = inputPassword.getText().toString();
        String pass2 = inputConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(name)) { inputFullName.setError("Required"); return; }
        if (TextUtils.isEmpty(email)) { inputEmail.setError("Required"); return; }
        if (TextUtils.isEmpty(pass)) { inputPassword.setError("Required"); return; }
        if (!pass.equals(pass2)) { inputConfirmPassword.setError("Passwords do not match"); return; }

        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
