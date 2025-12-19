package com.example.tp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavViewHolder> {

    Context context;
    List<Company> favoriteList;

    public FavoriteAdapter(Context context, List<Company> favoriteList) {
        this.context = context;
        this.favoriteList = favoriteList;
    }

    @NonNull
    @Override
    public FavViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.company_item, parent, false);
        return new FavViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FavViewHolder holder, int position) {
        Company company = favoriteList.get(position);

        // Set company name
        holder.txtName.setText(company.getName());

        // Set company image
        if (company.getImageUri() != null && !company.getImageUri().isEmpty()) {
            holder.imageView.setImageURI(Uri.parse(company.getImageUri()));
        } else {
            holder.imageView.setImageResource(R.drawable.logo1); // default image
        }

        // Open details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("companyId", company.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return favoriteList.size();
    }

    static class FavViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        ImageView imageView;

        public FavViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtCompanyName);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
