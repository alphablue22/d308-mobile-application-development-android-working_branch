package com.example.myapplication.database;

import com.example.myapplication.dao.ExcursionDAO;
import com.example.myapplication.dao.VacationDAO;
import com.example.myapplication.entities.Excursion;
import com.example.myapplication.entities.Vacation;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import android.app.Application;

public class Repository {
    private VacationDAO mVacationDao;
    private ExcursionDAO mExcursionDao;

    private List<Vacation> mAllVacations;
    private List<Excursion> mAllExcursions;

    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public Repository(Application application) {
        VacationDatabaseBuilder db = VacationDatabaseBuilder.getDatabase(application);
        this.mVacationDao = db.vacationDAO();
        this.mExcursionDao = db.excursionDAO();
    }

    // Fetch all vacations
    public List<Vacation> getAllVacations() {
        databaseExecutor.execute(() -> mAllVacations = mVacationDao.getAllVacations());
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }

        return mAllVacations; // Return the list populated in the background thread
    }

    // Fetch all excursions
    public List<Excursion> getAllExcursions() {
        databaseExecutor.execute(() -> mAllExcursions = mExcursionDao.getAllExcursions());
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }

        return mAllExcursions; // Return the list populated in the background thread
    }

    // Insert a vacation
    public void insertVacation(Vacation vacation) {
        databaseExecutor.execute(() -> mVacationDao.insert(vacation));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    // Insert an excursion
    public void insertExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> mExcursionDao.insert(excursion));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    public void updateExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> mExcursionDao.update(excursion));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    public void deleteExcursion(Excursion excursion) {
        databaseExecutor.execute(() -> mExcursionDao.delete(excursion));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    public int getExcursionId(String excursionName, String excursionDate) {
        AtomicInteger excursionId = new AtomicInteger(-1);
        databaseExecutor.execute(() -> excursionId.set(mExcursionDao.getExcursionId(excursionName, excursionDate)));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
        return excursionId.get();
    }

    public void updateVacation(Vacation vacation) {
        databaseExecutor.execute(() -> mVacationDao.update(vacation));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    public void deleteVacation(int vacationID) {
        databaseExecutor.execute(() -> mVacationDao.deleteById(vacationID));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
    }

    public List<Excursion> getExcursionsByVacationId(int vacationID) {
        databaseExecutor.execute(() -> mAllExcursions = mExcursionDao.getExcursionsByVacationId(vacationID));
        try {
            Thread.sleep(100); // Block the main thread briefly to allow completion
        } catch (InterruptedException e) {
            throw new RuntimeException("Thread interrupted while fetching data", e);
        }
        return mAllExcursions; // Return the list populated in the background thread
    }
}