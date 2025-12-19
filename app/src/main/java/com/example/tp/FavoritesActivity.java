package com.example.tp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.os.Bundle;

import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FavoriteAdapter adapter;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        recyclerView = findViewById(R.id.recyclerFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);
        loadFavorites();
    }

    private void loadFavorites() {

        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        List<Company> favorites = db.getFavoriteCompanies(email);

        adapter = new FavoriteAdapter(this, favorites);
        recyclerView.setAdapter(adapter);
    }
}
