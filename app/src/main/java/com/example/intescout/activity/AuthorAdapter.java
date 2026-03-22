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
import com.example.intescout.network.RestClient;
import com.example.intescout.network.dto.Author;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;

public class AuthorAdapter extends RecyclerView.Adapter<AuthorAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Author author);
    }

    private final List<Author> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public AuthorAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Author> authors) {
        items.clear();
        if (authors != null) items.addAll(authors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_author, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Author a = items.get(position);
        holder.name.setText(a.name != null ? a.name : "(unknown)");
        String subtitle = (a.born != null ? a.born : "") + (a.died != null ? " — " + a.died : "") +
                (a.fields != null && !a.fields.isEmpty() ? " | " + a.fields : "") +
                (a.knownFor != null && !a.knownFor.isEmpty() ? " | " + a.knownFor : "");
        holder.subtitle.setText(subtitle);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(a));

        holder.deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete " + a.name)
                    .setMessage("Do you really want to delete " + a.name + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Call API to delete the author
                        Toast.makeText(v.getContext(), "Deleting " + a.name + "...", Toast.LENGTH_SHORT).show();

                        String path = "/authors/" + a.id;
                        Call call = RestClient.get().delete(path, new RestCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                v.post(() -> {
                                    Toast.makeText(v.getContext(), a.name + " was deleted", Toast.LENGTH_SHORT).show();
                                    int pos = holder.getAdapterPosition();
                                    if (pos >= 0 && pos < items.size()) {
                                        items.remove(pos);
                                        notifyItemRemoved(pos);
                                    }
                                });
                            }

                            @Override
                            public void onError(Throwable t) {
                                v.post(() -> Toast.makeText(v.getContext(), "Error deleting " + a.name + ": " + (t == null ? "unknown" : t.getMessage()), Toast.LENGTH_LONG).show());
                            }
                        });

                        // optional: keep reference to call if you want to cancel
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
        TextView name;
        TextView subtitle;
        TextView deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.authorName);
            subtitle = itemView.findViewById(R.id.authorSubtitle);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
