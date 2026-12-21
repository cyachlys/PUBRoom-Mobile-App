
package com.example.pubroom.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class BookingConfirmationActivity extends AppCompatActivity {

    private TextView tvConfirmFullName, tvConfirmBatch, tvConfirmStudentId;
    private TextView tvConfirmLocation, tvConfirmRoom, tvConfirmDate;
    private TextView tvConfirmStartTime, tvConfirmEndTime;
    private TextView tvConfirmPurpose, tvConfirmParticipants;

    private ImageView ivConfirmStudentId;
    private Button btnDone;

    private DatabaseReference reservationsRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        mAuth = FirebaseAuth.getInstance();

        reservationsRef = FirebaseDatabase.getInstance(
                "https://pubroom-e2836-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("reservations");

        tvConfirmFullName = findViewById(R.id.tvConfirmFullName);
        tvConfirmBatch = findViewById(R.id.tvConfirmBatch);
        tvConfirmStudentId = findViewById(R.id.tvConfirmStudentId);

        tvConfirmLocation = findViewById(R.id.tvConfirmLocation);
        tvConfirmRoom = findViewById(R.id.tvConfirmRoom);
        tvConfirmDate = findViewById(R.id.tvConfirmDate);
        tvConfirmStartTime = findViewById(R.id.tvConfirmStartTime);
        tvConfirmEndTime = findViewById(R.id.tvConfirmEndTime);
        tvConfirmPurpose = findViewById(R.id.tvConfirmPurpose);
        tvConfirmParticipants = findViewById(R.id.tvConfirmParticipants);

        ivConfirmStudentId = findViewById(R.id.ivConfirmStudentId);
        btnDone = findViewById(R.id.btnDone);

        displayReservationDetails();

        btnDone.setOnClickListener(v -> saveReservation());
    }

    private void displayReservationDetails() {
        tvConfirmFullName.setText(getIntent().getStringExtra("fullName"));
        tvConfirmBatch.setText(getIntent().getStringExtra("batch"));
        tvConfirmStudentId.setText(getIntent().getStringExtra("studentId"));

        tvConfirmLocation.setText(getIntent().getStringExtra("location"));
        tvConfirmRoom.setText(getIntent().getStringExtra("room"));
        tvConfirmDate.setText(getIntent().getStringExtra("bookingDate"));

        tvConfirmStartTime.setText(getIntent().getStringExtra("startTime"));
        tvConfirmEndTime.setText(getIntent().getStringExtra("endTime"));

        tvConfirmPurpose.setText(getIntent().getStringExtra("purpose"));
        tvConfirmParticipants.setText(
                getIntent().getStringExtra("participants")
        );

        String imageUriString = getIntent().getStringExtra("studentIdImage");

        if (imageUriString != null && !imageUriString.isEmpty()) {
            ivConfirmStudentId.setImageURI(Uri.parse(imageUriString));
        }
    }

    private String getExtra(String key) {
        String value = getIntent().getStringExtra(key);
        return value == null ? "" : value.trim();
    }

    private void saveReservation() {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            showMessage("Please login first.");
            return;
        }

        String room = getExtra("room");
        String location = getExtra("location");
        String date = getExtra("bookingDate");
        String startTime = getExtra("startTime");
        String endTime = getExtra("endTime");

        if (room.isEmpty() || location.isEmpty() || date.isEmpty()
                || startTime.isEmpty() || endTime.isEmpty()) {
            showMessage("Incomplete reservation information.");
            return;
        }

        int newStart = convertTimeToMinutes(startTime);
        int newEnd = convertTimeToMinutes(endTime);

        if (newStart < 0 || newEnd < 0 || newStart >= newEnd) {
            showMessage("Invalid booking time. Please check your time selection.");
            return;
        }

        if (newEnd > 21 * 60) {
            showMessage("Booking is only allowed until 21:00.");
            return;
        }

        btnDone.setEnabled(false);
        btnDone.setText("Checking availability...");

        reservationsRef.get()
                .addOnSuccessListener(snapshot -> {
                    boolean isOverlapping = false;

                    for (DataSnapshot item : snapshot.getChildren()) {
                        String existingRoom = getValue(item, "roomName");
                        String existingLocation = getValue(item, "location");
                        String existingDate = getValue(item, "bookingDate");
                        String existingStartTime = getValue(item, "startTime");
                        String existingEndTime = getValue(item, "endTime");
                        String status = getValue(item, "status");

                        if (existingRoom.isEmpty()
                                || existingLocation.isEmpty()
                                || existingDate.isEmpty()
                                || existingStartTime.isEmpty()
                                || existingEndTime.isEmpty()) {
                            continue;
                        }

                        if ("Rejected".equalsIgnoreCase(status)
                                || "Cancelled".equalsIgnoreCase(status)) {
                            continue;
                        }

                        boolean sameRoom = room.equalsIgnoreCase(existingRoom)
                                && location.equalsIgnoreCase(existingLocation);

                        boolean sameDate = date.equals(existingDate);

                        if (sameRoom && sameDate) {
                            int existingStart =
                                    convertTimeToMinutes(existingStartTime);
                            int existingEnd =
                                    convertTimeToMinutes(existingEndTime);

                            if (existingStart < 0 || existingEnd < 0) {
                                continue;
                            }

                            boolean overlap =
                                    existingStart < newEnd
                                            && existingEnd > newStart;

                            if (overlap) {
                                isOverlapping = true;
                                break;
                            }
                        }
                    }

                    if (isOverlapping) {
                        resetDoneButton();
                        showMessage(
                                "This room is already booked at that time. Please choose another time."
                        );
                        return;
                    }

                    btnDone.setText("Saving reservation...");
                    saveReservationToFirebase(user);
                })
                .addOnFailureListener(error -> {
                    resetDoneButton();
                    showMessage(
                            "Unable to check room availability: "
                                    + error.getMessage()
                    );
                });
    }

    private String getValue(DataSnapshot snapshot, String field) {
        Object value = snapshot.child(field).getValue();
        return value == null ? "" : String.valueOf(value).trim();
    }

    private int convertTimeToMinutes(String time) {
        try {
            String normalized = time.trim().replace(":", ".");
            String[] parts = normalized.split("\\.");

            if (parts.length != 2) {
                return -1;
            }

            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            if (hour < 0 || hour > 23
                    || minute < 0 || minute > 59) {
                return -1;
            }

            return hour * 60 + minute;

        } catch (Exception e) {
            return -1;
        }
    }

    private void saveReservationToFirebase(FirebaseUser user) {
        String reservationId = reservationsRef.push().getKey();

        if (reservationId == null) {
            resetDoneButton();
            showMessage("Unable to create reservation ID.");
            return;
        }

        Map<String, Object> reservation = new HashMap<>();

        reservation.put("reservationId", reservationId);
        reservation.put("userId", user.getUid());
        reservation.put("fullName", getExtra("fullName"));
        reservation.put("batch", getExtra("batch"));
        reservation.put("studentId", getExtra("studentId"));
        reservation.put("studentIdImage", getExtra("studentIdImage"));
        reservation.put("location", getExtra("location"));
        reservation.put("roomName", getExtra("room"));
        reservation.put("bookingDate", getExtra("bookingDate"));
        reservation.put("startTime", getExtra("startTime"));
        reservation.put("endTime", getExtra("endTime"));
        reservation.put("purpose", getExtra("purpose"));

        try {
            reservation.put(
                    "participants",
                    Integer.parseInt(getExtra("participants"))
            );
        } catch (Exception e) {
            reservation.put("participants", 0);
        }

        reservation.put("status", "Upcoming");

        reservationsRef.child(reservationId)
                .setValue(reservation)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        showMessage("Reservation submitted successfully!");
                        finish();
                    } else {
                        resetDoneButton();

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";

                        showMessage("Failed to save reservation: " + errorMessage);
                    }
                });
    }

    private void resetDoneButton() {
        btnDone.setEnabled(true);
        btnDone.setText("Done");
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
