package com.example.tp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.View;
import android.widget.*;

import java.io.File;
import java.util.Calendar;

public class DetailActivity extends AppCompatActivity {

    ImageView imgLogo;
    TextView tvNom, tvLocalisation, tvServices;
    Button btnCall, btnEmail, btnWebsite, btnMap, btnCalendar;
    RatingBar ratingBar;
    Button btnFavorite;

    String telephone, email, siteWeb, localisation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String userEmail = prefs.getString("email", null);
        // Bind views
        imgLogo = findViewById(R.id.imgLogo);
        tvNom = findViewById(R.id.tvNom);
        tvLocalisation = findViewById(R.id.tvLocalisation);
        tvServices = findViewById(R.id.tvServices); // Add this TextView in your layout
        btnCall = findViewById(R.id.btnCall);
        btnEmail = findViewById(R.id.btnEmail);
        btnWebsite = findViewById(R.id.btnWebsite);
        btnMap = findViewById(R.id.btnMap);
        btnCalendar = findViewById(R.id.btnCalendar);
        ratingBar = findViewById(R.id.ratingBar);
        ratingBar.setVisibility(View.GONE);

        btnFavorite = findViewById(R.id.btnFavorite);

        DatabaseHelper db = new DatabaseHelper(this);
        int companyId = getIntent().getIntExtra("companyId", -1); // send company ID from MainActivity

        if (db.isFavorite(userEmail, companyId)) {
            btnFavorite.setText("⭐ Supprimer des favoris");
        } else {
            btnFavorite.setText("⭐ Ajouter aux favoris");
        }


        // Get data from intent
        Intent intent = getIntent();
        String nom = intent.getStringExtra("nom");
        int imageResId = intent.getIntExtra("imageResId", R.drawable.icon);
        String imageUriStr = intent.getStringExtra("imageUri");
        String services = intent.getStringExtra("services"); // <-- single string now
        telephone = intent.getStringExtra("telephone");
        email = intent.getStringExtra("email");
        siteWeb = intent.getStringExtra("siteWeb");
        localisation = intent.getStringExtra("localisation");

        // Set name, location, services
        tvNom.setText(nom);
        tvLocalisation.setText(localisation);
        tvServices.setText(services); // display services directly

        // Load image (drawable or internal storage)
        if (imageUriStr != null && !imageUriStr.isEmpty()) {
            File imgFile = new File(imageUriStr);
            if (imgFile.exists()) {
                imgLogo.setImageURI(Uri.fromFile(imgFile));
            } else {
                imgLogo.setImageResource(imageResId);
            }
        } else {
            imgLogo.setImageResource(imageResId);
        }

        // --- Button Call ---
        btnCall.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + telephone));
            startActivity(dialIntent);
        });

        // --- Button Email ---
        btnEmail.setOnClickListener(v -> {
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);

            EditText subjectInput = new EditText(this);
            subjectInput.setHint("Objet");
            layout.addView(subjectInput);

            EditText messageInput = new EditText(this);
            messageInput.setHint("Message");
            layout.addView(messageInput);

            new AlertDialog.Builder(this)
                    .setTitle("Envoyer un Email")
                    .setView(layout)
                    .setPositiveButton("Envoyer", (dialog, which) -> {
                        String subject = subjectInput.getText().toString();
                        String message = messageInput.getText().toString();

                        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                        emailIntent.setData(Uri.parse("mailto:" + email));
                        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                        emailIntent.putExtra(Intent.EXTRA_TEXT, message);
                        startActivity(Intent.createChooser(emailIntent, "Choisir une application mail"));

                        ratingBar.setVisibility(View.VISIBLE); // Show rating bar after sending email
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        // --- Button Website ---
        btnWebsite.setOnClickListener(v -> {
            String url = siteWeb.trim();

            // Add https:// if missing
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }

            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

            startActivity(webIntent);
        });

        // --- Button Map ---
        btnMap.setOnClickListener(v -> {
            String uri = "geo:0,0?q=" + Uri.encode(localisation);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(mapIntent);
        });

        // --- Button Calendar ---
        btnCalendar.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            Intent calendarIntent = new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, "RDV avec " + nom)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, calendar.getTimeInMillis())
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, calendar.getTimeInMillis() + 60 * 60 * 1000);

            if (calendarIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(calendarIntent);
            } else {
                Uri webUri = Uri.parse("https://calendar.google.com/calendar/r/eventedit?text=" +
                        Uri.encode("RDV avec " + nom));
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
                Toast.makeText(this, "Ouverture de Google Calendar Web", Toast.LENGTH_SHORT).show();
            }
        });

        btnFavorite.setOnClickListener(v -> {
            if (db.isFavorite(userEmail, companyId)) {
                db.removeFavorite(userEmail, companyId);
                btnFavorite.setText("⭐ Ajouter aux favoris");
                Toast.makeText(this, "❌ Retiré des favoris", Toast.LENGTH_SHORT).show();
            } else {
                db.addFavorite(userEmail, companyId);
                btnFavorite.setText("⭐ Supprimé des favoris");
                Toast.makeText(this, "⭐ Ajouté aux favoris !", Toast.LENGTH_SHORT).show();
            }
        });

    }
}
