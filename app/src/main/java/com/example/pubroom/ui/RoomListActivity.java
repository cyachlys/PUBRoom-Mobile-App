
package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class RoomListActivity extends AppCompatActivity {

    private EditText etSearchRoom;
    private LinearLayout roomListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        BottomNavHelper.setup(this, R.id.navRooms);

        etSearchRoom = findViewById(R.id.etSearchRoom);
        roomListContainer = findViewById(R.id.roomListContainer);

        etSearchRoom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                filterRooms(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnAllRooms).setOnClickListener(v ->
                showCategory("All"));

        findViewById(R.id.btnStudyRooms).setOnClickListener(v ->
                showCategory("Study"));

        findViewById(R.id.btnMeetingRooms).setOnClickListener(v ->
                showCategory("Meeting"));

        setupRoomButtons();
    }

    private void filterRooms(String keyword) {
        for (int i = 0; i < roomListContainer.getChildCount(); i++) {
            View card = roomListContainer.getChildAt(i);

            if (card instanceof LinearLayout) {
                TextView roomName = card.findViewById(R.id.tvRoomName);

                if (roomName != null) {
                    boolean matches = roomName.getText()
                            .toString()
                            .toLowerCase()
                            .contains(keyword.toLowerCase());

                    card.setVisibility(
                            matches ? View.VISIBLE : View.GONE
                    );
                }
            }
        }
    }

    private void showCategory(String category) {
        Toast.makeText(this,
                category + " Rooms selected",
                Toast.LENGTH_SHORT).show();
    }

    private void setupRoomButtons() {

        int[] buttonIds = {
                R.id.btnDetails1,
                R.id.btnDetails2,
                R.id.btnDetails3
        };

        for (int i = 0; i < buttonIds.length; i++) {

            final int index = i;

            findViewById(buttonIds[i]).setOnClickListener(v -> {

                String[] roomNames = {
                        "Discussion Room A",
                        "Meeting Room B",
                        "Discussion Room C"
                };

                Intent intent = new Intent(
                        RoomListActivity.this,
                        BookingFormActivity.class
                );

                intent.putExtra("selectedRoom", roomNames[index]);

                startActivity(intent);
            });
        }
    }
}
