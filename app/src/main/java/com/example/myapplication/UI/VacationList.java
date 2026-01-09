package com.example.myapplication.UI;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.database.Repository;
import com.example.myapplication.entities.Vacation;
import java.util.List;

public class VacationList extends AppCompatActivity implements VacationAdapter.OnVacationClickListener {
    private Repository repository;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        // Initialize repository
        repository = new Repository(getApplication());

        // Set up RecyclerView
        recyclerView = findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load vacations into the RecyclerView
        loadVacations();

        // Set up the "Add Vacation" button
        Button addVacationButton = findViewById(R.id.addVacationButton);
        addVacationButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationList.this, VacationDetails.class);
            startActivity(intent);
        });
    }

    private void loadVacations() {
        List<Vacation> vacations = repository.getAllVacations();
        VacationAdapter vacationAdapter = new VacationAdapter(this, this); // Pass Context and OnVacationClickListener
        vacationAdapter.setVacations(vacations);
        recyclerView.setAdapter(vacationAdapter);
    }

    @Override
    public void onVacationClick(Vacation vacation) {
        // Handle click events for vacation items
        Intent intent = new Intent(VacationList.this, VacationDetails.class);
        intent.putExtra("id", vacation.getVacationID());
        intent.putExtra("vacationName", vacation.getVacationName());
        intent.putExtra("hotelName", vacation.getHotelName());
        intent.putExtra("startDate", vacation.getStartDate());
        intent.putExtra("endDate", vacation.getEndDate());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload vacations when returning to this screen
        loadVacations();
    }
}
