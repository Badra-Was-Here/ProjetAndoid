package com.example.tp;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private Context context;
    private DatabaseHelper db;
    private List<UserModel> users;

    public UserAdapter(Context context, List<UserModel> users) {
        this.context = context;
        this.users = users;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        UserModel user = users.get(position);

        // Display data
        h.userEmail.setText(user.getEmail());
        h.userPassword.setText("Role: " + user.getRole()); // ⚠️ never show hashed password

        // Edit user
        h.btnEdit.setOnClickListener(v -> showEditDialog(user, position));

        // Delete user
        h.btnDelete.setOnClickListener(v -> {
            db.deleteUser(user.getId());
            users.remove(position);
            notifyItemRemoved(position);
            Toast.makeText(context, "User deleted", Toast.LENGTH_SHORT).show();
        });
    }

    private void showEditDialog(UserModel user, int position) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.dialog_add_user, null);

        EditText etEmail = view.findViewById(R.id.dialogUserEmail);
        EditText etPassword = view.findViewById(R.id.dialogUserPass);

        etEmail.setText(user.getEmail());

        new AlertDialog.Builder(context)
                .setTitle("Edit User")
                .setView(view)
                .setPositiveButton("Update", (dialog, which) -> {

                    String email = etEmail.getText().toString().trim();
                    String password = etPassword.getText().toString().trim();

                    if (email.isEmpty() || password.isEmpty()) {
                        Toast.makeText(context, "All fields required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean success = db.updateUser(
                            user.getId(),
                            email,
                            password,
                            user.getRole()
                    );

                    if (success) {
                        user.setEmail(email);
                        notifyItemChanged(position);
                        Toast.makeText(context, "User updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    // ---------------- VIEW HOLDER ----------------
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView userEmail, userPassword;
        Button btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            userEmail = v.findViewById(R.id.userEmail);
            userPassword = v.findViewById(R.id.userPassword);
            btnEdit = v.findViewById(R.id.btnUpdateUser);
            btnDelete = v.findViewById(R.id.btnDelUser);
        }
    }
}
