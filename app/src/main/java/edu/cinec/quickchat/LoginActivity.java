package edu.cinec.quickchat;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import edu.cinec.quickchat.database.UserDAO;
import edu.cinec.quickchat.models.User;
import edu.cinec.quickchat.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    // UI Components
    private TextInputLayout emailInputLayout, passwordInputLayout;
    private TextInputEditText inputEmail, inputPassword;
    private MaterialButton btnLogin, btnRegister, btnForgotPassword;
    private MaterialCardView btnGoogleSignIn, btnFacebookSignIn;
    private CheckBox rememberMeCheckbox;

    // Database
    private UserDAO userDAO;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Database and Session
        userDAO = new UserDAO(this);
        sessionManager = new SessionManager(this);

        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToHome();
            return;
        }

        // Initialize Views
        initViews();

        // Set Click Listeners
        setupClickListeners();
    }

    private void initViews() {
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        btnFacebookSignIn = findViewById(R.id.btnFacebookSignIn);
        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox);
    }

    private void setupClickListeners() {
        // Login Button
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        // Register Button
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
                startActivity(intent);
            }
        });

        // Forgot Password Button
        btnForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this,
                        "Forgot Password feature coming soon!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Google Sign In
        btnGoogleSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this,
                        "Google Sign-In coming soon!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Facebook Sign In
        btnFacebookSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this,
                        "Facebook Sign-In coming soon!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptLogin() {
        // Reset errors
        emailInputLayout.setError(null);
        passwordInputLayout.setError(null);

        // Get input values
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        // Show loading
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Attempt login
        User user = userDAO.loginUser(email, password);

        if (user != null) {
            // Login successful
            boolean rememberMe = rememberMeCheckbox.isChecked();
            sessionManager.createLoginSession(user, rememberMe);

            Toast.makeText(this, "Welcome back, " + user.getName() + "!",
                    Toast.LENGTH_SHORT).show();

            navigateToHome();
            finish();
        } else {
            // Login failed
            Toast.makeText(this, "Invalid email or password",
                    Toast.LENGTH_LONG).show();

            btnLogin.setEnabled(true);
            btnLogin.setText("Login");
        }
    }

    private boolean validateInputs(String email, String password) {
        // Validate email
        if (TextUtils.isEmpty(email)) {
            emailInputLayout.setError("Email is required");
            inputEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            inputEmail.requestFocus();
            return false;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.setError("Password is required");
            inputPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            passwordInputLayout.setError("Password must be at least 6 characters");
            inputPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}