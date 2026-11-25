package com.cusit.ssosmartschedule.ui.notifications;

import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.entity.NotificationEntry;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.ViewHolder> {

    public interface OnNotificationClickListener {
        void onClick(NotificationEntry notification);
    }

    private final List<NotificationEntry> items = new ArrayList<>();
    private final OnNotificationClickListener listener;

    public NotificationsAdapter(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<NotificationEntry> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationEntry note = items.get(position);
        holder.textTitle.setText(note.title);
        holder.textMessage.setText(note.message);

        CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                note.timestamp, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        holder.textTime.setText(timeAgo);

        if (!note.isRead) {
            holder.card.setCardBackgroundColor(Color.parseColor("#E3F2FD"));
        } else {
            holder.card.setCardBackgroundColor(Color.WHITE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(note);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView textTitle;
        final TextView textMessage;
        final TextView textTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardNotification);
            textTitle = itemView.findViewById(R.id.textTitle);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }
}
