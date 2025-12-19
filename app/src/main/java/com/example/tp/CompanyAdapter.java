package com.example.tp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder> {

    private Context context;
    private List<Company> companyList;
    private DatabaseHelper db;

    public CompanyAdapter(Context context, List<Company> companyList) {
        this.context = context;
        this.companyList = companyList;
        this.db = new DatabaseHelper(context);
    }

    @Override
    public int getItemCount() {
        return companyList.size();
    }

    @NonNull
    @Override
    public CompanyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.company_item, parent, false);
        return new CompanyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyViewHolder holder, int position) {

        Company company = companyList.get(position);

        holder.txtName.setText(company.getName());

        // ---- IMAGE LOADING ----
        if (company.getImageUri() != null && !company.getImageUri().isEmpty()) {
            File imageFile = new File(company.getImageUri());
            if (imageFile.exists()) {
                holder.image.setImageURI(Uri.fromFile(imageFile));
            } else {
                holder.image.setImageResource(company.getImageResId());
            }
        } else {
            holder.image.setImageResource(company.getImageResId());
        }

        // ---- CLICK → DETAILS ----
        holder.linearLayout.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("companyId", company.getId()); // c = clicked company
            intent.putExtra("nom", company.getName());
            intent.putExtra("services", company.getServices());
            intent.putExtra("telephone", company.getTelephone());
            intent.putExtra("email", company.getEmail());
            intent.putExtra("siteWeb", company.getSiteWeb());
            intent.putExtra("localisation", company.getLocalisation());
            intent.putExtra("imageResId", company.getImageResId());
            intent.putExtra("imageUri", company.getImageUri());
            context.startActivity(intent);
        });

        // ---- DELETE ----
        holder.btnDelete.setOnClickListener(v -> {
            db.deleteCompany(company.getId());
            companyList.remove(position);
            notifyItemRemoved(position);
            Toast.makeText(context, "Company deleted", Toast.LENGTH_SHORT).show();
        });

        // ---- EDIT ----
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddCompanyActivity.class);
            intent.putExtra("companyId", company.getId());
            context.startActivity(intent);
        });
    }


    public static class CompanyViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        Button btnEdit, btnDelete;
        ImageView image;
        LinearLayout linearLayout;

        public CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtCompanyName);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            image = itemView.findViewById(R.id.imageView);
            linearLayout = itemView.findViewById(R.id.linearLayout);
        }
    }
    public void updateList(List<Company> newList) {
        this.companyList = newList;
        notifyDataSetChanged();
    }


}
