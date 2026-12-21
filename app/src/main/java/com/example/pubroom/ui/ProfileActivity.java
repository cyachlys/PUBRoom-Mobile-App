package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvAccountName;
    private TextView tvAccountEmail;

    private DatabaseReference userRef;
    private ValueEventListener userListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        BottomNavHelper.setup(this, R.id.navProfile);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvAccountName = findViewById(R.id.tvAccountName);
        tvAccountEmail = findViewById(R.id.tvAccountEmail);

        loadUserProfile();

        Button btnLogout = findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    private void loadUserProfile() {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            showProfileData("-", "-");
            return;
        }

        String uid = currentUser.getUid();
        String authName = currentUser.getDisplayName();
        String authEmail = currentUser.getEmail();

        showProfileData(
                authName == null || authName.trim().isEmpty()
                        ? "Loading..." : authName,
                authEmail == null ? "-" : authEmail
        );

        userRef = FirebaseDatabase.getInstance(
                "https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("users").child(uid);

        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                String name = snapshot.child("name").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);

                if (name == null || name.trim().isEmpty()) {
                    name = authName;
                }

                if (email == null || email.trim().isEmpty()) {
                    email = authEmail;
                }

                showProfileData(
                        name == null || name.trim().isEmpty() ? "-" : name,
                        email == null || email.trim().isEmpty() ? "-" : email
                );
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showProfileData(
                        authName == null ? "-" : authName,
                        authEmail == null ? "-" : authEmail
                );
            }
        };

        userRef.addValueEventListener(userListener);
    }

    private void showProfileData(String name, String email) {
        tvProfileName.setText(name);
        tvProfileEmail.setText(email);
        tvAccountName.setText(name);
        tvAccountEmail.setText(email);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (userRef != null && userListener != null) {
            userRef.removeEventListener(userListener);
        }
    }
}
