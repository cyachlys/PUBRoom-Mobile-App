package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pubroom.R;
import com.example.pubroom.adapter.ReservationAdapter;
import com.example.pubroom.adapter.ReservationAdapter.ReservationItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;

public class MyReservationsActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private TextView tvEmpty;
    private ReservationAdapter adapter;
    private ArrayList<ReservationItem> reservationList;

    private DatabaseReference reservationsRef;
    private ValueEventListener reservationListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        rvReservations = findViewById(R.id.rvReservations);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));

        reservationList = new ArrayList<>();

        adapter = new ReservationAdapter(
                this,
                reservationList,
                reservation -> {

                    Intent intent = new Intent(
                            this,
                            ReservationDetailActivity.class
                    );

                    intent.putExtra("reservationId", reservation.reservationId);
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

        BottomNavHelper.setup(this, R.id.navBookings);

        loadReservations();
    }

    private String getValue(
            DataSnapshot data,
            String field,
            String defaultValue) {

        Object value = data.child(field).getValue();

        return value == null
                ? defaultValue
                : String.valueOf(value);
    }

    private void loadReservations() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Please login first.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        reservationsRef = FirebaseDatabase.getInstance(
                "https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("reservations");

        reservationListener = reservationsRef
                .orderByChild("userId")
                .equalTo(userId)
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot) {

                        reservationList.clear();

                        for (DataSnapshot data : snapshot.getChildren()) {

                            String reservationId = data.getKey();

                            String room = getValue(data, "roomName", "-");
                            String date = getValue(data, "bookingDate", "");
                            String start = getValue(data, "startTime", "");
                            String end = getValue(data, "endTime", "");
                            String purpose = getValue(data, "purpose", "-");
                            String savedStatus = getValue(data, "status", "Upcoming");
                            String participants = getValue(data, "participants", "0");

                            String status = BookingStatusHelper.getStatus(
                                    savedStatus,
                                    date,
                                    start,
                                    end
                            );

                            if (!status.equalsIgnoreCase("Upcoming")
                                    && !status.equalsIgnoreCase("Ongoing")) {
                                continue;
                            }

                            String time = start + " - " + end;

                            ReservationItem item = new ReservationItem(
                                    reservationId,
                                    room,
                                    date,
                                    time,
                                    purpose,
                                    status,
                                    participants
                            );

                            reservationList.add(item);
                        }

                        Collections.sort(
                                reservationList,
                                (a, b) -> {
                                    try {
                                        java.text.SimpleDateFormat format =
                                                new java.text.SimpleDateFormat(
                                                        "dd/MM/yyyy HH:mm",
                                                        java.util.Locale.getDefault()
                                                );

                                        java.util.Date dateA = format.parse(
                                                a.date + " " +
                                                        a.time.split(" - ")[0].replace(".", ":")
                                        );

                                        java.util.Date dateB = format.parse(
                                                b.date + " " +
                                                        b.time.split(" - ")[0].replace(".", ":")
                                        );

                                        return dateA.compareTo(dateB);

                                    } catch (Exception e) {
                                        return 0;
                                    }
                                }
                        );

                        adapter.notifyDataSetChanged();

                        if (reservationList.isEmpty()) {
                            tvEmpty.setText("No upcoming or ongoing bookings.");
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvReservations.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvReservations.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error) {

                        Toast.makeText(
                                MyReservationsActivity.this,
                                "Failed to load reservations: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (reservationsRef != null && reservationListener != null) {
            reservationsRef.removeEventListener(reservationListener);
        }
    }
}