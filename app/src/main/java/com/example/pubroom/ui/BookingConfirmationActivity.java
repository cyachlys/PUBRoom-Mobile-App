package com.example.pubroom.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class BookingConfirmationActivity extends AppCompatActivity {

    private TextView tvConfirmLocation;
    private TextView tvConfirmRoom;
    private TextView tvConfirmDate;
    private TextView tvConfirmStartTime;
    private TextView tvConfirmEndTime;
    private TextView tvConfirmPurpose;
    private TextView tvConfirmParticipants;

    private Button btnDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        tvConfirmLocation = findViewById(R.id.tvConfirmLocation);
        tvConfirmRoom = findViewById(R.id.tvConfirmRoom);
        tvConfirmDate = findViewById(R.id.tvConfirmDate);
        tvConfirmStartTime = findViewById(R.id.tvConfirmStartTime);
        tvConfirmEndTime = findViewById(R.id.tvConfirmEndTime);
        tvConfirmPurpose = findViewById(R.id.tvConfirmPurpose);
        tvConfirmParticipants = findViewById(R.id.tvConfirmParticipants);

        btnDone = findViewById(R.id.btnDone);

        String location = getIntent().getStringExtra("location");
        String room = getIntent().getStringExtra("room");
        String date = getIntent().getStringExtra("bookingDate");
        String startTime = getIntent().getStringExtra("startTime");
        String endTime = getIntent().getStringExtra("endTime");
        String purpose = getIntent().getStringExtra("purpose");
        String participants = getIntent().getStringExtra("participants");

        tvConfirmLocation.setText(location);
        tvConfirmRoom.setText(room);
        tvConfirmDate.setText(date);
        tvConfirmStartTime.setText(startTime);
        tvConfirmEndTime.setText(endTime);
        tvConfirmPurpose.setText(purpose);
        tvConfirmParticipants.setText(participants);

        btnDone.setOnClickListener(v -> finish());
    }
}
