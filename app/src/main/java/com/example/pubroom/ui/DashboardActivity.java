package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Bottom Navigation
        BottomNavHelper.setup(this, R.id.navHome);

        // Search Room
        findViewById(R.id.searchRoom).setOnClickListener(v ->
                Toast.makeText(this, "Room search coming soon",
                        Toast.LENGTH_SHORT).show());

        // See All Rooms
        findViewById(R.id.btnViewRooms).setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    RoomListActivity.class
            );
            startActivity(intent);
        });

        // My Bookings
        findViewById(R.id.btnMyBookings).setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    MyReservationsActivity.class
            );
            startActivity(intent);
        });
    }
}