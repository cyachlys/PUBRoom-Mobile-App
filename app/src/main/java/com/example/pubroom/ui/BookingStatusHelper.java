
package com.example.pubroom.ui;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BookingStatusHelper {

    public static String getStatus(
            String savedStatus,
            String bookingDate,
            String startTime,
            String endTime) {

        if (savedStatus != null) {
            if (savedStatus.equalsIgnoreCase("Rejected")
                    || savedStatus.equalsIgnoreCase("Cancelled")) {
                return savedStatus;
            }
        }

        try {
            SimpleDateFormat dateFormat =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

            dateFormat.setLenient(false);

            Date start = dateFormat.parse(
                    bookingDate + " " + startTime.replace(".", ":")
            );

            Date end = dateFormat.parse(
                    bookingDate + " " + endTime.replace(".", ":")
            );

            if (start == null || end == null) {
                return "Upcoming";
            }

            Date now = new Date();

            if (now.before(start)) {
                return "Upcoming";
            } else if (now.before(end)) {
                return "Ongoing";
            } else {
                return "Completed";
            }

        } catch (ParseException e) {
            return "Upcoming";
        }
    }
}
