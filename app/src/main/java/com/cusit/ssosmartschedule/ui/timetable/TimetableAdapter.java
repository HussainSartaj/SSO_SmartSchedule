package com.cusit.ssosmartschedule.ui.timetable;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.TimeFormat;
import com.cusit.ssosmartschedule.data.model.TimetableItem;

import java.util.ArrayList;
import java.util.List;

/** Shows classes grouped under day headers. */
public class TimetableAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnItemLongClickListener {
        void onItemLongClick(TimetableItem item);
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private final List<Object> rows = new ArrayList<>(); // Integer (day) or TimetableItem
    @Nullable private final OnItemLongClickListener longClickListener;

    public TimetableAdapter(@Nullable OnItemLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void submit(List<TimetableItem> items) {
        rows.clear();
        int currentDay = -1;
        for (TimetableItem item : items) {
            if (item.dayOfWeek != currentDay) {
                currentDay = item.dayOfWeek;
                rows.add(currentDay);
            }
            rows.add(item);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof Integer ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.item_day_header, parent, false));
        }
        return new ItemHolder(inflater.inflate(R.layout.item_timetable, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object row = rows.get(position);
        Context context = holder.itemView.getContext();

        if (holder instanceof HeaderHolder) {
            ((TextView) holder.itemView).setText(TimeFormat.dayName(context, (Integer) row));
            return;
        }

        TimetableItem item = (TimetableItem) row;
        ItemHolder h = (ItemHolder) holder;
        h.time.setText(TimeFormat.minutes(item.startMinute) + "\n" + TimeFormat.minutes(item.endMinute));
        h.course.setText(context.getString(R.string.item_title_format, item.courseCode, item.courseTitle));
        h.meta.setText(context.getString(R.string.item_meta_format,
                item.facultyName, item.classroomName, item.section));

        if (longClickListener != null) {
            h.itemView.setOnLongClickListener(v -> {
                longClickListener.onItemLongClick(item);
                return true;
            });
        } else {
            h.itemView.setOnLongClickListener(null);
            h.itemView.setLongClickable(false);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        HeaderHolder(@NonNull android.view.View itemView) {
            super(itemView);
        }
    }

    static class ItemHolder extends RecyclerView.ViewHolder {
        final TextView time;
        final TextView course;
        final TextView meta;

        ItemHolder(@NonNull android.view.View itemView) {
            super(itemView);
            time = itemView.findViewById(R.id.textTime);
            course = itemView.findViewById(R.id.textCourse);
            meta = itemView.findViewById(R.id.textMeta);
        }
    }
}
