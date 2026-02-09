package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {
    
    private List<ScheduleItem> scheduleItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(ScheduleItem item);
        void onDeleteClick(ScheduleItem item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public ScheduleAdapter(List<ScheduleItem> scheduleItems) {
        this.scheduleItems = scheduleItems;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(com.example.myapplication.R.layout.item_schedule_custom, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        ScheduleItem item = scheduleItems.get(position);
        
        // День недели
        holder.tvDayOfWeek.setText(item.getDayOfWeek().getDisplayName());
        
        // Время
        holder.tvTime.setText(item.getTimeRange());
        
        // Предмет
        holder.tvSubject.setText(item.getSubject());
        
        // Тип занятия
        holder.tvType.setText(item.getType().getDisplayName());
        
        // Преподаватель
        holder.tvTeacher.setText(item.getTeacher());
        
        // Цветовая полоса
        try {
            holder.colorIndicator.setBackgroundColor(Color.parseColor(item.getType().getColor()));
        } catch (Exception e) {
            holder.colorIndicator.setBackgroundColor(Color.parseColor("#1976D2")); // цвет по умолчанию
        }
        
        // Обработчики кликов
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(item);
            }
        });
        
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return scheduleItems.size();
    }

    public void updateData(List<ScheduleItem> newItems) {
        this.scheduleItems = newItems;
        notifyDataSetChanged();
    }

    // Метод для сортировки занятий
    public void sortSchedule() {
        if (scheduleItems != null) {
            Collections.sort(scheduleItems, new Comparator<ScheduleItem>() {
                @Override
                public int compare(ScheduleItem o1, ScheduleItem o2) {
                    // Сначала сортируем по дню недели
                    int dayCompare = Integer.compare(o1.getDayOfWeek().getOrder(), o2.getDayOfWeek().getOrder());
                    if (dayCompare != 0) {
                        return dayCompare;
                    }
                    // Затем по времени начала
                    return Integer.compare(o1.getStartTimeInMinutes(), o2.getStartTimeInMinutes());
                }
            });
            notifyDataSetChanged();
        }
    }

    // Метод для удаления элемента
    public void removeItem(ScheduleItem item) {
        int position = scheduleItems.indexOf(item);
        if (position != -1) {
            scheduleItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, scheduleItems.size());
        }
    }

    // Метод для обновления элемента
    public void updateItem(ScheduleItem oldItem, ScheduleItem newItem) {
        int position = scheduleItems.indexOf(oldItem);
        if (position != -1) {
            scheduleItems.set(position, newItem);
            notifyItemChanged(position);
        }
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayOfWeek;
        TextView tvTime;
        TextView tvSubject;
        TextView tvType;
        TextView tvTeacher;
        View colorIndicator;
        ImageButton btnEdit;
        ImageButton btnDelete;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayOfWeek = itemView.findViewById(com.example.myapplication.R.id.tv_day_of_week);
            tvTime = itemView.findViewById(com.example.myapplication.R.id.tv_time);
            tvSubject = itemView.findViewById(com.example.myapplication.R.id.tv_subject);
            tvType = itemView.findViewById(com.example.myapplication.R.id.tv_type);
            tvTeacher = itemView.findViewById(com.example.myapplication.R.id.tv_teacher);
            colorIndicator = itemView.findViewById(com.example.myapplication.R.id.color_indicator);
            btnEdit = itemView.findViewById(com.example.myapplication.R.id.btn_edit);
            btnDelete = itemView.findViewById(com.example.myapplication.R.id.btn_delete);
        }
    }
}
