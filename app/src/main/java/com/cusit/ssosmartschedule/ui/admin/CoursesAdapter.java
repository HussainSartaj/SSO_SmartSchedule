package com.cusit.ssosmartschedule.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.entity.Course;

import java.util.ArrayList;
import java.util.List;

public class CoursesAdapter extends RecyclerView.Adapter<CoursesAdapter.ViewHolder> {

    public interface OnCourseActionListener {
        void onEdit(Course course);
        void onDelete(Course course);
    }

    private final List<Course> courseList = new ArrayList<>();
    private final OnCourseActionListener listener;

    public CoursesAdapter(OnCourseActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Course> list) {
        courseList.clear();
        if (list != null) {
            courseList.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.textCode.setText(course.code);
        holder.textTitle.setText(course.title);
        holder.textCredits.setText("Credit Hours: " + course.creditHours);
        holder.buttonEdit.setOnClickListener(v -> listener.onEdit(course));
        holder.buttonDelete.setOnClickListener(v -> listener.onDelete(course));
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textCode;
        final TextView textTitle;
        final TextView textCredits;
        final View buttonEdit;
        final View buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textCode = itemView.findViewById(R.id.textCourseCode);
            textTitle = itemView.findViewById(R.id.textCourseTitle);
            textCredits = itemView.findViewById(R.id.textCreditHours);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
