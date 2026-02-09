package com.example.myapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.databinding.FragmentScheduleBasicBinding;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class BasicScheduleFragmentSafe extends Fragment {

    private FragmentScheduleBasicBinding binding;
    private List<ScheduleItem> scheduleItems;
    private ScheduleAdapter scheduleAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentScheduleBasicBinding.inflate(inflater, container, false);
        
        setupRecyclerView();
        setupClickListeners();
        loadScheduleItems();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        scheduleItems = new ArrayList<>();
        scheduleAdapter = new ScheduleAdapter(scheduleItems);
        
        // Настраиваем RecyclerView с адаптером
        binding.rvSchedule.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSchedule.setAdapter(scheduleAdapter);
        
        // Устанавливаем обработчики кликов
        scheduleAdapter.setOnItemClickListener(new ScheduleAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(ScheduleItem item) {
                showEditClassDialog(item);
            }

            @Override
            public void onDeleteClick(ScheduleItem item) {
                showDeleteConfirmationDialog(item);
            }
        });
    }

    private void setupClickListeners() {
        binding.fabAddClass.setOnClickListener(v -> showAddClassDialog());
    }

    private void loadScheduleItems() {
        // Загрузка из памяти (без базы данных для тестирования)
        scheduleItems.clear();
        scheduleAdapter.notifyDataSetChanged();
        updateEmptyState(scheduleItems.isEmpty());
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            binding.rvSchedule.setVisibility(View.GONE);
            binding.tvEmptyText.setVisibility(View.VISIBLE);
        } else {
            binding.rvSchedule.setVisibility(View.VISIBLE);
            binding.tvEmptyText.setVisibility(View.GONE);
        }
    }

    private void showAddClassDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Новое занятие");

        View dialogView = LayoutInflater.from(getContext()).inflate(com.example.myapplication.R.layout.dialog_add_class_simple, null);
        
        // Находим все элементы
        Spinner spinnerDayOfWeek = dialogView.findViewById(com.example.myapplication.R.id.spinner_day_of_week);
        Spinner spinnerType = dialogView.findViewById(com.example.myapplication.R.id.spinner_type);
        
        NumberPicker npStartHour = dialogView.findViewById(com.example.myapplication.R.id.np_start_hour);
        NumberPicker npStartMinute = dialogView.findViewById(com.example.myapplication.R.id.np_start_minute);
        NumberPicker npEndHour = dialogView.findViewById(com.example.myapplication.R.id.np_end_hour);
        NumberPicker npEndMinute = dialogView.findViewById(com.example.myapplication.R.id.np_end_minute);
        
        EditText etSubject = dialogView.findViewById(com.example.myapplication.R.id.et_subject);
        EditText etTeacher = dialogView.findViewById(com.example.myapplication.R.id.et_teacher);
        
        // Настраиваем спиннеры
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, DayOfWeek.getDisplayNames());
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDayOfWeek.setAdapter(dayAdapter);
        
        String[] types = {"Лекция", "Практическое занятие", "Лабораторная работа"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
        
        // Настраиваем NumberPicker'ы
        setupTimePicker(npStartHour, 0, 23, 8);
        setupTimePicker(npStartMinute, 0, 59, 0);
        setupTimePicker(npEndHour, 0, 23, 9);
        setupTimePicker(npEndMinute, 0, 59, 0);
        
        builder.setView(dialogView);
        
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String startTime = String.format("%02d:%02d", npStartHour.getValue(), npStartMinute.getValue());
            String endTime = String.format("%02d:%02d", npEndHour.getValue(), npEndMinute.getValue());
            
            DayOfWeek dayOfWeek = DayOfWeek.fromDisplayName(spinnerDayOfWeek.getSelectedItem().toString());
            ScheduleType type = ScheduleType.fromDisplayName(spinnerType.getSelectedItem().toString());
            String subject = etSubject.getText().toString().trim();
            String teacher = etTeacher.getText().toString().trim();
            
            if (!subject.isEmpty() && !teacher.isEmpty()) {
                ScheduleItem scheduleItem = new ScheduleItem(dayOfWeek, startTime, endTime, subject, teacher, type);
                // Добавляем элемент в начало списка (сверху)
                scheduleItems.add(0, scheduleItem);
                // Сортируем список
                scheduleAdapter.sortSchedule();
                updateEmptyState(false);
                Toast.makeText(getContext(), "Занятие добавлено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
    
    private void showEditClassDialog(ScheduleItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Редактировать занятие");

        View dialogView = LayoutInflater.from(getContext()).inflate(com.example.myapplication.R.layout.dialog_add_class_simple, null);
        
        // Находим все элементы
        Spinner spinnerDayOfWeek = dialogView.findViewById(com.example.myapplication.R.id.spinner_day_of_week);
        Spinner spinnerType = dialogView.findViewById(com.example.myapplication.R.id.spinner_type);
        
        NumberPicker npStartHour = dialogView.findViewById(com.example.myapplication.R.id.np_start_hour);
        NumberPicker npStartMinute = dialogView.findViewById(com.example.myapplication.R.id.np_start_minute);
        NumberPicker npEndHour = dialogView.findViewById(com.example.myapplication.R.id.np_end_hour);
        NumberPicker npEndMinute = dialogView.findViewById(com.example.myapplication.R.id.np_end_minute);
        
        EditText etSubject = dialogView.findViewById(com.example.myapplication.R.id.et_subject);
        EditText etTeacher = dialogView.findViewById(com.example.myapplication.R.id.et_teacher);
        
        // Настраиваем спиннеры
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, DayOfWeek.getDisplayNames());
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDayOfWeek.setAdapter(dayAdapter);
        
        String[] types = {"Лекция", "Практическое занятие", "Лабораторная работа"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
        
        // Настраиваем NumberPicker'ы
        setupTimePicker(npStartHour, 0, 23, 8);
        setupTimePicker(npStartMinute, 0, 59, 0);
        setupTimePicker(npEndHour, 0, 23, 9);
        setupTimePicker(npEndMinute, 0, 59, 0);
        
        // Устанавливаем текущие значения
        String[] dayNames = DayOfWeek.getDisplayNames();
        for (int i = 0; i < dayNames.length; i++) {
            if (dayNames[i].equals(item.getDayOfWeek().getDisplayName())) {
                spinnerDayOfWeek.setSelection(i);
                break;
            }
        }
        
        for (int i = 0; i < types.length; i++) {
            if (types[i].equals(item.getType().getDisplayName())) {
                spinnerType.setSelection(i);
                break;
            }
        }
        
        // Устанавливаем время
        String[] startParts = item.getStartTime().split(":");
        npStartHour.setValue(Integer.parseInt(startParts[0]));
        npStartMinute.setValue(Integer.parseInt(startParts[1]));
        
        String[] endParts = item.getEndTime().split(":");
        npEndHour.setValue(Integer.parseInt(endParts[0]));
        npEndMinute.setValue(Integer.parseInt(endParts[1]));
        
        etSubject.setText(item.getSubject());
        etTeacher.setText(item.getTeacher());
        
        builder.setView(dialogView);
        
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String startTime = String.format("%02d:%02d", npStartHour.getValue(), npStartMinute.getValue());
            String endTime = String.format("%02d:%02d", npEndHour.getValue(), npEndMinute.getValue());
            
            DayOfWeek dayOfWeek = DayOfWeek.fromDisplayName(spinnerDayOfWeek.getSelectedItem().toString());
            ScheduleType type = ScheduleType.fromDisplayName(spinnerType.getSelectedItem().toString());
            String subject = etSubject.getText().toString().trim();
            String teacher = etTeacher.getText().toString().trim();
            
            if (!subject.isEmpty() && !teacher.isEmpty()) {
                ScheduleItem updatedItem = new ScheduleItem(dayOfWeek, startTime, endTime, subject, teacher, type);
                scheduleAdapter.updateItem(item, updatedItem);
                scheduleAdapter.sortSchedule();
                Toast.makeText(getContext(), "Занятие обновлено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
    
    private void showDeleteConfirmationDialog(ScheduleItem item) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Удалить занятие")
            .setMessage("Вы уверены, что хотите удалить занятие \"" + item.getSubject() + "\"?")
            .setPositiveButton("Удалить", (dialog, which) -> {
                scheduleAdapter.removeItem(item);
                updateEmptyState(scheduleItems.isEmpty());
                Toast.makeText(getContext(), "Занятие удалено", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
    
    private void setupTimePicker(NumberPicker picker, int minValue, int maxValue, int defaultValue) {
        picker.setMinValue(minValue);
        picker.setMaxValue(maxValue);
        picker.setValue(defaultValue);
        
        // Форматируем значения для двузначного отображения
        if (maxValue < 100) {
            String[] values = new String[maxValue - minValue + 1];
            for (int i = minValue; i <= maxValue; i++) {
                values[i - minValue] = String.format("%02d", i);
            }
            picker.setDisplayedValues(values);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
