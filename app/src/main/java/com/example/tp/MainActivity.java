package com.example.tp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CompanyAdapter adapter;
    private DatabaseHelper db;

    private List<Company> companyList = new ArrayList<>();
    private EditText etSearchCompany;
    private Button btnSortAZ, btnSortZA, btnSortDate;
    private Button btnAddCompany, btnLogout, btnManageUsers, btnFavorites;
    private Button btnTotalCompanies, btnTotalUsers;
    private Switch switchLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Load saved language first
        loadSavedLanguage();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        recyclerView = findViewById(R.id.listCompanies);
        btnAddCompany = findViewById(R.id.btnAddCompany);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnLogout = findViewById(R.id.btnLogout);
        btnTotalCompanies = findViewById(R.id.btnTotalCompanies);
        btnTotalUsers = findViewById(R.id.btnTotalUsers);
        etSearchCompany = findViewById(R.id.etSearchCompany);
        btnSortAZ = findViewById(R.id.btnSortAZ);
        btnSortZA = findViewById(R.id.btnSortZA);
        btnSortDate = findViewById(R.id.btnSortDate);
        btnFavorites = findViewById(R.id.btnFavorites);
        switchLanguage = findViewById(R.id.switchLanguage);

        // Database
        db = new DatabaseHelper(this);

        // RecyclerView setup
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load companies and adapter first
        loadCompanies();

        // Search filter
        etSearchCompany.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCompanies(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Buttons
        btnAddCompany.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddCompanyActivity.class))
        );

        btnManageUsers.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ManageUsersActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoritesActivity.class))
        );

        // Sort buttons
        btnSortAZ.setOnClickListener(v -> {
            Collections.sort(companyList, (c1, c2) -> c1.getName().compareToIgnoreCase(c2.getName()));
            adapter.notifyDataSetChanged();
        });

        btnSortZA.setOnClickListener(v -> {
            Collections.sort(companyList, (c1, c2) -> c2.getName().compareToIgnoreCase(c1.getName()));
            adapter.notifyDataSetChanged();
        });

        // Language switch
        switchLanguage.setChecked(Locale.getDefault().getLanguage().equals("ar"));
        switchLanguage.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                setLocale("ar"); // Arabic
            } else {
                setLocale("en"); // English
            }
        });

        // Load stats and admin access
        loadStats();
        checkAdminAccess();
    }

    // --- Language methods ---
    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        config.setLocale(locale);
        res.updateConfiguration(config, res.getDisplayMetrics());

        // Save language
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        prefs.edit().putString("AppLanguage", langCode).apply();

        // Refresh activity
        recreate();
    }

    private void loadSavedLanguage() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String lang = prefs.getString("AppLanguage", "en");
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Resources res = getResources();
        Configuration config = res.getConfiguration();
        config.setLocale(locale);
        res.updateConfiguration(config, res.getDisplayMetrics());
    }

    // --- Load stats ---
    private void loadStats() {
        int totalCompanies = db.getAllCompanies().size();
        int totalUsers = db.getAllUsers().size();
        btnTotalCompanies.setText("🏢 " + totalCompanies + " Companies " );
        btnTotalUsers.setText("👤 " + totalUsers + " Total Users " );
    }

    // --- Filter companies safely ---
    private void filterCompanies(String query) {
        if (companyList == null) return;
        List<Company> filteredList = new ArrayList<>();
        for (Company c : companyList) {
            if (c.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(c);
            }
        }
        if (adapter != null) adapter.updateList(filteredList);
    }

    // --- Admin access ---
    private void checkAdminAccess() {
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String email = prefs.getString("email", null);
        if (email != null && db.isUserAdmin(email)) {
            btnManageUsers.setVisibility(android.view.View.VISIBLE);
            btnTotalCompanies.setVisibility(android.view.View.VISIBLE);
            btnTotalUsers.setVisibility(android.view.View.VISIBLE);
        } else {
            btnManageUsers.setVisibility(android.view.View.GONE);
            btnTotalCompanies.setVisibility(android.view.View.GONE);
            btnTotalUsers.setVisibility(android.view.View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
        loadStats();
        checkAdminAccess();
    }

    private void loadCompanies() {
        companyList = db.getAllCompanies();
        if (companyList == null) companyList = new ArrayList<>();
        adapter = new CompanyAdapter(this, companyList);
        recyclerView.setAdapter(adapter);
    }
}
