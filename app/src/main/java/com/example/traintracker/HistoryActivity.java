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

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {
    DatabaseHelper db;
    ArrayList<Trip> trips;
    TripAdapter adapter;
    ListView listView;

    /**
     * Called when the activity is first created.
     * <p>
     * This method initializes the activity's layout, sets up the database helper,
     * loads the trip data into the ListView, and establishes a long-click listener
     * on the list items to allow for trip deletion.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState(Bundle)}.
     *                           <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listViewHistory);
        db = new DatabaseHelper(this);

        loadData();

        /// in case we want to delete a trip, long press it and the deleting dialog will appear
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Trip selectedTrip = trips.get(position);
            showDeleteDialog(selectedTrip);
            return true;
        });
    }

    /**
     * Loads all trip data from the database and populates the ListView.
     * This method retrieves all trip records using {@link DatabaseHelper#getAllTrips()},
     * initializes a {@link TripAdapter} with the retrieved data, and sets this
     * adapter on the activity's ListView to display the trips.
     */
    private void loadData() {
        trips = db.getAllTrips();
        adapter = new TripAdapter(this, trips);
        listView.setAdapter(adapter);
    }

    /**
     * Displays a confirmation dialog for deleting a specific trip.
     * <p>
     * This method constructs and shows an {@link AlertDialog} to confirm the user's intent to delete a trip.
     * The dialog displays the route and distance of the trip to be deleted.
     * <ul>
     *   <li>If the user confirms by tapping the "Yes" button, the trip is deleted from the database,
     *       a confirmation message is shown, the trip list is reloaded, and the home screen widget is updated.</li>
     *   <li>If the user cancels by tapping the "No" button, the dialog is dismissed without any action.</li>
     * </ul>
     *
     * @param trip The {@link Trip} object to be deleted.
     */
    private void showDeleteDialog(final Trip trip) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_msg, trip.route, trip.km))

                .setPositiveButton(getString(R.string.dialog_btn_yes), (dialog, which) -> {
                    db.deleteTrip(trip.id);
                    Toast.makeText(HistoryActivity.this, getString(R.string.msg_deleted), Toast.LENGTH_SHORT).show();
                    loadData();
                    updateWidget();
                })

                .setNegativeButton(getString(R.string.dialog_btn_no), null)
                .show();
    }

    /**
     * Manually triggers an update for all instances of the app's home screen widget.
     * <p>
     * This is necessary after data changes, such as deleting a trip, to ensure the widget
     * displays the most current information. It broadcasts an {@code ACTION_APPWIDGET_UPDATE}
     * intent containing the IDs of all active widgets of this app.
     */
    private void updateWidget() {
        Intent intent = new Intent(this, TrainWidget.class);
        intent.setAction(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        int[] ids = android.appwidget.AppWidgetManager.getInstance(getApplication()).getAppWidgetIds(new android.content.ComponentName(getApplication(), TrainWidget.class));
        intent.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        sendBroadcast(intent);
    }
}