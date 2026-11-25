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

public class FacultyApprovalsAdapter extends RecyclerView.Adapter<FacultyApprovalsAdapter.ViewHolder> {

    public interface OnApprovalListener {
        void onApprove(User user);
    }

    private final List<User> list = new ArrayList<>();
    private final OnApprovalListener listener;

    public FacultyApprovalsAdapter(OnApprovalListener listener) {
        this.listener = listener;
    }

    public void submitList(List<User> items) {
        list.clear();
        if (items != null) {
            list.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faculty_approval, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = list.get(position);
        holder.textName.setText(user.fullName);
        holder.textEmail.setText(user.email);
        holder.buttonApprove.setOnClickListener(v -> {
            if (listener != null) listener.onApprove(user);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textEmail;
        final View buttonApprove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textEmail = itemView.findViewById(R.id.textEmail);
            buttonApprove = itemView.findViewById(R.id.buttonApprove);
        }
    }
}
