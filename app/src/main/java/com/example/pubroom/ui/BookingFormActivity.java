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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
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
    private EditText etPurpose;

    private SeekBar seekBarParticipants;
    private TextView tvParticipantsValue;
    private CheckBox cbConfirmBooking;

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

                            Toast.makeText(
                                    this,
                                    "Student ID card photo selected.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        selectedRoomFromList =
                getIntent().getStringExtra("selectedRoom");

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
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        btnUploadStudentId.setOnClickListener(v ->
                imagePicker.launch("image/*")
        );

        btnSubmitBooking.setOnClickListener(v ->
                submitBooking()
        );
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

        seekBarParticipants = findViewById(R.id.seekBarParticipants);
        tvParticipantsValue = findViewById(R.id.tvParticipantsValue);
        cbConfirmBooking = findViewById(R.id.cbConfirmBooking);

        ivStudentIdPreview =
                findViewById(R.id.ivStudentIdPreview);

        btnUploadStudentId =
                findViewById(R.id.btnUploadStudentId);

        btnSubmitBooking =
                findViewById(R.id.btnSubmitBooking);

        seekBarParticipants.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        int participants = progress + 1;

                        tvParticipantsValue.setText(
                                participants +
                                        (participants == 1
                                                ? " Participant"
                                                : " Participants")
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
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

        String[] roomList = position == 0
                ? mainLibraryRooms
                : libraryCornerRooms;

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

            DatePickerDialog dialog = new DatePickerDialog(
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

            dialog.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            dialog.show();
        });
    }

    private void setupTimePickers() {

        etStartTime.setOnClickListener(v ->
                showTimePicker(etStartTime)
        );

        etEndTime.setOnClickListener(v ->
                showTimePicker(etEndTime)
        );
    }

    private void showTimePicker(EditText targetField) {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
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

        dialog.show();
    }

    private int convertTimeToMinutes(String time) {

        try {

            String[] parts = time.split("\\.");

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

    private void submitBooking() {

        String fullName =
                etFullName.getText().toString().trim();

        String batch =
                etBatch.getText().toString().trim();

        String studentId =
                etStudentId.getText().toString().trim();

        String bookingDate =
                etBookingDate.getText().toString().trim();

        String startTime =
                etStartTime.getText().toString().trim();

        String endTime =
                etEndTime.getText().toString().trim();

        String purpose =
                etPurpose.getText().toString().trim();

        String participants = String.valueOf(
                seekBarParticipants.getProgress() + 1
        );

        if (fullName.isEmpty()
                || batch.isEmpty()
                || studentId.isEmpty()) {

            showMessage(
                    "Please complete your student information."
            );
            return;
        }

        if (studentIdImageUri == null) {

            showMessage(
                    "Please upload your Student ID Card photo."
            );
            return;
        }

        if (bookingDate.isEmpty()
                || startTime.isEmpty()
                || endTime.isEmpty()
                || purpose.isEmpty()) {

            showMessage(
                    "Please complete all booking fields."
            );
            return;
        }

        if (!cbConfirmBooking.isChecked()) {

            showMessage(
                    "Please confirm that your booking information is correct."
            );
            return;
        }

        if (spinnerLocation.getSelectedItem() == null
                || spinnerRoom.getSelectedItem() == null) {

            showMessage("Please select a location and room.");
            return;
        }

        int startMinutes = convertTimeToMinutes(startTime);
        int endMinutes = convertTimeToMinutes(endTime);

        if (startMinutes < 0 || endMinutes < 0) {

            showMessage("Please select valid booking times.");
            return;
        }

        if (startMinutes >= endMinutes) {

            showMessage(
                    "End time must be later than start time."
            );
            return;
        }

        if (endMinutes > 21 * 60) {

            showMessage(
                    "Booking is only allowed until 21:00."
            );
            return;
        }

        String location =
                spinnerLocation.getSelectedItem().toString();

        String room =
                spinnerRoom.getSelectedItem().toString();

        Intent intent = new Intent(
                BookingFormActivity.this,
                BookingConfirmationActivity.class
        );

        intent.putExtra("fullName", fullName);
        intent.putExtra("batch", batch);
        intent.putExtra("studentId", studentId);

        intent.putExtra(
                "studentIdImage",
                studentIdImageUri.toString()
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

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
