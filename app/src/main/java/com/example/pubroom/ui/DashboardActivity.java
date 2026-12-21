
package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvUpcomingCount;
    private TextView tvOngoingCount;

    private Query userReservationsQuery;
    private ValueEventListener bookingListener;

    private static final String DATABASE_URL =
            "https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        BottomNavHelper.setup(this, R.id.navHome);

        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);
        tvOngoingCount = findViewById(R.id.tvOngoingCount);

        findViewById(R.id.btnViewRooms).setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    RoomListActivity.class
            ));
        });

        findViewById(R.id.btnMyBookings).setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    MyReservationsActivity.class
            ));
        });

        loadBookingSummary();
    }

    private String getValue(
            DataSnapshot data,
            String field,
            String defaultValue
    ) {
        Object value = data.child(field).getValue();

        return value == null
                ? defaultValue
                : String.valueOf(value);
    }

    private void loadBookingSummary() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            tvUpcomingCount.setText("0");
            tvOngoingCount.setText("0");
            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        DatabaseReference reservationsRef = FirebaseDatabase
                .getInstance(DATABASE_URL)
                .getReference("reservations");

        userReservationsQuery = reservationsRef
                .orderByChild("userId")
                .equalTo(userId);

        bookingListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int upcoming = 0;
                int ongoing = 0;

                for (DataSnapshot data : snapshot.getChildren()) {
                    String date = getValue(data, "bookingDate", "");
                    String startTime = getValue(data, "startTime", "");
                    String endTime = getValue(data, "endTime", "");
                    String savedStatus = getValue(data, "status", "Upcoming");

                    String status = BookingStatusHelper.getStatus(
                            savedStatus,
                            date,
                            startTime,
                            endTime
                    );

                    if ("Upcoming".equalsIgnoreCase(status)) {
                        upcoming++;
                    } else if ("Ongoing".equalsIgnoreCase(status)) {
                        ongoing++;
                    }
                }

                tvUpcomingCount.setText(String.valueOf(upcoming));
                tvOngoingCount.setText(String.valueOf(ongoing));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        DashboardActivity.this,
                        "Failed to load booking summary: "
                                + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        };

        userReservationsQuery.addValueEventListener(bookingListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (userReservationsQuery != null && bookingListener != null) {
            userReservationsQuery.removeEventListener(bookingListener);
        }
    }
}
