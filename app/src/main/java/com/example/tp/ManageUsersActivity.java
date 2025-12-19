package com.example.tp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        // Initialize DB and RecyclerView
        db = new DatabaseHelper(this);
        recycler = findViewById(R.id.recyclerViewUsers);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        // Setup buttons
        Button btnBack = findViewById(R.id.btnBack);
        Button btnAddUser = findViewById(R.id.btnAddUser);

        btnBack.setOnClickListener(v -> finish());
        btnAddUser.setOnClickListener(v -> showAddUserDialog());

        loadUsers();
    }

    private void loadUsers() {
        List<UserModel> users = db.getAllUsers();
        recycler.setAdapter(new UserAdapter(this, users));
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);

       // EditText dialogName = dialogView.findViewById(R.id.dialogUserName); // Optional: add name field
        EditText dialogEmail = dialogView.findViewById(R.id.dialogUserEmail);
        EditText dialogPass = dialogView.findViewById(R.id.dialogUserPass);

        //dialogName.setHint("Name");
        dialogEmail.setHint("Email");
        dialogPass.setHint("Password");

        builder.setView(dialogView);
        builder.setTitle("Add New User");
        builder.setPositiveButton("Add", null);
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            //String name = dialogName.getText().toString().trim();
            String email = dialogEmail.getText().toString().trim();
            String pass = dialogPass.getText().toString().trim();

            if (  email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean added = db.addUser("", email, pass, "user");
            if (added) {
                Toast.makeText(this, "User added successfully ✅", Toast.LENGTH_SHORT).show();
                loadUsers(); // Refresh list
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Error: Email already exists ❌", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
