package com.example.pubroom.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ReservationDetailActivity extends AppCompatActivity {

    private TextView tvRoom, tvDate, tvTime;
    private TextView tvPurpose, tvParticipants, tvStatus;

    private Button btnBack, btnCancelBooking;

    private DatabaseReference reservationRef;

    private String reservationId;
    private String currentStatus;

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
        btnCancelBooking = findViewById(R.id.btnCancelBooking);

        reservationId = getIntent().getStringExtra("reservationId");
        currentStatus = getIntent().getStringExtra("status");

        tvRoom.setText(getIntent().getStringExtra("room"));
        tvDate.setText(getIntent().getStringExtra("date"));
        tvTime.setText(getIntent().getStringExtra("time"));
        tvPurpose.setText(getIntent().getStringExtra("purpose"));
        tvParticipants.setText(getIntent().getStringExtra("participants"));
        tvStatus.setText(currentStatus);

        btnBack.setOnClickListener(v -> finish());

        if (reservationId == null || reservationId.isEmpty()) {
            btnCancelBooking.setEnabled(false);
            btnCancelBooking.setVisibility(Button.GONE);
            return;
        }

        reservationRef = FirebaseDatabase.getInstance(
                "https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("reservations").child(reservationId);

        updateCancelButton();

        btnCancelBooking.setOnClickListener(v -> showCancelConfirmation());
    }

    private void updateCancelButton() {
        boolean canCancel = currentStatus != null
                && currentStatus.equalsIgnoreCase("Upcoming");

        btnCancelBooking.setVisibility(
                canCancel ? Button.VISIBLE : Button.GONE
        );
    }

    private void showCancelConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this reservation?")
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Yes, Cancel", (dialog, which) -> cancelBooking())
                .show();
    }

    private void cancelBooking() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Please login first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String currentUserId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        btnCancelBooking.setEnabled(false);

        reservationRef.get().addOnCompleteListener(task -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            if (!task.isSuccessful() || task.getResult() == null
                    || !task.getResult().exists()) {

                btnCancelBooking.setEnabled(true);

                Toast.makeText(
                        this,
                        "Failed to find this reservation.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            DataSnapshot snapshot = task.getResult();

            String ownerId = getValue(snapshot, "userId");
            String savedStatus = getValue(snapshot, "status");
            String date = getValue(snapshot, "bookingDate");
            String start = getValue(snapshot, "startTime");
            String end = getValue(snapshot, "endTime");

            if (!currentUserId.equals(ownerId)) {
                btnCancelBooking.setEnabled(true);

                Toast.makeText(
                        this,
                        "You are not allowed to cancel this booking.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            String latestStatus = BookingStatusHelper.getStatus(
                    savedStatus,
                    date,
                    start,
                    end
            );

            if (!latestStatus.equalsIgnoreCase("Upcoming")) {
                currentStatus = latestStatus;
                tvStatus.setText(latestStatus);
                updateCancelButton();

                Toast.makeText(
                        this,
                        "Only Upcoming bookings can be cancelled.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            reservationRef.child("status").setValue("Cancelled")
                    .addOnCompleteListener(updateTask -> {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (updateTask.isSuccessful()) {

                            currentStatus = "Cancelled";
                            tvStatus.setText("Cancelled");

                            btnCancelBooking.setVisibility(Button.GONE);

                            Toast.makeText(
                                    this,
                                    "Booking cancelled successfully.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            btnCancelBooking.setEnabled(true);

                            Toast.makeText(
                                    this,
                                    "Failed to cancel booking.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });
    }

    private String getValue(DataSnapshot snapshot, String field) {
        Object value = snapshot.child(field).getValue();

        return value == null ? "" : String.valueOf(value);
    }
}