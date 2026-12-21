
package com.example.pubroom.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pubroom.R;

public class RoomListActivity extends AppCompatActivity {

    private EditText etSearchRoom;
    private LinearLayout roomListContainer;

    private String selectedCategory = "All";
    private String searchKeyword = "";

    private final String[] roomNames = {
            "Discussion Room A",
            "Meeting Room B",
            "Discussion Room C"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        BottomNavHelper.setup(this, R.id.navRooms);

        etSearchRoom = findViewById(R.id.etSearchRoom);
        roomListContainer = findViewById(R.id.roomListContainer);

        etSearchRoom.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                searchKeyword = s.toString().trim().toLowerCase();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        findViewById(R.id.btnAllRooms).setOnClickListener(v -> {
            selectedCategory = "All";
            applyFilters();
        });

        findViewById(R.id.btnStudyRooms).setOnClickListener(v -> {
            selectedCategory = "Study";
            applyFilters();
        });

        findViewById(R.id.btnMeetingRooms).setOnClickListener(v -> {
            selectedCategory = "Meeting";
            applyFilters();
        });

        setupRoomButtons();
    }

    private void applyFilters() {

        for (int i = 0; i < roomListContainer.getChildCount(); i++) {

            View card = roomListContainer.getChildAt(i);

            TextView roomName = card.findViewById(R.id.tvRoomName);

            if (roomName == null) {
                continue;
            }

            String name = roomName.getText()
                    .toString()
                    .toLowerCase();

            TextView roomType = null;

            if (card instanceof LinearLayout) {
                LinearLayout layout = (LinearLayout) card;

                if (layout.getChildCount() > 0) {
                    View firstChild = layout.getChildAt(0);

                    if (firstChild instanceof TextView) {
                        roomType = (TextView) firstChild;
                    }
                }
            }

            String type = roomType == null
                    ? ""
                    : roomType.getText().toString().toLowerCase();

            boolean matchesSearch = name.contains(searchKeyword);

            boolean matchesCategory =
                    selectedCategory.equals("All")
                            || (selectedCategory.equals("Study")
                            && type.contains("study"))
                            || (selectedCategory.equals("Meeting")
                            && type.contains("meeting"));

            card.setVisibility(
                    matchesSearch && matchesCategory
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }

    private void setupRoomButtons() {

        int[] buttonIds = {
                R.id.btnDetails1,
                R.id.btnDetails2,
                R.id.btnDetails3
        };

        for (int i = 0; i < buttonIds.length; i++) {

            final int index = i;

            Button button = findViewById(buttonIds[i]);

            button.setOnClickListener(v -> {

                Intent intent = new Intent(
                        RoomListActivity.this,
                        BookingFormActivity.class
                );

                intent.putExtra("selectedRoom", roomNames[index]);

                intent.putExtra(
                        "location",
                        "Main Library"
                );

                startActivity(intent);
            });
        }
    }
}
