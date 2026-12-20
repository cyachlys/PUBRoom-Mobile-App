package com.example.pubroom.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.pubroom.model.Room;
import com.example.pubroom.model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PUBRoom.db";
    private static final int DATABASE_VERSION = 1;

    // ROOM TABLE
    private static final String TABLE_ROOMS = "Rooms";

    private static final String ROOM_ID = "room_id";
    private static final String ROOM_NAME = "room_name";
    private static final String CAPACITY = "capacity";
    private static final String LOCATION = "location";
    private static final String FACILITIES = "facilities";
    private static final String AVAILABILITY = "availability";

    // RESERVATION TABLE
    private static final String TABLE_RESERVATIONS = "Reservations";

    private static final String RESERVATION_ID = "reservation_id";
    private static final String FULL_NAME = "full_name";
    private static final String BATCH = "batch";
    private static final String STUDENT_ID = "student_id";
    private static final String STUDENT_IMAGE = "student_image";
    private static final String BOOKING_DATE = "booking_date";
    private static final String START_TIME = "start_time";
    private static final String END_TIME = "end_time";
    private static final String PURPOSE = "purpose";
    private static final String PARTICIPANTS = "participants";
    private static final String STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createRoomsTable =
                "CREATE TABLE " + TABLE_ROOMS + " (" +
                        ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        ROOM_NAME + " TEXT NOT NULL, " +
                        CAPACITY + " INTEGER NOT NULL, " +
                        LOCATION + " TEXT NOT NULL, " +
                        FACILITIES + " TEXT, " +
                        AVAILABILITY + " INTEGER DEFAULT 1, " +
                        "UNIQUE(" + ROOM_NAME + ", " + LOCATION + "))";

        db.execSQL(createRoomsTable);

        String createReservationsTable =
                "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
                        RESERVATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        FULL_NAME + " TEXT NOT NULL, " +
                        BATCH + " TEXT NOT NULL, " +
                        STUDENT_ID + " TEXT NOT NULL, " +
                        STUDENT_IMAGE + " TEXT, " +
                        ROOM_ID + " INTEGER NOT NULL, " +
                        BOOKING_DATE + " TEXT NOT NULL, " +
                        START_TIME + " TEXT NOT NULL, " +
                        END_TIME + " TEXT NOT NULL, " +
                        PURPOSE + " TEXT NOT NULL, " +
                        PARTICIPANTS + " INTEGER NOT NULL, " +
                        STATUS + " TEXT DEFAULT 'Pending', " +
                        "FOREIGN KEY (" + ROOM_ID + ") REFERENCES " +
                        TABLE_ROOMS + "(" + ROOM_ID + "))";

        db.execSQL(createReservationsTable);

        insertDummyRooms(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);

        onCreate(db);
    }

    // INSERT DUMMY ROOMS

    private void insertDummyRooms(SQLiteDatabase db) {

        String[] locations = {
                "Main Library",
                "Library Corner"
        };

        String[][] rooms = {
                {"Discussion Room 1", "Discussion Room 2"},
                {"Room 1", "Room 2", "Room 3",
                        "Room 4", "Room 5", "Room 6"}
        };

        for (int i = 0; i < locations.length; i++) {

            for (String room : rooms[i]) {

                ContentValues values = new ContentValues();

                values.put(ROOM_NAME, room);
                values.put(LOCATION, locations[i]);

                // Capacity must be confirmed before booking.
                values.put(CAPACITY, 0);

                values.put(FACILITIES, "");
                values.put(AVAILABILITY, 1);

                db.insert(TABLE_ROOMS, null, values);
            }
        }
    }

    // CREATE ROOM

    public boolean addRoom(Room room) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(ROOM_NAME, room.getRoomName());
        values.put(CAPACITY, room.getCapacity());
        values.put(LOCATION, room.getLocation());
        values.put(FACILITIES, room.getFacilities());
        values.put(AVAILABILITY, room.isAvailable() ? 1 : 0);

        long result = db.insert(TABLE_ROOMS, null, values);

        return result != -1;
    }

    // READ ROOMS

    public ArrayList<Room> getAllRooms() {

        ArrayList<Room> roomList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ROOMS,
                null
        );

        if (cursor.moveToFirst()) {

            do {

                Room room = new Room(
                        cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ROOM_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(CAPACITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FACILITIES)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(AVAILABILITY)) == 1
                );

                roomList.add(room);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return roomList;
    }

    // UPDATE ROOM

    public boolean updateRoom(Room room) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(ROOM_NAME, room.getRoomName());
        values.put(CAPACITY, room.getCapacity());
        values.put(LOCATION, room.getLocation());
        values.put(FACILITIES, room.getFacilities());
        values.put(AVAILABILITY, room.isAvailable() ? 1 : 0);

        int result = db.update(
                TABLE_ROOMS,
                values,
                ROOM_ID + "=?",
                new String[]{String.valueOf(room.getRoomId())}
        );

        return result > 0;
    }

    // DELETE ROOM

    public boolean deleteRoom(int roomId) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_RESERVATIONS +
                        " WHERE " + ROOM_ID + "=?",
                new String[]{String.valueOf(roomId)}
        );

        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count > 0) {
            return false;
        }

        int result = db.delete(
                TABLE_ROOMS,
                ROOM_ID + "=?",
                new String[]{String.valueOf(roomId)}
        );

        return result > 0;
    }

    // UPDATE ROOM CAPACITY

    public boolean updateRoomCapacity(int roomId, int capacity) {

        if (capacity <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CAPACITY, capacity);

        int result = db.update(
                TABLE_ROOMS,
                values,
                ROOM_ID + "=?",
                new String[]{String.valueOf(roomId)}
        );

        return result > 0;
    }

    // CHECK BOOKING AVAILABILITY

    public boolean isRoomAvailable(
            int roomId,
            String date,
            String startTime,
            String endTime) {

        if (!isValidTimeRange(startTime, endTime)) {
            return false;
        }

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_RESERVATIONS +
                        " WHERE " + ROOM_ID + "=?" +
                        " AND " + BOOKING_DATE + "=?" +
                        " AND " + STATUS + " NOT IN ('Rejected', 'Cancelled')" +
                        " AND " + START_TIME + " < ?" +
                        " AND " + END_TIME + " > ?",
                new String[]{
                        String.valueOf(roomId),
                        date,
                        endTime,
                        startTime
                }
        );

        cursor.moveToFirst();

        boolean available = cursor.getInt(0) == 0;

        cursor.close();

        return available;
    }

    // VALIDATE TIME

    private boolean isValidTimeRange(String startTime, String endTime) {

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat("HH.mm", Locale.US);

            format.setLenient(false);

            Date start = format.parse(startTime);
            Date end = format.parse(endTime);

            return start != null && end != null && start.before(end);

        } catch (ParseException e) {
            return false;
        }
    }

    // CREATE RESERVATION

    public long addReservation(Reservation reservation) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor roomCursor = db.rawQuery(
                "SELECT " + ROOM_ID + ", " + CAPACITY + ", " +
                        AVAILABILITY +
                        " FROM " + TABLE_ROOMS +
                        " WHERE " + ROOM_NAME + "=? AND " + LOCATION + "=?",
                new String[]{
                        reservation.getRoomName(),
                        reservation.getLocation()
                }
        );

        if (!roomCursor.moveToFirst()) {
            roomCursor.close();
            return -1;
        }

        int roomId = roomCursor.getInt(0);
        int capacity = roomCursor.getInt(1);
        boolean active = roomCursor.getInt(2) == 1;

        roomCursor.close();

        if (!active) {
            return -1;
        }

        if (!isRoomAvailable(
                roomId,
                reservation.getBookingDate(),
                reservation.getStartTime(),
                reservation.getEndTime())) {
            return -1;
        }

        ContentValues values = new ContentValues();

        values.put(FULL_NAME, reservation.getFullName());
        values.put(BATCH, reservation.getBatch());
        values.put(STUDENT_ID, reservation.getStudentId());
        values.put(STUDENT_IMAGE, reservation.getStudentIdImage());
        values.put(ROOM_ID, roomId);
        values.put(BOOKING_DATE, reservation.getBookingDate());
        values.put(START_TIME, reservation.getStartTime());
        values.put(END_TIME, reservation.getEndTime());
        values.put(PURPOSE, reservation.getPurpose());
        values.put(PARTICIPANTS, reservation.getParticipantCount());
        values.put(STATUS, reservation.getStatus());

        return db.insert(TABLE_RESERVATIONS, null, values);
    }

    // READ RESERVATIONS

    public ArrayList<Reservation> getReservationsByStudentId(
            String studentId) {

        ArrayList<Reservation> reservationList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT Reservations.*, Rooms." + ROOM_NAME +
                        ", Rooms." + LOCATION +
                        " FROM " + TABLE_RESERVATIONS +
                        " INNER JOIN " + TABLE_ROOMS +
                        " ON Reservations." + ROOM_ID +
                        " = Rooms." + ROOM_ID +
                        " WHERE Reservations." + STUDENT_ID + "=?",
                new String[]{studentId}
        );

        if (cursor.moveToFirst()) {

            do {

                Reservation reservation = new Reservation(
                        cursor.getInt(cursor.getColumnIndexOrThrow(RESERVATION_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FULL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BATCH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(STUDENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(STUDENT_IMAGE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ROOM_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BOOKING_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(START_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(END_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(PURPOSE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(PARTICIPANTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(STATUS))
                );

                reservationList.add(reservation);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return reservationList;
    }

    // UPDATE RESERVATION STATUS

    public boolean updateReservationStatus(
            int reservationId,
            String status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(STATUS, status);

        int result = db.update(
                TABLE_RESERVATIONS,
                values,
                RESERVATION_ID + "=?",
                new String[]{String.valueOf(reservationId)}
        );

        return result > 0;
    }

    // DELETE RESERVATION

    public boolean deleteReservation(int reservationId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_RESERVATIONS,
                RESERVATION_ID + "=?",
                new String[]{String.valueOf(reservationId)}
        );

        return result > 0;
    }
}
