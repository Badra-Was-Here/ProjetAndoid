package com.example.tp;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class AddCompanyActivity extends AppCompatActivity {

    private EditText etName, etServices, etTelephone, etEmail, etSiteWeb, etLocalisation;
    private ImageView ivCompany;
    private Button btnPickImage, btnSave, btnCancel;
    private DatabaseHelper dbHelper;
    private Uri selectedImageUri = null;

    private Company companyToEdit = null; // company being edited

    // ActivityResultLauncher for picking image
    private final ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivCompany.setImageURI(selectedImageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_company);

        etName = findViewById(R.id.etName);
        etServices = findViewById(R.id.etServices);
        etTelephone = findViewById(R.id.etTelephone);
        etEmail = findViewById(R.id.etEmail);
        etSiteWeb = findViewById(R.id.etSiteWeb);
        etLocalisation = findViewById(R.id.etLocalisation);
        ivCompany = findViewById(R.id.ivCompany);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        dbHelper = new DatabaseHelper(this);

        // Check if we are in edit mode
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("companyId")) {
            int companyId = intent.getIntExtra("companyId", -1);
            if (companyId != -1) {
                companyToEdit = dbHelper.getCompanyById(companyId);
                if (companyToEdit != null) {
                    populateFields(companyToEdit);
                }
            }
        }

        btnPickImage.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            pickImageLauncher.launch(pickIntent);
        });

        btnSave.setOnClickListener(v -> saveCompany());

        btnCancel.setOnClickListener(v -> finish());
    }

    private void populateFields(Company c) {
        etName.setText(c.getName());
        etServices.setText(c.getServices());
        etTelephone.setText(c.getTelephone());
        etEmail.setText(c.getEmail());
        etSiteWeb.setText(c.getSiteWeb());
        etLocalisation.setText(c.getLocalisation());

        if (c.getImageUri() != null && !c.getImageUri().isEmpty()) {
            selectedImageUri = Uri.parse(c.getImageUri());
            ivCompany.setImageURI(selectedImageUri);
        } else {
            ivCompany.setImageResource(c.getImageResId());
        }
    }

    private void saveCompany() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Nom requis");
            return;
        }

        String services = etServices.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String siteWeb = etSiteWeb.getText().toString().trim();
        String localisation = etLocalisation.getText().toString().trim();

        String imageUriStr = "";
        if (selectedImageUri != null) {
            imageUriStr = copyImageToInternalStorage(selectedImageUri);
        }

        if (companyToEdit != null) {
            // Update existing company
            companyToEdit.setName(name);
            companyToEdit.setServices(services);
            companyToEdit.setTelephone(telephone);
            companyToEdit.setEmail(email);
            companyToEdit.setSiteWeb(siteWeb);
            companyToEdit.setLocalisation(localisation);
            if (!imageUriStr.isEmpty()) {
                companyToEdit.setImageUri(imageUriStr);
            }

            dbHelper.updateCompany(companyToEdit);
            Toast.makeText(this, "Entreprise mise à jour !", Toast.LENGTH_SHORT).show();
        } else {
            // Insert new company
            Company newCompany = new Company(
                    name,
                    services,
                    telephone,
                    email,
                    siteWeb,
                    localisation,
                    R.drawable.icon,
                    imageUriStr
            );
            boolean success = dbHelper.insertCompany(newCompany);
            if (success) {
                Toast.makeText(this, "Entreprise ajoutée !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        }
        setResult(RESULT_OK);
        finish();
    }

    private String copyImageToInternalStorage(Uri sourceUri) {
        try {
            ContentResolver resolver = getContentResolver();
            InputStream inputStream = resolver.openInputStream(sourceUri);

            String filename = "company_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getFilesDir(), filename);
            OutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur lors de la sauvegarde de l'image", Toast.LENGTH_SHORT).show();
            return "";
        }
    }
}
