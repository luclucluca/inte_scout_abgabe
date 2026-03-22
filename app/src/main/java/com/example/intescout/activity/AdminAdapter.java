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
import com.example.intescout.network.RestCallback;
import com.example.intescout.network.UserRepository;
import com.example.intescout.network.dto.AdminUser;
import com.example.intescout.network.dto.Student;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;

public class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.ViewHolder> {

    private final List<AdminUser> items = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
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

    public void setStudents(List<Student> studentList) {
        students.clear();
        if (studentList != null) students.addAll(studentList);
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
        if (position < items.size()) {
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
                            Toast.makeText(v.getContext(), "Deleting " + u.username + "...", Toast.LENGTH_SHORT).show();

                            Call call = UserRepository.deleteAdmin(u.username, new RestCallback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    v.post(() -> {
                                        Toast.makeText(v.getContext(), u.username + " was deleted", Toast.LENGTH_SHORT).show();
                                        int pos = holder.getAdapterPosition();
                                        if (pos >= 0 && pos < items.size()) {
                                            items.remove(pos);
                                            notifyItemRemoved(pos);
                                        }
                                    });
                                }

                                @Override
                                public void onError(Throwable t) {
                                    v.post(() -> Toast.makeText(v.getContext(), "Error deleting " + u.username + ": " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
                                }
                            });
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        } else {
            Student student = students.get(position - items.size());
            String studentId = student.id;
            holder.usernameText.setText(studentId);
            holder.adminBadge.setVisibility(View.GONE);

            holder.itemView.setOnClickListener(null);

            holder.deleteButton.setOnClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Delete " + studentId)
                        .setMessage("Do you really want to delete " + studentId + "?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Toast.makeText(v.getContext(), "Deleting " + studentId + "...", Toast.LENGTH_SHORT).show();

                            Call call = UserRepository.deleteStudent(studentId, new RestCallback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    v.post(() -> {
                                        Toast.makeText(v.getContext(), studentId + " was deleted", Toast.LENGTH_SHORT).show();
                                        int pos = holder.getAdapterPosition() - items.size();
                                        if (pos >= 0 && pos < students.size()) {
                                            students.remove(pos);
                                            notifyItemRemoved(holder.getAdapterPosition());
                                        }
                                    });
                                }

                                @Override
                                public void onError(Throwable t) {
                                    v.post(() -> Toast.makeText(v.getContext(), "Error deleting " + studentId + ": " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
                                }
                            });
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size() + students.size();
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
