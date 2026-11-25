package com.cusit.ssosmartschedule.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.entity.Classroom;

import java.util.ArrayList;
import java.util.List;

public class ClassroomsAdapter extends RecyclerView.Adapter<ClassroomsAdapter.ViewHolder> {

    public interface OnClassroomActionListener {
        void onRoomClick(Classroom room);
        void onEdit(Classroom room);
        void onDelete(Classroom room);
    }

    private final List<Classroom> roomList = new ArrayList<>();
    private final OnClassroomActionListener listener;

    public ClassroomsAdapter(OnClassroomActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Classroom> list) {
        roomList.clear();
        if (list != null) {
            roomList.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_classroom, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Classroom room = roomList.get(position);
        holder.textName.setText(room.name);
        holder.textCapacity.setText("Seating Capacity: " + room.capacity + " seats");
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(room));
        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(room));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRoomClick(room);
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textCapacity;
        final View buttonEdit;
        final View buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textRoomName);
            textCapacity = itemView.findViewById(R.id.textRoomCapacity);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
