package com.cusit.ssosmartschedule.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.entity.User;

import java.util.ArrayList;
import java.util.List;

public class FacultyAdapter extends RecyclerView.Adapter<FacultyAdapter.ViewHolder> {

    public interface OnFacultyActionListener {
        void onEdit(User faculty);
        void onDelete(User faculty);
    }

    private final List<User> facultyList = new ArrayList<>();
    private final OnFacultyActionListener listener;

    public FacultyAdapter(OnFacultyActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<User> list) {
        facultyList.clear();
        if (list != null) {
            facultyList.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faculty, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = facultyList.get(position);
        holder.textName.setText(user.fullName);
        holder.textEmail.setText(user.email);
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(user));
        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(user));
    }

    @Override
    public int getItemCount() {
        return facultyList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textEmail;
        final View buttonEdit;
        final View buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textFacultyName);
            textEmail = itemView.findViewById(R.id.textFacultyEmail);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
