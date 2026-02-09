package com.example.myapplication.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.databinding.ItemScheduleBinding;
import com.example.myapplication.model.ScheduleItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<ScheduleItem> scheduleItems = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ScheduleItem item);
        void onItemLongClick(ScheduleItem item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setScheduleItems(List<ScheduleItem> items) {
        this.scheduleItems = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScheduleBinding binding = ItemScheduleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ScheduleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        ScheduleItem item = scheduleItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return scheduleItems.size();
    }

    class ScheduleViewHolder extends RecyclerView.ViewHolder {
        private ItemScheduleBinding binding;

        public ScheduleViewHolder(@NonNull ItemScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ScheduleItem item) {
            binding.tvTime.setText(item.getTime());
            binding.tvSubject.setText(item.getSubject());
            binding.tvTeacher.setText(item.getTeacher());
            
            // Устанавливаем цвет индикатора
            int color = item.getColor();
            if (color == 0) {
                // Если цвет не установлен, генерируем случайный
                color = generateRandomColor();
                item.setColor(color);
            }
            binding.colorIndicator.setBackgroundColor(color);

            // Обработчики нажатий
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onItemLongClick(item);
                }
                return true;
            });
        }

        private int generateRandomColor() {
            Random random = new Random();
            // Генерируем пастельные цвета
            int hue = random.nextInt(360);
            float saturation = 0.3f + random.nextFloat() * 0.4f; // 0.3-0.7
            float lightness = 0.7f + random.nextFloat() * 0.2f; // 0.7-0.9
            
            float[] hsv = {hue, saturation, lightness};
            int color = Color.HSVToColor(hsv);
            return color;
        }
    }
}
