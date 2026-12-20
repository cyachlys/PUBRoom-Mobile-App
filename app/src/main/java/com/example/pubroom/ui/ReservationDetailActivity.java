package com.example.pubroom.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class ReservationDetailActivity extends AppCompatActivity {

    private TextView tvRoom, tvDate, tvTime;
    private TextView tvPurpose, tvParticipants, tvStatus;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail);

        tvRoom = findViewById(R.id.tvDetailRoom);
        tvDate = findViewById(R.id.tvDetailDate);
        tvTime = findViewById(R.id.tvDetailTime);
        tvPurpose = findViewById(R.id.tvDetailPurpose);
        tvParticipants = findViewById(R.id.tvDetailParticipants);
        tvStatus = findViewById(R.id.tvDetailStatus);
        btnBack = findViewById(R.id.btnDetailBack);

        tvRoom.setText(getIntent().getStringExtra("room"));
        tvDate.setText(getIntent().getStringExtra("date"));
        tvTime.setText(getIntent().getStringExtra("time"));
        tvPurpose.setText(getIntent().getStringExtra("purpose"));
        tvParticipants.setText(getIntent().getStringExtra("participants"));
        tvStatus.setText(getIntent().getStringExtra("status"));

        btnBack.setOnClickListener(v -> finish());
    }
}

