/**
 *  -------------------------------------------------------------
 *     ██████╗ ██╗      █████╗ ██╗   ██╗██████╗ ██████╗
 *    ██╔════╝ ██║     ██╔══██╗██║   ██║██╔══██╗██╔══██╗
 *    ██║  ███╗██║     ███████║██║   ██║██████╔╝██████╔╝
 *    ██║   ██║██║     ██╔══██║██║   ██║██╔══██╗██╔══██╗
 *    ╚██████╔╝███████╗██║  ██║╚██████╔╝██║  ██║██║  ██║
 *     ╚═════╝ ╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝
 *  -------------------------------------------------------------
 *  Copyright 2026 Popescu "GLauRR" Laurentiu-Georgian
 *  Github page of the project: https://github.com/glaurr/TrainTracker
 *  -------------------------------------------------------------
 */

package com.example.traintracker;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "TrainTrips.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_TRIPS = "trips";

    /**
     * Constructs a new DatabaseHelper.
     *
     * @param context The context to use. This is typically the application or an activity.
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called when the database is created for the first time. This is where the
     * creation of tables and the initial population of the tables should happen.
     *
     * @param db The database.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TRIPS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "start TEXT, stop TEXT, type TEXT, number TEXT, " +
                "km INTEGER, duration INTEGER, " +
                "trip_date TEXT, " +
                "start_time TEXT, " +
                "end_time TEXT, " +
                "month INTEGER, year INTEGER)";
        db.execSQL(createTable);
    }

    /**
     * Called when the database needs to be upgraded. This method is invoked when the
     * `DATABASE_VERSION` is incremented.
     * <p>
     * The current implementation drops the existing table and creates a new one,
     * resulting in the loss of all data. This is a simple upgrade strategy suitable
     * for development.
     * <p>
     * A more robust implementation for production might involve migrating the data
     * from the old table to the new one to prevent data loss. (will get updated in next update)
     *
     * @param db         The database being upgraded.
     * @param oldVersion The old database version.
     * @param newVersion The new database version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIPS);
        onCreate(db);
    }

    /**
     * Adds a new trip record to the database.
     * <p>
     * This method takes detailed information about a train trip and inserts it
     * as a new row in the 'trips' table. It also automatically records the
     * current month and year when the trip is added, which is used for
     * monthly and yearly statistical calculations.
     *
     * @param start      The starting station of the trip.
     * @param stop       The destination station of the trip.
     * @param type       The type of train (e.g., "InterRegio", "Regio").
     * @param number     The train number or identifier.
     * @param km         The total distance of the trip in kilometers.
     * @param duration   The total duration of the trip in minutes.
     * @param dateString The date of the trip in a string format (e.g., "YYYY-MM-DD").
     * @param startTime  The departure time of the trip (e.g., "HH:mm").
     * @param endTime    The arrival time of the trip (e.g., "HH:mm").
     */
    public void addTrip(String start, String stop, String type, String number,
                        int km, int duration, String dateString,
                        String startTime, String endTime) {
        SQLiteDatabase db = this.getWritableDatabase();

        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);

        db.execSQL(
                "INSERT INTO " + TABLE_TRIPS +
                        " (start, stop, type, number, km, duration, trip_date, start_time, end_time, month, year) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                new Object[]{start, stop, type, number, km, duration,
                        dateString, startTime, endTime, currentMonth, currentYear}
        );
        db.close();
    }

    /**
     * Deletes a trip from the database based on its unique ID.
     *
     * @param id The ID of the trip to be deleted.
     */
    public void deleteTrip(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRIPS, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }
    /**
     * Retrieves all trips from the database, ordered by ID in descending order.
     * This ensures that the most recently added trips appear first.
     *
     * @return An {@code ArrayList<Trip>} containing all trip records. The list will be empty if no trips are found.
     */
    public ArrayList<Trip> getAllTrips() {
        ArrayList<Trip> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRIPS + " ORDER BY id DESC", null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(new Trip(
                        cursor.getInt(0),      /// id
                        cursor.getString(1),   /// start
                        cursor.getString(2),   /// stop
                        cursor.getString(3),   /// type
                        cursor.getString(4),   /// number
                        cursor.getInt(5),      /// km
                        cursor.getInt(6),      /// duration
                        cursor.getString(7),   /// date
                        cursor.getString(8),   /// start time
                        cursor.getString(9)    /// end time
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    /**
     * Calculates the total kilometers traveled in the current calendar year.
     * <p>
     * This method retrieves the current year and then calls {@link #getStatsForYear(int)}
     * to query the database for the sum of kilometers for all trips recorded in that year.
     *
     * @return The total number of kilometers traveled in the current year.
     */
    public int getTotalKmThisYear() {
        return getStatsForYear(Calendar.getInstance().get(Calendar.YEAR))[0];
    }

    /**
     * Calculates the total duration of all trips in minutes for the current year.
     * This method retrieves the sum of the 'duration' column for all entries
     * where the 'year' column matches the current calendar year.
     *
     * @return The total duration in minutes for the current year.
     */
    public int getTotalDurationYear() {
        return getStatsForYear(Calendar.getInstance().get(Calendar.YEAR))[1];
    }

    /**
     * Retrieves statistics for a specific year.
     * <p>
     * This method queries the database to calculate the total kilometers traveled and the
     * total duration of trips (in minutes) for a given year.
     *
     * @param year The year for which to calculate the statistics.
     * @return An integer array containing the total kilometers and total duration.
     *         <ul>
     *           <li>{@code results[0]} - The total kilometers.</li>
     *           <li>{@code results[1]} - The total duration in minutes.</li>
     *         </ul>
     *         Returns {@code [0, 0]} if no data is found for the specified year.
     */
    private int[] getStatsForYear(int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        /// the results array will store the total nr of km and time while on train
        int[] results = {0, 0};

        Cursor cursor = db.rawQuery(
                "SELECT SUM(km), SUM(duration) FROM " + TABLE_TRIPS + " WHERE year = ?",
                new String[]{String.valueOf(year)}
        );

        if (cursor.moveToFirst()) {
            results[0] = cursor.getInt(0);
            results[1] = cursor.getInt(1);
        }

        cursor.close();
        db.close();
        return results;
    }

    /**
     * Retrieves statistics for a specific month and year.
     * The statistics include the total distance in kilometers and the total duration in minutes.
     *
     * @param month The month (0-11, where 0 is January) for which to retrieve statistics.
     * @param year  The year for which to retrieve statistics.
     * @return An integer array containing the total kilometers at index 0 and the total duration at index 1.
     *         Returns {0, 0} if no trips are found for the given month and year.
     */
    public int[] getStatsByMonthAndYear(int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        /// same as before, the results stores the total nr of km and time
        int[] results = {0, 0};

        Cursor cursor = db.rawQuery(
                "SELECT SUM(km), SUM(duration) FROM " + TABLE_TRIPS +
                        " WHERE month = ? AND year = ?",
                new String[]{String.valueOf(month), String.valueOf(year)}
        );

        if (cursor.moveToFirst()) {
            results[0] = cursor.getInt(0);
            results[1] = cursor.getInt(1);
        }

        cursor.close();
        db.close();
        return results;
    }

    /**
     * Retrieves a list of distinct years for which trips are recorded in the database,
     * sorted in descending order.
     * <p>
     * This method queries the database for all unique years present in the 'trips' table.
     * It ensures that the current year is always included in the list, even if no trips
     * have been recorded for it yet. The current year will be placed at the beginning of the list
     * if it's not already present.
     *
     * @return A {@code List<String>} containing the available years as strings, sorted in descending order.
     *         The current year is guaranteed to be in this list.
     */
    public List<String> getAvailableYears() {
        List<String> years = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT DISTINCT year FROM " + TABLE_TRIPS + " ORDER BY year DESC", null
        );

        /// adds this year to the list
        if (cursor.moveToFirst()) {
            do {
                years.add(String.valueOf(cursor.getInt(0)));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        String currentYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));

        if (!years.contains(currentYear)) {
            years.add(0, currentYear);
        }
        return years;
    }
}
