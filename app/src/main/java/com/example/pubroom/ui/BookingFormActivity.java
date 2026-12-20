
package com.example.pubroom.ui;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class BookingFormActivity extends AppCompatActivity {

    private Spinner spinnerLocation, spinnerRoom;
    private EditText etBookingDate, etStartTime, etEndTime;
    private EditText etPurpose, etParticipants;
    private Button btnSubmitBooking;

    private final String[] locations = {
            "Main Library",
            "Library Corner"
    };

    private final String[] mainLibraryRooms = {
            "Discussion Room 1",
            "Discussion Room 2"
    };

    private final String[] libraryCornerRooms = {
            "Room 1",
            "Room 2",
            "Room 3",
            "Room 4",
            "Room 5",
            "Room 6"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        spinnerLocation = findViewById(R.id.spinnerLocation);
        spinnerRoom = findViewById(R.id.spinnerRoom);

        etBookingDate = findViewById(R.id.etBookingDate);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);
        etPurpose = findViewById(R.id.etPurpose);
        etParticipants = findViewById(R.id.etParticipants);

        btnSubmitBooking = findViewById(R.id.btnSubmitBooking);

        setupLocationSpinner();
        setupInitialRoomSpinner();

        spinnerLocation.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateRoomSpinner(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        // Start Time Picker
        etStartTime.setOnClickListener(v -> showTimePicker(etStartTime));

        // End Time Picker
        etEndTime.setOnClickListener(v -> showTimePicker(etEndTime));

        btnSubmitBooking.setOnClickListener(v -> submitBooking());
    }

    private void showTimePicker(EditText editText) {

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    String selectedTime = String.format(
                            Locale.getDefault(),
                            "%02d.%02d",
                            hourOfDay,
                            minute
                    );

                    editText.setText(selectedTime);
                },
                9,
                0,
                true
        );

        timePicker.setTitle("Select Time");
        timePicker.show();
    }

    private void setupLocationSpinner() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                locations
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerLocation.setAdapter(adapter);
    }

    private void setupInitialRoomSpinner() {

        String[] initialRoom = {"Select location first"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                initialRoom
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerRoom.setAdapter(adapter);
        spinnerRoom.setEnabled(false);
    }

    private void updateRoomSpinner(int position) {

        List<String> roomList;

        if (position == 0) {
            roomList = Arrays.asList(mainLibraryRooms);
        } else {
            roomList = Arrays.asList(libraryCornerRooms);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roomList
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerRoom.setAdapter(adapter);
        spinnerRoom.setEnabled(true);
    }

    private void submitBooking() {

        String location = spinnerLocation.getSelectedItem().toString();
        String room = spinnerRoom.getSelectedItem().toString();

        String bookingDate = etBookingDate.getText().toString().trim();
        String startTime = etStartTime.getText().toString().trim();
        String endTime = etEndTime.getText().toString().trim();
        String purpose = etPurpose.getText().toString().trim();
        String participants = etParticipants.getText().toString().trim();

        if (bookingDate.isEmpty() || startTime.isEmpty()
                || endTime.isEmpty() || purpose.isEmpty()
                || participants.isEmpty()) {

            Toast.makeText(this,
                    "Please complete all booking fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int participantCount;

        try {
            participantCount = Integer.parseInt(participants);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Please enter a valid number of participants.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (participantCount <= 0) {
            Toast.makeText(this,
                    "Participants must be at least 1.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(
                BookingFormActivity.this,
                BookingConfirmationActivity.class
        );

        intent.putExtra("location", location);
        intent.putExtra("room", room);
        intent.putExtra("bookingDate", bookingDate);
        intent.putExtra("startTime", startTime);
        intent.putExtra("endTime", endTime);
        intent.putExtra("purpose", purpose);
        intent.putExtra("participants", participants);

        startActivity(intent);
    }
}
