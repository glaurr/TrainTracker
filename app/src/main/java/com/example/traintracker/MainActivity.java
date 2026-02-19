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

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.String;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    Spinner spinnerStart, spinnerEnd;
    RadioGroup radioGroupType;
    EditText etTrainNumber;
    Button btnSave, btnHistory, btnStats, btnTimer, btnSelectDate, btnStartTime, btnEndTime, btnExport, btnImport;
    TextView tvTotalKm, tvCalculatedDuration, tvManualCalculated;
    CheckBox cbManualMode;
    LinearLayout layoutTimer, layoutManualInputs;
    DatabaseHelper db;
    SharedPreferences prefs;
    int liveDurationMinutes = 0;
    String selectedDateString = "";
    Calendar calStartManual, calEndManual;
    String[] stations;

    /**
     * Called when the activity is first created.
     * This method initializes the activity's user interface, setting the content view
     * and binding UI elements like spinners, buttons, and text views. It also sets up
     * essential components such as the database helper and shared preferences.
     * The method populates spinners with station data, initializes listeners for user
     * interactions (for example, button clicks, checkbox changes), and sets the initial state
     * of the UI by refreshing data displays and checking the timer status.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down, this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState(Bundle)}.
     *     Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stations = new String[]{
                getString(R.string.bucuresti), getString(R.string.targoviste), getString(R.string.titu),
                getString(R.string.gaesti), getString(R.string.pitesti), getString(R.string.vulcana_pandele),
                getString(R.string.pietrosita)
        };

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("TrainAppPrefs", MODE_PRIVATE);

        spinnerStart = findViewById(R.id.spinnerStart);
        spinnerEnd = findViewById(R.id.spinnerEnd);
        radioGroupType = findViewById(R.id.radioGroupType);
        etTrainNumber = findViewById(R.id.etTrainNumber);

        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnStats = findViewById(R.id.btnStats);
        btnTimer = findViewById(R.id.btnTimer);

        btnExport = findViewById(R.id.btnExport);
        btnImport = findViewById(R.id.btnImport);

        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        tvManualCalculated = findViewById(R.id.tvManualCalculated);

        tvTotalKm = findViewById(R.id.tvTotalKm);
        tvCalculatedDuration = findViewById(R.id.tvCalculatedDuration);

        cbManualMode = findViewById(R.id.cbManualMode);
        layoutTimer = findViewById(R.id.layoutTimer);
        layoutManualInputs = findViewById(R.id.layoutManualInputs);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stations);
        spinnerStart.setAdapter(adapter);
        spinnerEnd.setAdapter(adapter);

        selectedDateString = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        refreshTotalKm();
        checkTimerState();

        /// the checkbox for the manual trip addition mode
        cbManualMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutTimer.setVisibility(View.GONE);
                layoutManualInputs.setVisibility(View.VISIBLE);
                btnSave.setText(getString(R.string.btn_save_manual));
                calStartManual = null;
                calEndManual = null;
                tvManualCalculated.setText(getString(R.string.msg_set_times));
                btnStartTime.setText(getString(R.string.btn_time_start));
                btnEndTime.setText(getString(R.string.btn_time_end));
            } else {
                layoutTimer.setVisibility(View.VISIBLE);
                layoutManualInputs.setVisibility(View.GONE);
                btnSave.setText(getString(R.string.btn_save_trip));
                selectedDateString = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
            }
        });

        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnStartTime.setOnClickListener(v -> showTimePicker(true));
        btnEndTime.setOnClickListener(v -> showTimePicker(false));

        btnTimer.setOnClickListener(v -> handleTimer());
        btnSave.setOnClickListener(v -> saveTrip());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnStats.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, StatsActivity.class)));

        btnExport.setOnClickListener(v -> startExport());
        btnImport.setOnClickListener(v -> startImport());
    }


    /**
     * Handles the result of the database export action.
     * <p>
     * This {@link ActivityResultLauncher} is initiated by {@link #startExport()}, which
     * displays a system file picker allowing the user to select a destination and name for the
     * database backup file.
     * <p>
     * When the user confirms a file (resulting in {@code Activity.RESULT_OK}), this launcher
     * receives the {@link Uri} of the selected location. It then calls {@link #performExport(Uri)}
     * to carry out the actual database file copy operation to the chosen URI.
     */
    private final ActivityResultLauncher<Intent> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) performExport(uri);
                }
            });

    /**
     * Handles the result of the database import action.
     * <p>
     * This {@link ActivityResultLauncher} is initiated by {@link #startImport()}, which opens
     * a system file picker, allowing the user to select a database backup file (for example, a ".db" file).
     * <p>
     * When the user confirms a file selection (resulting in {@code Activity.RESULT_OK}), this
     * launcher receives the {@link Uri} of the chosen file. It then calls
     * {@link #performImport(Uri)} to replace the current application database with the contents
     * of the selected backup file.
     *
     * @see #startImport()
     * @see #performImport(Uri)
     */
    private final ActivityResultLauncher<Intent> importLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) performImport(uri);
                }
            });

    /**
     * Initiates the database export process by launching the system's file picker.
     * <p>
     * This method constructs an {@link Intent} using {@code ACTION_CREATE_DOCUMENT}, which
     * prompts the user to select a location and name for the database backup file. A default
     * file name is suggested with the format "TrainBackup_YYYYMMDD.db".
     * <p>
     * The intent is configured with {@code CATEGORY_OPENABLE} to ensure the selected location is
     * accessible and sets the MIME type to "application/octet-stream" for a generic binary file.
     * The file picker is launched via {@link #exportLauncher}, which handles the result of the
     * user's selection.
     *
     * @see #exportLauncher
     * @see #performExport(Uri)
     */
    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/octet-stream");
        String fileName = "TrainBackup_" + new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date()) + ".db";
        intent.putExtra(Intent.EXTRA_TITLE, fileName);
        exportLauncher.launch(intent);
    }

    /**
     * Initiates the database import process by launching the system's file picker.
     * <p>
     * This method displays a {@link Toast} message to guide the user to select a database file.
     * It then constructs an {@link Intent} with the {@code ACTION_OPEN_DOCUMENT} action, which
     * allows the user to browse and select a file from their device's storage.
     * The intent is configured with {@code CATEGORY_OPENABLE} and a generic MIME type of "* / *"
     * to allow selection of any file type, although the user is expected to choose a compatible
     * database backup (for example, a ".db" file).
     * <p>
     * The file picker is launched using the {@link #importLauncher}, which is an
     * {@link ActivityResultLauncher}. The launcher handles the result of the file selection,
     * and if a file is successfully chosen, it proceeds to call {@link #performImport(Uri)}.
     *
     * @see #importLauncher
     * @see #performImport(Uri)
     */
    private void startImport() {
        Toast.makeText(this, getString(R.string.msg_select_db), Toast.LENGTH_LONG).show();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        importLauncher.launch(intent);
    }

    /**
     * Exports the application's database to a user-specified location.
     * <p>
     * This method reads the "TrainTrips.db" file from the application's private storage
     * and writes its contents to the location represented by the provided {@link Uri}.
     * The URI is obtained from the system's file picker, which is launched by
     * {@link #startExport()}.
     * <p>
     * The process involves opening a {@link FileInputStream} for the source database file
     * and a {@link FileOutputStream} for the destination URI. Data is then copied in chunks
     * using a byte buffer.
     * <p>
     * If the source database file does not exist, a toast message is shown, and the operation is aborted.
     * Upon successful export, a confirmation toast is displayed. If an {@link IOException}
     * occurs during the file operations, an error toast with the exception message is shown.
     * All file streams are properly closed in a try-catch block.
     *
     * @param uri The {@link Uri} of the destination file where the database will be saved.
     *            This is typically provided by the {@link Intent#ACTION_CREATE_DOCUMENT} activity result.
     * @see #startExport()
     * @see #exportLauncher
     */
    private void performExport(Uri uri) {
        try {
            File dbFile = getDatabasePath("TrainTrips.db");
            if (!dbFile.exists()) {
                Toast.makeText(this, getString(R.string.msg_no_export_data), Toast.LENGTH_SHORT).show();
                return;
            }
            FileInputStream fis = new FileInputStream(dbFile);
            ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "w");
            FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor());

            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) fos.write(buffer, 0, length);

            fos.close();
            pfd.close();
            fis.close();
            Toast.makeText(this, getString(R.string.msg_backup_success), Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.msg_export_error, e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Imports a database file from a user-specified location, replacing the current database.
     * <p>
     * This method is called after a user selects a database file using the system file picker,
     * which is initiated by {@link #startImport()}. The provided {@link Uri} points to the
     * selected backup file.
     * <p>
     * The process involves the following steps:
     * <ol>
     *     <li>The current database connection is closed to prevent conflicts.</li>
     *     <li>A {@link FileInputStream} is opened for the source file (from the URI), and a
     *         {@link FileOutputStream} is opened for the application's internal database file
     *         ("TrainTrips.db").</li>
     *     <li>The content of the selected file is copied byte-by-byte into the application's
     *         database file, effectively overwriting it.</li>
     *     <li>All file streams and descriptors are closed to release resources.</li>
     *     <li>If the import is successful, a confirmation {@link Toast} message is shown, and
     *         the activity is recreated using {@link #recreate()} to reload the app with the
     *         newly imported data.</li>
     * </ol>
     * If an {@link IOException} occurs during the file operations, the import fails, and an
     * error message is displayed to the user.
     *
     * @param uri The {@link Uri} of the database file to be imported, typically obtained
     *            from the result of an {@link Intent#ACTION_OPEN_DOCUMENT} activity.
     * @see #startImport()
     * @see #importLauncher
     */
    private void performImport(Uri uri) {
        try {
            db.close();
            File dbFile = getDatabasePath("TrainTrips.db");
            ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r");
            FileInputStream fis = new FileInputStream(pfd.getFileDescriptor());
            FileOutputStream fos = new FileOutputStream(dbFile);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) fos.write(buffer, 0, length);

            fos.flush();
            fos.close();
            fis.close();
            pfd.close();

            Toast.makeText(this, getString(R.string.msg_import_success), Toast.LENGTH_SHORT).show();
            recreate();

        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.msg_import_error), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Displays a {@link DatePickerDialog} to allow the user to select a date for a manual trip entry.
     * <p>
     * This method initializes a {@code DatePickerDialog} with the current date. When the user selects a
     * date from the dialog, the {@code onDateSet} listener is triggered.
     * Inside the listener, the selected year, month, and day are used to update the {@code selectedDateString}
     * class variable. The date is formatted into a "dd MMM yyyy" string (for example, "15 Oct 2023").
     * Finally, the text of the {@code btnSelectDate} button is updated to display the newly selected date,
     * indicating the user's choice.
     */
    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog d = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar sel = Calendar.getInstance();
            sel.set(year, month, day);
            selectedDateString = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(sel.getTime());
            btnSelectDate.setText(getString(R.string.btn_date_format, selectedDateString));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.show();
    }

    /**
     * Displays a {@link TimePickerDialog} to allow the user to select either the start or end time
     * for a manual trip entry.
     * <p>
     * This method initializes a {@code TimePickerDialog} with the current time. The behavior of the
     * dialog's "OK" button is determined by the {@code isStart} parameter.
     * <ul>
     *     <li>If {@code isStart} is {@code true}, the selected time is stored in the
     *         {@code calStartManual} {@link Calendar} instance, and the text of the
     *         {@code btnStartTime} button is updated to show the selected time.</li>
     *     <li>If {@code isStart} is {@code false}, the selected time is stored in the
     *         {@code calEndManual} {@link Calendar} instance, and the text of the
     *         {@code btnEndTime} button is updated.</li>
     * </ul>
     * After setting the time, this method calls {@link #calculateManualDuration()} to update the
     * displayed duration based on the new start or end time.
     *
     * @param isStart A boolean flag that determines which time is being set. {@code true} for the
     *                start time, and {@code false} for the end time.
     */
    private void showTimePicker(boolean isStart) {
        final Calendar c = Calendar.getInstance();
        TimePickerDialog t = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            Calendar temp = Calendar.getInstance();
            temp.set(Calendar.HOUR_OF_DAY, hourOfDay);
            temp.set(Calendar.MINUTE, minute);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String timeStr = sdf.format(temp.getTime());

            if (isStart) {
                calStartManual = temp;
                btnStartTime.setText(timeStr);
            } else {
                calEndManual = temp;
                btnEndTime.setText(timeStr);
            }
            calculateManualDuration();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
        t.show();
    }

    /**
     * Calculates and displays the duration of a manually entered trip.
     * <p>
     * This method checks if both the start time ({@code calStartManual}) and end time
     * ({@code calEndManual}) have been set by the user through the time pickers.
     * If both are available, it calculates the difference in milliseconds between them.
     * <ul>
     *     <li>If the end time is before the start time (negative difference), it displays an
     *     error message in the {@code tvManualCalculated} TextView, indicating that the
     *     arrival time cannot be before the departure time.</li>
     *     <li>If the duration is valid (non-negative), it converts the difference into minutes
     *     and updates the {@code tvManualCalculated} TextView to show the calculated duration
     *     in a user-friendly format (e.g., "Duration: 45 min").</li>
     * </ul>
     * This method is called automatically whenever the user selects a start or end time.
     */
    private void calculateManualDuration() {
        if (calStartManual != null && calEndManual != null) {
            long diff = calEndManual.getTimeInMillis() - calStartManual.getTimeInMillis();
            if (diff < 0) {
                tvManualCalculated.setText(getString(R.string.msg_error_arrival_before_departure));
            } else {
                int min = (int) (diff / (1000 * 60));
                tvManualCalculated.setText(getString(R.string.msg_duration_calc, min));
            }
        }
    }

    /**
     * Validates and saves a train trip to the database.
     * <p>
     * This method orchestrates the entire process of saving a trip, whether it's
     * recorded using the live timer or entered manually. It performs the following steps:
     * <ol>
     *     <li>Retrieves trip details from UI components: start station, end station, train number, and train type.</li>
     *     <li>Performs initial validation: checks for an empty train number and ensures start and end stations are different.</li>
     *     <li><b>Mode Handling:</b>
     *         <ul>
     *             <li><b>Manual Mode:</b> If the "Manual Mode" checkbox is checked, it validates that start and end times have been selected and that the duration is positive. It then calculates the duration and formats the start/end times.</li>
     *             <li><b>Timer Mode:</b> If using the live timer, it verifies that the timer is stopped and that a valid duration has been recorded. It calculates approximate start and end times based on the recorded duration.</li>
     *         </ul>
     *     </li>
     *     <li>Calculates the distance between the selected stations using {@link #calculateDistance(String, String)}. If the route is unknown, it shows an error and aborts.</li>
     *     <li>Calls {@link DatabaseHelper#addTrip(String, String, String, String, int, int, String, String, String)} to persist the validated trip data into the database.</li>
     *     <li>Resets the UI fields (train number, duration display, etc.) to their default state for the next entry.</li>
     *     <li>Refreshes the total distance display by calling {@link #refreshTotalKm()}.</li>
     *     <li>Updates the home screen widget by calling {@link #updateWidget()}.</li>
     * </ol>
     */
    private void saveTrip() {
        String start = spinnerStart.getSelectedItem().toString();
        String end = spinnerEnd.getSelectedItem().toString();
        String number = etTrainNumber.getText().toString();

        if (number.isEmpty()) { etTrainNumber.setError(getString(R.string.msg_error_train_num)); return; }
        if (start.equals(end)) { Toast.makeText(this, getString(R.string.msg_error_stations), Toast.LENGTH_LONG).show(); return; }

        int durationToSave;
        String startTimeStr, endTimeStr;

        if (cbManualMode.isChecked()) {
            if (calStartManual == null || calEndManual == null) {
                Toast.makeText(this, getString(R.string.msg_error_select_times), Toast.LENGTH_LONG).show();
                return;
            }
            long diff = calEndManual.getTimeInMillis() - calStartManual.getTimeInMillis();
            if (diff <= 0) {
                Toast.makeText(this, getString(R.string.msg_error_invalid_time), Toast.LENGTH_LONG).show();
                return;
            }
            durationToSave = (int) (diff / (1000 * 60));
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            startTimeStr = sdf.format(calStartManual.getTime());
            endTimeStr = sdf.format(calEndManual.getTime());
        } else {
            long startTimeMillis = prefs.getLong("START_TIME", 0);
            if (startTimeMillis != 0) {
                Toast.makeText(this, getString(R.string.msg_error_stop_timer), Toast.LENGTH_LONG).show();
                return;
            }
            if (liveDurationMinutes == 0) {
                Toast.makeText(this, getString(R.string.msg_error_use_timer), Toast.LENGTH_LONG).show();
                return;
            }
            durationToSave = liveDurationMinutes;
            long now = System.currentTimeMillis();
            long startApprox = now - (liveDurationMinutes * 60 * 1000L);
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            endTimeStr = sdf.format(new Date(now));
            startTimeStr = sdf.format(new Date(startApprox));
            selectedDateString = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        }

        int selectedId = radioGroupType.getCheckedRadioButtonId();
        RadioButton radioButton = findViewById(selectedId);
        String type = radioButton.getText().toString();
        int km = calculateDistance(start, end);

        if (km == 0) {
            Toast.makeText(this, getString(R.string.msg_error_unknown_route), Toast.LENGTH_LONG).show();
            return;
        }

        db.addTrip(start, end, type, number, km, durationToSave, selectedDateString, startTimeStr, endTimeStr);
        Toast.makeText(this, getString(R.string.msg_saved), Toast.LENGTH_SHORT).show();

        etTrainNumber.setText("");
        liveDurationMinutes = 0;
        tvCalculatedDuration.setVisibility(View.GONE);
        cbManualMode.setChecked(false);

        refreshTotalKm();
        updateWidget();
    }

    /**
     * Manages the start and stop functionality of the trip timer.
     * <p>
     * This method reads the timer's start time from {@link SharedPreferences}.
     * <ul>
     *     <li><b>If the timer is not running</b> (i.e., no start time is saved), this method
     *     starts the timer by storing the current system time in {@code SharedPreferences}
     *     under the key "START_TIME". It then updates the UI by calling
     *     {@link #checkTimerState()}, displays a "Timer started" toast, and resets any
     *     previously calculated duration.</li>
     *     <li><b>If the timer is already running</b>, this method stops it. It calculates the
     *     elapsed time in minutes since the saved start time, stores this duration in
     *     {@code liveDurationMinutes}, and removes the "START_TIME" entry from
     *     {@code SharedPreferences}. The calculated duration is then displayed on the UI,
     *     and the timer button's state is updated via {@link #checkTimerState()}.
     *     The minimum recorded duration is 1 minute.</li>
     * </ul>
     */
    private void handleTimer() {
        long startTime = prefs.getLong("START_TIME", 0);
        if (startTime == 0) {
            long now = System.currentTimeMillis();
            prefs.edit().putLong("START_TIME", now).apply();
            checkTimerState();
            Toast.makeText(this, getString(R.string.msg_timer_started), Toast.LENGTH_SHORT).show();
            tvCalculatedDuration.setVisibility(View.GONE);
            liveDurationMinutes = 0;
        } else {
            long now = System.currentTimeMillis();
            long diffMillis = now - startTime;
            liveDurationMinutes = (int) (diffMillis / (1000 * 60));
            if (liveDurationMinutes == 0) liveDurationMinutes = 1;

            prefs.edit().remove("START_TIME").apply();
            checkTimerState();
            tvCalculatedDuration.setText(getString(R.string.msg_duration_calc_manual, liveDurationMinutes));
            tvCalculatedDuration.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Checks the current state of the trip timer and updates the UI accordingly.
     * <p>
     * This method retrieves the timer's start time from {@link SharedPreferences}.
     * <ul>
     *     <li>If a start time exists (meaning the timer is running), it sets the text of the
     *     {@code btnTimer} button to "Stop Timer" and changes its background color to red.</li>
     *     <li>If no start time is found (meaning the timer is stopped), it sets the button's
     *     text to "Start Timer" and its background color to green.</li>
     * </ul>
     * This ensures the timer button always reflects the current timer status, providing
     * clear visual feedback to the user. It is called during {@code onCreate}, {@code onResume},
     * and after any action that modifies the timer's state (e.g., in {@link #handleTimer()}).
     */
    private void checkTimerState() {
        long startTime = prefs.getLong("START_TIME", 0);
        if (startTime != 0) {
            btnTimer.setText(getString(R.string.btn_stop_timer));
            btnTimer.setBackgroundTintList(getColorStateList(android.R.color.holo_red_light));
        } else {
            btnTimer.setText(getString(R.string.btn_start_timer));
            btnTimer.setBackgroundTintList(getColorStateList(android.R.color.holo_green_light));
        }
    }

    /**
     * Triggers an update for all instances of the {@link TrainWidget} on the home screen.
     * <p>
     * This method creates an explicit {@link Intent} targeting the {@code TrainWidget} class
     * with the action {@code AppWidgetManager.ACTION_APPWIDGET_UPDATE}. It then retrieves
     * the IDs of all active widgets of this type and adds them to the intent's extras.
     * Finally, it sends a broadcast with this intent, which is received by the widget's
     * {@code onUpdate} method, prompting it to refresh its data and views. This is typically
     * called after a new trip is saved to ensure the widget displays the most recent statistics.
     */
    private void updateWidget() {
        Intent intent = new Intent(this, TrainWidget.class);
        intent.setAction(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        int[] ids = android.appwidget.AppWidgetManager.getInstance(getApplication()).getAppWidgetIds(new android.content.ComponentName(getApplication(), TrainWidget.class));
        intent.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        sendBroadcast(intent);
    }

    /**
     * Refreshes the total distance and duration for the current year on the UI.
     * <p>
     * This method fetches the total kilometers and total duration (in minutes) for all trips
     * recorded in the current calendar year from the database via {@link DatabaseHelper#getTotalKmThisYear()}
     * and {@link DatabaseHelper#getTotalDurationYear()}. It then formats this data into a human-readable
     * string, which includes the current year, total kilometers, and the total duration
     * converted to hours and minutes. Finally, it updates the {@code tvTotalKm} TextView to
     * display this summary.
     */
    private void refreshTotalKm() {
        int totalKm = db.getTotalKmThisYear();
        int totalMinutes = db.getTotalDurationYear();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;
        tvTotalKm.setText(getString(R.string.lbl_total_year, currentYear, totalKm, hours, mins));
    }

    /**
     * Calculates the distance in kilometers between two stations based on a predefined list.
     * <p>
     * This method contains a hardcoded list of known routes and their corresponding distances.
     * It uses the {@link #isRoute(String, String, String, String)} helper method to check if the
     * given pair of stations matches a known route, regardless of the start and end order.
     *
     * @param s1 The name of the starting station.
     * @param s2 The name of the ending station.
     * @return The distance in kilometers for the specified route. If the route is not found
     *         in the predefined list, it returns 0.
     */
    private int calculateDistance(String s1, String s2) {
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.targoviste))) return 80;
        if (isRoute(s1, s2, getString(R.string.targoviste), getString(R.string.titu))) return 32;
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.titu))) return 48;
        if (isRoute(s1, s2, getString(R.string.targoviste), getString(R.string.vulcana_pandele))) return 13;
        if (isRoute(s1, s2, getString(R.string.targoviste), getString(R.string.pietrosita))) return 35;
        if (isRoute(s1, s2, getString(R.string.vulcana_pandele), getString(R.string.pietrosita))) return 22;
        if (isRoute(s1, s2, getString((R.string.titu)), getString(R.string.pitesti))) return 60;
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.pitesti))) return 108;
        if (isRoute(s1, s2, getString(R.string.titu), getString(R.string.gaesti))) return 22;
        if (isRoute(s1, s2, getString(R.string.gaesti), getString(R.string.pitesti))) return 38;
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.gaesti))) return 70;
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.pietrosita))) return 115;
        if (isRoute(s1, s2, getString(R.string.bucuresti), getString(R.string.vulcana_pandele))) return 93;
        return 0;
    }

    /**
     * Checks if two pairs of stations represent the same route, regardless of direction.
     * <p>
     * This utility method compares a user-selected pair of stations (s1, s2) against a
     * predefined, fixed route (f1, f2). It returns {@code true} if the pairs match
     * in either order (s1=f1, s2=f2) or (s1=f2, s2=f1), effectively treating the
     * route as bidirectional.
     *
     * @param s1 The first station of the user-selected route.
     * @param s2 The second station of the user-selected route.
     * @param f1 The first station of the fixed route to compare against.
     * @param f2 The second station of the fixed route to compare against.
     * @return {@code true} if the stations form the same route in either direction,
     *         {@code false} otherwise.
     */
    private boolean isRoute(String s1, String s2, String f1, String f2) {
        return (s1.equals(f1) && s2.equals(f2)) || (s1.equals(f2) && s2.equals(f1));
    }

    /**
     * Called when the activity is about to start interacting with the user.
     * <p>
     * This lifecycle method is called when the activity comes to the foreground. It ensures
     * that the user interface is up-to-date by refreshing key display elements. Specifically,
     * it calls {@link #checkTimerState()} to update the timer button's text and color based
     * on whether the timer is running, and {@link #refreshTotalKm()} to reload and display
     * the latest yearly statistics for distance and duration.
     */
    @Override
    protected void onResume() {
        super.onResume();
        checkTimerState();
        refreshTotalKm();
    }
}