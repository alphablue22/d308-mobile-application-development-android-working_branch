package com.example.myapplication.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.icu.util.Calendar;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.NotificationReceiver;
import com.example.myapplication.R;
import com.example.myapplication.database.Repository;
import com.example.myapplication.entities.Excursion;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {
    private String name;
    private int excursionID;
    private int vacationID;
    private EditText editName;
    private TextView editDate;
    private String excursionDate;
    private CheckBox alertCheckBox;

    private String vacationStartDate;
    private String vacationEndDate;

    private Repository repository;
    private final Calendar calendar = Calendar.getInstance();
    private DatePickerDialog.OnDateSetListener dateSetListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);

        // Initialize repository
        repository = new Repository(getApplication());

        // Initialize UI components
        editName = findViewById(R.id.excursionname);
        editDate = findViewById(R.id.excursiondate);
        alertCheckBox = findViewById(R.id.alertCheckBox);

        // Retrieve data passed via Intent
        name = getIntent().getStringExtra("name");
        excursionID = getIntent().getIntExtra("id", -1);
        vacationID = getIntent().getIntExtra("vacationID", -1);
        excursionDate = getIntent().getStringExtra("excursiondate");
        vacationStartDate = getIntent().getStringExtra("vacationStartDate");
        vacationEndDate = getIntent().getStringExtra("vacationEndDate");

        // Validate and handle null values
        if (excursionDate == null || excursionDate.isEmpty()) {
            excursionDate = new SimpleDateFormat("MM/dd/yy", Locale.US).format(new Date());
        }
        if (vacationStartDate == null || vacationStartDate.isEmpty()) {
            vacationStartDate = "01/01/2000"; // Default value
        }
        if (vacationEndDate == null || vacationEndDate.isEmpty()) {
            vacationEndDate = "12/31/2099"; // Default value
        }

        editName.setText(name != null ? name : "");
        editDate.setText(excursionDate);

        // Set up DatePickerDialog
        editDate.setOnClickListener(v -> showDatePicker());

        dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateLabel();
        };

        // Set up Save Button
        Button saveExcursionButton = findViewById(R.id.saveExcursionButton);
        saveExcursionButton.setOnClickListener(v -> saveExcursion());

        // Set up Delete Button
        Button deleteExcursionButton = findViewById(R.id.deleteExcursionButton);
        deleteExcursionButton.setOnClickListener(v -> deleteExcursion());
    }

    private void showDatePicker() {
        try {
            String currentDate = editDate.getText().toString();
            Date date = new SimpleDateFormat("MM/dd/yy", Locale.US).parse(currentDate);
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        new DatePickerDialog(
                this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        editDate.setText(sdf.format(calendar.getTime()));
    }

    private void saveExcursion() {
        String excursionName = editName.getText().toString().trim();
        String excursionDate = editDate.getText().toString().trim();

        // Validations
        if (excursionName.isEmpty()) {
            Toast.makeText(this, "Excursion name cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (excursionDate.isEmpty()) {
            Toast.makeText(this, "Excursion date cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isValidDate(excursionDate)) {
            Toast.makeText(this, "Date must be in the format MM/dd/yy!", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            Date selectedDate = sdf.parse(excursionDate);
            Date startDate = sdf.parse(vacationStartDate);
            Date endDate = sdf.parse(vacationEndDate);

            if (selectedDate != null && (selectedDate.before(startDate) || selectedDate.after(endDate))) {
                Toast.makeText(this, "Excursion date must be within the vacation dates!", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid date format!", Toast.LENGTH_SHORT).show();
            return;
        }
        Excursion excursion;
        Log.d("ExcursionDetails", "saveExcursion: excursionID before save " + excursionID);
        if (excursionID == -1) {
            excursion = new Excursion(excursionName, vacationID, excursionDate);
            repository.insertExcursion(excursion);
            int newId = repository.getExcursionId(excursion.getExcursionName(), excursion.getExcursionDate());
            excursionID = newId;
            Log.d("ExcursionDetails", "saveExcursion: excursionID after insert " + excursionID);

        } else {
            excursion = new Excursion(excursionName, vacationID, excursionDate);
            excursion.setExcursionId(excursionID);
            repository.updateExcursion(excursion);
        }
        Log.d("ExcursionDetails", "saveExcursion: excursionID after save " + excursionID);
        if (alertCheckBox.isChecked()) {
            scheduleNotification(excursionName, excursionDate, excursionID);
            Log.d("ExcursionDetails", "saveExcursion: Alert checked - scheduling notification");
        } else {
            cancelNotification();
        }

        finish(); // Go back to the previous screen
    }

    private void deleteExcursion() {
        if (excursionID == -1) {
            Toast.makeText(this, "Cannot delete an unsaved excursion!", Toast.LENGTH_SHORT).show();
            return;
        }
        Excursion excursion = new Excursion(editName.getText().toString(), vacationID, editDate.getText().toString());
        excursion.setExcursionId(excursionID);
        repository.deleteExcursion(excursion);
        cancelNotification();
        Log.d("ExcursionDetails", "deleteExcursion: Notification cancelled");

        Toast.makeText(this, "Excursion deleted successfully!", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void cancelNotification() {
        Log.d("ExcursionDetails", "cancelNotification: Cancelling notification");

        Intent intent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                excursionID, // Use excursionID as the unique identifier
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);
    }

    private void scheduleNotification(String excursionName, String excursionDate, int id) {
        Log.d("ExcursionDetails", "scheduleNotification: Scheduling notification for " + excursionName + " on " + excursionDate);

        // Create a unique notification ID to avoid conflicts
        int notificationID = id * 2; // Ensuring uniqueness for this notification

        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("excursionName", excursionName); // Add excursion name
        intent.putExtra("excursionID", id); // Add excursion ID
        intent.putExtra("isExcursionNotification", true); // Specify notification type

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                notificationID, // Use unique ID for the notification
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Calendar alarmCalendar = Calendar.getInstance();

        try {
            // Parse the excursion date
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
            Date parsedDate = sdf.parse(excursionDate); // Parse the date without time components
            alarmCalendar.setTime(parsedDate);

            // Set the time to one minute after 11:59 PM (12:00 AM)
            alarmCalendar.set(Calendar.HOUR_OF_DAY, 0); // Midnight
            alarmCalendar.set(Calendar.MINUTE, 0); // Zero minutes
            alarmCalendar.set(Calendar.SECOND, 0); // Zero seconds
            alarmCalendar.set(Calendar.MILLISECOND, 0); // Zero milliseconds

            Log.d("ExcursionDetails", "scheduleNotification: Alarm time set to: " + alarmCalendar.getTime().toString());

            // Ensure alarm time is not in the past
            if (alarmCalendar.getTimeInMillis() < System.currentTimeMillis()) {
                Log.d("ExcursionDetails", "scheduleNotification: Alarm time is in the past!");
                Toast.makeText(this, "Excursion date cannot be in the past!", Toast.LENGTH_SHORT).show();
                return;
            }

            long alarmTime = alarmCalendar.getTimeInMillis();
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime, pendingIntent);

            Toast.makeText(this, "Alert set for excursion date at 12:00 AM!", Toast.LENGTH_SHORT).show();

            // Log confirmation of alarm scheduling
            Log.d("ExcursionDetails", "scheduleNotification: Alarm scheduled for " + excursionName + " at " + alarmCalendar.getTime().toString());

        } catch (Exception e) {
            Log.e("ExcursionDetails", "scheduleNotification: Error setting alarm", e);
            Toast.makeText(this, "Failed to set alert: Invalid date!", Toast.LENGTH_SHORT).show();
        }
    }
    private boolean isValidDate(String date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yy", Locale.US);
        dateFormat.setLenient(false); // Don't allow lenient parsing

        try {
            dateFormat.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}