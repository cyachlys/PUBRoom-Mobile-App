package com.example.pubroom.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.pubroom.R;

public class BottomNavHelper {

    public static void setup(Activity activity, int selectedId) {

        int[] navIds = {
                R.id.navHome,
                R.id.navRooms,
                R.id.navBookings,
                R.id.navProfile
        };

        Class<?>[] destinations = {
                DashboardActivity.class,
                RoomListActivity.class,
                MyReservationsActivity.class,
                ProfileActivity.class
        };

        for (int i = 0; i < navIds.length; i++) {

            View navItem = activity.findViewById(navIds[i]);

            if (navItem == null) continue;

            boolean selected = navIds[i] == selectedId;

            navItem.setBackgroundColor(
                    selected ? Color.parseColor("#EAF2F5") : Color.TRANSPARENT
            );

            if (navItem instanceof LinearLayout) {
                LinearLayout layout = (LinearLayout) navItem;

                for (int j = 0; j < layout.getChildCount(); j++) {
                    View child = layout.getChildAt(j);

                    if (child instanceof TextView) {
                        ((TextView) child).setTextColor(
                                selected
                                        ? Color.parseColor("#397A8C")
                                        : Color.parseColor("#64748B")
                        );
                    }
                }
            }

            final Class<?> destination = destinations[i];

            navItem.setOnClickListener(v -> {
                if (activity.getClass() != destination) {
                    Intent intent = new Intent(activity, destination);
                    activity.startActivity(intent);
                    activity.finish();
                }
            });
        }
    }
}