
package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pubroom.R;
import com.example.pubroom.adapter.ReservationAdapter;
import com.example.pubroom.adapter.ReservationAdapter.ReservationItem;

import java.util.ArrayList;

public class MyReservationsActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private TextView tvEmpty;
    private ReservationAdapter adapter;
    private ArrayList<ReservationItem> reservationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        rvReservations = findViewById(R.id.rvReservations);
        tvEmpty = findViewById(R.id.tvEmpty);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        rvReservations.setLayoutManager(
                new LinearLayoutManager(this)
        );

        reservationList = new ArrayList<>();

        // Temporary sample data
        reservationList.add(new ReservationItem(
                "Meeting Room A",
                "December 15, 2026",
                "09:00 AM - 11:00 AM",
                "Group Discussion",
                "Pending",
                "5"
        ));

        reservationList.add(new ReservationItem(
                "Meeting Room B",
                "December 18, 2026",
                "01:00 PM - 03:00 PM",
                "Project Presentation",
                "Approved",
                "10"
        ));

        adapter = new ReservationAdapter(
                this,
                reservationList,
                reservation -> {
                    Intent intent = new Intent(
                            MyReservationsActivity.this,
                            ReservationDetailActivity.class
                    );

                    intent.putExtra("room", reservation.room);
                    intent.putExtra("date", reservation.date);
                    intent.putExtra("time", reservation.time);
                    intent.putExtra("purpose", reservation.purpose);
                    intent.putExtra("status", reservation.status);
                    intent.putExtra("participants", reservation.participants);

                    startActivity(intent);
                }
        );

        rvReservations.setAdapter(adapter);

        if (reservationList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvReservations.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvReservations.setVisibility(View.VISIBLE);
        }
    }
}
