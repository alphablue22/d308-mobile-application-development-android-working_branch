package com.example.myapplication.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.util.Log;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.NotificationReceiver;
import com.example.myapplication.R;
import com.example.myapplication.database.Repository;
import com.example.myapplication.entities.Excursion;
import com.example.myapplication.entities.Vacation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {
    private EditText editName;
    private EditText hotelNameField;
    private EditText startDateField;
    private EditText endDateField;
    private int vacationID = -1; // Default ID for new vacation
    private String name;
    private String hotelName;
    private String startDate;
    private String endDate;
    private int vacationAlert;
    private Repository repository;
    private final Calendar calendar = Calendar.getInstance();
    private RecyclerView excursionRecyclerView;
    private CheckBox alertVacationCheckBox;

    private ExcursionAdapter excursionAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        // Initialize repository
        repository = new Repository(getApplication());

        // Initialize UI components
        editName = findViewById(R.id.titletext);
        hotelNameField = findViewById(R.id.hoteltext);
        startDateField = findViewById(R.id.startDateField);
        endDateField = findViewById(R.id.endDateField);
        excursionRecyclerView = findViewById(R.id.excursionreceylerview);
        alertVacationCheckBox = findViewById(R.id.alertVacationCheckBox);

        // Retrieve data passed via Intent
        vacationID = getIntent().getIntExtra("id", -1);
        name = getIntent().getStringExtra("vacationName");
        hotelName = getIntent().getStringExtra("hotelName");
        startDate = getIntent().getStringExtra("startDate");
        endDate = getIntent().getStringExtra("endDate");
        vacationAlert = getIntent().getIntExtra("alert", 0);

        // Populate fields dynamically
        if (name != null && !name.isEmpty()) {
            editName.setText(name);
        }
        if (hotelName != null && !hotelName.isEmpty()) {
            hotelNameField.setText(hotelName);
        }
        if (startDate != null && !startDate.isEmpty()) {
            startDateField.setText(startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            endDateField.setText(endDate);
        }
        alertVacationCheckBox.setChecked(vacationAlert == 1);

        // Add listeners for date selection
        setupDatePicker(startDateField);
        setupDatePicker(endDateField);

        // Set up the RecyclerView for excursions
        setupExcursionRecyclerView();

        // Add Vacation Button
        Button addVacationButton = findViewById(R.id.addVacationButton);
        addVacationButton.setOnClickListener(v -> {
            Toast.makeText(this, "Add Vacation button clicked", Toast.LENGTH_SHORT).show();
        });

        // Add Excursion Button
        Button addExcursionButton = findViewById(R.id.addExcursionButton);
        addExcursionButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            intent.putExtra("excursionID", -1);
            intent.putExtra("vacationStartDate", startDate);
            intent.putExtra("vacationEndDate", endDate);
            startActivity(intent);
        });

        // Share Vacation Button
        Button shareVacationButton = findViewById(R.id.shareVacationButton);
        shareVacationButton.setOnClickListener(v -> shareVacationDetails());
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupExcursionRecyclerView(); // Reload excursions dynamically when returning to this screen
    }


    private void setupExcursionRecyclerView() {
        if (excursionAdapter == null) {
            excursionAdapter = new ExcursionAdapter(this);
            excursionRecyclerView.setAdapter(excursionAdapter);
            excursionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        List<Excursion> excursions = repository.getExcursionsByVacationId(vacationID);
        excursionAdapter.setExcursions(excursions);

        View emptyPlaceholder = findViewById(R.id.emptyPlaceholderView);
        if (excursions.isEmpty()) {
            emptyPlaceholder.setVisibility(View.VISIBLE);
            excursionRecyclerView.setVisibility(View.GONE);
        } else {
            emptyPlaceholder.setVisibility(View.GONE);
            excursionRecyclerView.setVisibility(View.VISIBLE);
        }
    }


    private void setupDatePicker(EditText dateField) {
        dateField.setOnClickListener(v -> {
            new DatePickerDialog(VacationDetails.this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                String dateString = formatDate(calendar);
                dateField.setText(dateString);
            },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private String formatDate(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        return sdf.format(calendar.getTime());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacationdetails, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.vacationsave) {
            saveVacation();
            return true;
        } else if (item.getItemId() == R.id.vacationdelete) {
            deleteVacation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean saveVacation() {
        String vacationName = editName.getText().toString();
        String hotelName = hotelNameField.getText().toString();
        String startDate = startDateField.getText().toString();
        String endDate = endDateField.getText().toString();

        if (vacationName.isEmpty() || hotelName.isEmpty() || startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(this, "All fields must be filled!", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (!isValidDate(startDate) || !isValidDate(endDate)) {
            Toast.makeText(this, "Dates must be in the format MM/dd/yy!", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (!isEndDateAfterStartDate(startDate, endDate)) {
            Toast.makeText(this, "End date must be after the start date!", Toast.LENGTH_SHORT).show();
            return true;
        }

        int alert = alertVacationCheckBox.isChecked() ? 1 : 0;

        Vacation vacation;
        if (vacationID == -1) {
            vacationID = repository.getAllVacations().isEmpty() ? 1 :
                    repository.getAllVacations().get(repository.getAllVacations().size() - 1).getVacationID() + 1;
            vacation = new Vacation(vacationID, vacationName, hotelName, startDate, endDate, alert);
            repository.insertVacation(vacation);
            if(alert == 1){
                scheduleVacationAlert(vacationName, startDate, true, vacationID); // Alert for start date
                scheduleVacationAlert(vacationName, endDate, false, vacationID); // Alert for end date
            }
            Toast.makeText(this, "Vacation saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            vacation = new Vacation(vacationID, vacationName, hotelName, startDate, endDate, alert);
            repository.updateVacation(vacation);
            if(alert == 1){
                scheduleVacationAlert(vacationName, startDate, true, vacationID);
                scheduleVacationAlert(vacationName, endDate, false, vacationID);
            } else {
                cancelNotification(vacationID);
            }
            Toast.makeText(this, "Vacation updated successfully!", Toast.LENGTH_SHORT).show();
        }
        finish();
        return true;
    }

    private void deleteVacation() {
        if (vacationID == -1) {
            Toast.makeText(this, "Cannot delete unsaved vacation!", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Excursion> associatedExcursions = repository.getExcursionsByVacationId(vacationID);
        if (!associatedExcursions.isEmpty()) {
            Toast.makeText(this, "Cannot delete vacation with associated excursions!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a Vacation object with the current data, including the alert state.
        Vacation vacation = new Vacation(vacationID, name, hotelName, startDate, endDate, vacationAlert);

        repository.deleteVacation(vacationID);
        cancelNotification(vacationID);
        Log.d("VacationDetails", "deleteVacation: Notification cancelled");
        Toast.makeText(this, "Vacation deleted successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean isValidDate(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        sdf.setLenient(false); // Ensures strict validation
        try {
            sdf.parse(date); // Parses the date string
            return true; // Returns true if successful
        } catch (ParseException e) {
            return false; // Returns false if parsing fails
        }
    }

    private boolean isEndDateAfterStartDate(String startDate, String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date start = sdf.parse(startDate); // Parses start date
            Date end = sdf.parse(endDate); // Parses end date
            return end != null && start != null && end.after(start); // Validates that end is after start
        } catch (ParseException e) {
            return false; // Returns false if parsing fails
        }
    }

    private void scheduleVacationAlert(String title, String date, boolean isStart, int id) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.US);
        try {
            Date alertDate = sdf.parse(date); // Parse the date for the alert
            if (alertDate != null) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(alertDate); // Set the alert date in the calendar
                // Set the time to 9:00 AM
                calendar.set(Calendar.HOUR_OF_DAY, 9);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);

                Intent intent = new Intent(this, NotificationReceiver.class);
                intent.putExtra("vacationTitle", title); // Add the vacation title
                intent.putExtra("isStart", isStart); // Specify if it's a start or end alert
                intent.putExtra("isVacationNotification", true); // Specify that is a vacation notification

                // Generate unique IDs for notifications
                int notificationID = isStart ? id * 2 : id * 2 + 1;

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        notificationID, // Unique ID for start or end notification
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

                String alertType = isStart ? "Vacation starting" : "Vacation ending";
                Toast.makeText(this, alertType + " alert set for " + date + " at 9:00 AM", Toast.LENGTH_SHORT).show();
            }
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to set alert: Invalid date!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareVacationDetails() {
        String vacationDetails = "Vacation Name: " + name + "\n" +
                "Hotel Name: " + hotelName + "\n" +
                "Start Date: " + startDate + "\n" +
                "End Date: " + endDate;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, vacationDetails);
        startActivity(Intent.createChooser(shareIntent, "Share vacation details using"));
    }
    private void cancelNotification(int id) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntentStart = PendingIntent.getBroadcast(this, id * 2, intent, PendingIntent.FLAG_IMMUTABLE);
        PendingIntent pendingIntentEnd = PendingIntent.getBroadcast(this, id * 2 + 1, intent, PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntentStart);
        alarmManager.cancel(pendingIntentEnd);

        pendingIntentStart.cancel();
        pendingIntentEnd.cancel();
    }
}