package com.example.tp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CompanyAdapter adapter;
    private DatabaseHelper db;


    private List<Company> companyList;
    private EditText etSearchCompany;
    Button btnSortAZ, btnSortZA, btnSortDate;
    private Button btnAddCompany, btnLogout, btnManageUsers,btnFavorites;
    private Button btnTotalCompanies, btnTotalUsers;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        recyclerView = findViewById(R.id.listCompanies); // RecyclerView from your layout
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




        // Database
        db = new DatabaseHelper(this);

        // RecyclerView setup
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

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
        btnFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });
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

        btnSortAZ.setOnClickListener(v -> {
            Collections.sort(companyList, (c1, c2) ->
                    c1.getName().compareToIgnoreCase(c2.getName()));
            adapter.notifyDataSetChanged();
        });

        btnSortZA.setOnClickListener(v -> {
            Collections.sort(companyList, (c1, c2) ->
                    c2.getName().compareToIgnoreCase(c1.getName()));
            adapter.notifyDataSetChanged();
        });


        loadStats();

        // Show "Manage Users" only if logged-in user is admin
        checkAdminAccess();
    }


    private void loadStats() {
        // Total companies
        int totalCompanies = db.getAllCompanies().size();
        btnTotalCompanies.setText("🏢 " + totalCompanies + " Companies");

        // Total users
        int totalUsers = db.getAllUsers().size();
        btnTotalUsers.setText("👤 " + totalUsers + " total Users");
    }
    private void filterCompanies(String query) {
        List<Company> filteredList = new ArrayList<>();

        for (Company c : companyList) {
            if (c.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(c);
            }
        }

        adapter.updateList(filteredList);
    }

    /*private void checkAdminAccess() {
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String email = prefs.getString("email", "");
        if (email.isEmpty() || !db.isUserAdmin(email)) {
            btnManageUsers.setVisibility(View.GONE);
            btnTotalCompanies.setVisibility(View.GONE);
            btnTotalUsers.setVisibility(View.GONE);
        } else {
            btnManageUsers.setVisibility(View.VISIBLE);
            btnTotalCompanies.setVisibility(View.VISIBLE);
            btnTotalUsers.setVisibility(View.VISIBLE);
        }
    }*/
    private void checkAdminAccess() {
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String email = prefs.getString("email", null);

        if (email != null && db.isUserAdmin(email)) {
            // ADMIN
            btnManageUsers.setVisibility(View.VISIBLE);
            btnTotalCompanies.setVisibility(View.VISIBLE);
            btnTotalUsers.setVisibility(View.VISIBLE);
        } else {
            // REGULAR USER
            btnManageUsers.setVisibility(View.GONE);
            btnTotalCompanies.setVisibility(View.GONE);
            btnTotalUsers.setVisibility(View.GONE);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
        loadStats(); // 🔥 stats always updated

        checkAdminAccess(); // Ensure visibility is updated on resume
    }

    private void loadCompanies() {
        // Get all companies from DB
        companyList  = db.getAllCompanies();

        // Set adapter
        adapter = new CompanyAdapter(this, companyList);
        recyclerView.setAdapter(adapter);
    }
}
