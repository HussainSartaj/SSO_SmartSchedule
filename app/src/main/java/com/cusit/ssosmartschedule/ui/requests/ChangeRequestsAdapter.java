package com.cusit.ssosmartschedule.ui.requests;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.TimeFormat;
import com.cusit.ssosmartschedule.data.entity.ChangeRequest;
import com.cusit.ssosmartschedule.data.model.ChangeRequestItem;

import java.util.ArrayList;
import java.util.List;

public class ChangeRequestsAdapter extends RecyclerView.Adapter<ChangeRequestsAdapter.ViewHolder> {

    public interface OnRequestClickListener {
        void onRequestClick(ChangeRequestItem item);
    }

    private final List<ChangeRequestItem> items = new ArrayList<>();
    private final OnRequestClickListener listener;

    public ChangeRequestsAdapter(OnRequestClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<ChangeRequestItem> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_change_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChangeRequestItem item = items.get(position);
        holder.textCourseFaculty.setText(item.courseCode + " (" + item.currentSection + ") • " + item.facultyName);

        String currTime = "Current: " + TimeFormat.dayName(holder.itemView.getContext(), item.currentDayOfWeek)
                + " " + TimeFormat.minutes(item.currentStartMinute) + "-" + TimeFormat.minutes(item.currentEndMinute)
                + " @ " + item.currentRoomName;
        holder.textCurrentTime.setText(currTime);

        String reqTime = "Requested: " + TimeFormat.dayName(holder.itemView.getContext(), item.requestedDayOfWeek)
                + " " + TimeFormat.minutes(item.requestedStartMinute) + "-" + TimeFormat.minutes(item.requestedEndMinute)
                + " @ " + item.requestedRoomName;
        holder.textRequestedTime.setText(reqTime);

        holder.textReason.setText("Reason: " + item.reason);

        holder.textBadge.setText(item.status);
        if (ChangeRequest.STATUS_APPROVED.equalsIgnoreCase(item.status)) {
            holder.textBadge.setTextColor(Color.parseColor("#2E7D32"));
            holder.textBadge.setBackgroundColor(Color.parseColor("#E8F5E9"));
        } else if (ChangeRequest.STATUS_REJECTED.equalsIgnoreCase(item.status)) {
            holder.textBadge.setTextColor(Color.parseColor("#C62828"));
            holder.textBadge.setBackgroundColor(Color.parseColor("#FFEBEE"));
        } else {
            holder.textBadge.setTextColor(Color.parseColor("#EF6C00"));
            holder.textBadge.setBackgroundColor(Color.parseColor("#FFF3E0"));
        }

        if (item.adminRemark != null && !item.adminRemark.isEmpty()) {
            holder.textAdminRemark.setVisibility(View.VISIBLE);
            holder.textAdminRemark.setText("Admin Remark: " + item.adminRemark);
        } else {
            holder.textAdminRemark.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRequestClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textCourseFaculty;
        final TextView textBadge;
        final TextView textCurrentTime;
        final TextView textRequestedTime;
        final TextView textReason;
        final TextView textAdminRemark;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textCourseFaculty = itemView.findViewById(R.id.textCourseAndFaculty);
            textBadge = itemView.findViewById(R.id.textStatusBadge);
            textCurrentTime = itemView.findViewById(R.id.textCurrentTime);
            textRequestedTime = itemView.findViewById(R.id.textRequestedTime);
            textReason = itemView.findViewById(R.id.textReason);
            textAdminRemark = itemView.findViewById(R.id.textAdminRemark);
        }
    }
}
