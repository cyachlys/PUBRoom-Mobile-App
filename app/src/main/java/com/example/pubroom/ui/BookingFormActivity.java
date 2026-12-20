
package com.example.pubroom.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

import java.util.Calendar;
import java.util.Locale;

public class BookingFormActivity extends AppCompatActivity {

    private Spinner spinnerLocation, spinnerRoom;

    private EditText etFullName, etBatch, etStudentId;
    private EditText etBookingDate, etStartTime, etEndTime;
    private EditText etPurpose, etParticipants;

    private ImageView ivStudentIdPreview;
    private Button btnUploadStudentId, btnSubmitBooking;

    private Uri studentIdImageUri;

    private final String[] locations = {
            "Main Library",
            "Library Corner"
    };

    private final String[] mainLibraryRooms = {
            "Discussion Room A",
            "Meeting Room B",
            "Discussion Room C"
    };

    private final String[] libraryCornerRooms = {
            "Room 1",
            "Room 2",
            "Room 3",
            "Room 4",
            "Room 5",
            "Room 6"
    };

    private String selectedRoomFromList;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            studentIdImageUri = uri;
                            ivStudentIdPreview.setImageURI(uri);
                            ivStudentIdPreview.setVisibility(View.VISIBLE);

                            Toast.makeText(this,
                                    "Student ID card photo selected.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        selectedRoomFromList = getIntent().getStringExtra("selectedRoom");

        initializeViews();
        setupLocationSpinner();
        setupDatePicker();
        setupTimePickers();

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

        btnUploadStudentId.setOnClickListener(v ->
                imagePicker.launch("image/*"));

        btnSubmitBooking.setOnClickListener(v ->
                submitBooking());
    }

    private void initializeViews() {
        spinnerLocation = findViewById(R.id.spinnerLocation);
        spinnerRoom = findViewById(R.id.spinnerRoom);

        etFullName = findViewById(R.id.etFullName);
        etBatch = findViewById(R.id.etBatch);
        etStudentId = findViewById(R.id.etStudentId);

        etBookingDate = findViewById(R.id.etBookingDate);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);

        etPurpose = findViewById(R.id.etPurpose);
        etParticipants = findViewById(R.id.etParticipants);

        ivStudentIdPreview = findViewById(R.id.ivStudentIdPreview);
        btnUploadStudentId = findViewById(R.id.btnUploadStudentId);
        btnSubmitBooking = findViewById(R.id.btnSubmitBooking);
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

    private void updateRoomSpinner(int position) {

        String[] roomList;

        if (position == 0) {
            roomList = mainLibraryRooms;
        } else {
            roomList = libraryCornerRooms;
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

        if (selectedRoomFromList != null) {
            for (int i = 0; i < roomList.length; i++) {
                if (roomList[i].equals(selectedRoomFromList)) {
                    spinnerRoom.setSelection(i);
                    break;
                }
            }

            selectedRoomFromList = null;
        }
    }

    private void setupDatePicker() {
        etBookingDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            this,
                            (datePicker, year, month, day) -> {

                                String selectedDate = String.format(
                                        Locale.getDefault(),
                                        "%02d/%02d/%04d",
                                        day,
                                        month + 1,
                                        year
                                );

                                etBookingDate.setText(selectedDate);
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );

            datePickerDialog.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            datePickerDialog.show();
        });
    }

    private void setupTimePickers() {
        etStartTime.setOnClickListener(v ->
                showTimePicker(etStartTime));

        etEndTime.setOnClickListener(v ->
                showTimePicker(etEndTime));
    }

    private void showTimePicker(EditText targetField) {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog =
                new TimePickerDialog(
                        this,
                        (timePicker, selectedHour, selectedMinute) -> {

                            String selectedTime = String.format(
                                    Locale.getDefault(),
                                    "%02d.%02d",
                                    selectedHour,
                                    selectedMinute
                            );

                            targetField.setText(selectedTime);
                        },
                        hour,
                        minute,
                        true
                );

        timePickerDialog.show();
    }

    private void submitBooking() {

        String fullName = etFullName.getText().toString().trim();
        String batch = etBatch.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        String location = spinnerLocation.getSelectedItem().toString();
        String room = spinnerRoom.getSelectedItem().toString();

        String bookingDate = etBookingDate.getText().toString().trim();
        String startTime = etStartTime.getText().toString().trim();
        String endTime = etEndTime.getText().toString().trim();

        String purpose = etPurpose.getText().toString().trim();
        String participants = etParticipants.getText().toString().trim();

        if (fullName.isEmpty() || batch.isEmpty()
                || studentId.isEmpty()) {
            Toast.makeText(this,
                    "Please complete your student information.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (studentIdImageUri == null) {
            Toast.makeText(this,
                    "Please upload your Student ID Card photo.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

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

        intent.putExtra("fullName", fullName);
        intent.putExtra("batch", batch);
        intent.putExtra("studentId", studentId);
        intent.putExtra("studentIdImage", studentIdImageUri.toString());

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
