
package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase
                .getInstance("https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("users");

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();

                        if (firebaseUser == null) {
                            btnRegister.setEnabled(true);
                            Toast.makeText(this,
                                    "Unable to get user information",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String uid = firebaseUser.getUid();

                        UserProfileChangeRequest profileUpdates =
                                new UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .build();

                        firebaseUser.updateProfile(profileUpdates)
                                .addOnCompleteListener(profileTask -> {

                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("uid", uid);
                                    userData.put("name", name);
                                    userData.put("email", email);

                                    usersRef.child(uid).setValue(userData)
                                            .addOnCompleteListener(dbTask -> {
                                                btnRegister.setEnabled(true);

                                                if (dbTask.isSuccessful()) {
                                                    Toast.makeText(this,
                                                            "Registration successful!",
                                                            Toast.LENGTH_SHORT).show();

                                                    startActivity(new Intent(
                                                            this,
                                                            LoginActivity.class
                                                    ));
                                                    finish();
                                                } else {
                                                    Toast.makeText(this,
                                                            "Failed to save user data: "
                                                                    + dbTask.getException().getMessage(),
                                                            Toast.LENGTH_LONG).show();
                                                }
                                            });
                                });

                    } else {
                        btnRegister.setEnabled(true);

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        Toast.makeText(this,
                                errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
