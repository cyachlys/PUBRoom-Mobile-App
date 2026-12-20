
package com.example.pubroom.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class BookingConfirmationActivity extends AppCompatActivity {

    private TextView tvConfirmFullName;
    private TextView tvConfirmBatch;
    private TextView tvConfirmStudentId;

    private TextView tvConfirmLocation;
    private TextView tvConfirmRoom;
    private TextView tvConfirmDate;
    private TextView tvConfirmStartTime;
    private TextView tvConfirmEndTime;
    private TextView tvConfirmPurpose;
    private TextView tvConfirmParticipants;

    private ImageView ivConfirmStudentId;
    private Button btnDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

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

        tvConfirmFullName.setText(getIntent().getStringExtra("fullName"));
        tvConfirmBatch.setText(getIntent().getStringExtra("batch"));
        tvConfirmStudentId.setText(getIntent().getStringExtra("studentId"));

        tvConfirmLocation.setText(getIntent().getStringExtra("location"));
        tvConfirmRoom.setText(getIntent().getStringExtra("room"));
        tvConfirmDate.setText(getIntent().getStringExtra("bookingDate"));
        tvConfirmStartTime.setText(getIntent().getStringExtra("startTime"));
        tvConfirmEndTime.setText(getIntent().getStringExtra("endTime"));
        tvConfirmPurpose.setText(getIntent().getStringExtra("purpose"));
        tvConfirmParticipants.setText(getIntent().getStringExtra("participants"));

        String imageUriString =
                getIntent().getStringExtra("studentIdImage");

        if (imageUriString != null && !imageUriString.isEmpty()) {
            ivConfirmStudentId.setImageURI(Uri.parse(imageUriString));
        }

        btnDone.setOnClickListener(v -> finish());
    }
}
