package com.example.intescout.activity;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.intescout.R;
import com.example.intescout.network.dto.AdminUser;

import java.util.ArrayList;
import java.util.List;

public class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.ViewHolder> {

    private final List<AdminUser> items = new ArrayList<>();
    private final OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(AdminUser user);
    }

    public AdminAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<AdminUser> users) {
        items.clear();
        if (users != null) items.addAll(users);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminUser u = items.get(position);
        holder.usernameText.setText(u.username != null ? u.username : "(unknown)");
        holder.adminBadge.setVisibility(u.admin ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(u);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete " + u.username)
                    .setMessage("Do you really want to delete " + u.username + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // TODO: Actual API call to delete the user

                        Toast.makeText(v.getContext(), u.username + " was deleted", Toast.LENGTH_SHORT).show();

                        // TODO: fix, replace with reloading data from api
                        items.remove(position);
                        notifyItemRemoved(position);
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText;
        TextView adminBadge;
        TextView deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.usernameText);
            adminBadge = itemView.findViewById(R.id.adminBadge);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
