package com.example.myapplication;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.myapplication.databinding.DialogAddClassBinding;
import com.example.myapplication.model.ScheduleItem;

import java.util.Calendar;

public class AddClassDialog extends DialogFragment {

    private DialogAddClassBinding binding;
    private ScheduleItem scheduleItem;
    private OnSaveListener listener;
    private Calendar calendar;

    public interface OnSaveListener {
        void onSave(ScheduleItem item);
    }

    public static AddClassDialog newInstance(ScheduleItem item) {
        AddClassDialog dialog = new AddClassDialog();
        Bundle args = new Bundle();
        args.putSerializable("item", item);
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnSaveListener(OnSaveListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            scheduleItem = (ScheduleItem) getArguments().getSerializable("item");
        }
        calendar = Calendar.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddClassBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupClickListeners();
        loadData();
    }

    private void setupClickListeners() {
        binding.etTime.setOnClickListener(v -> showTimePicker());
        
        binding.tilTime.setEndIconOnClickListener(v -> showTimePicker());
        
        binding.btnSave.setOnClickListener(v -> saveData());
        
        binding.btnCancel.setOnClickListener(v -> dismiss());
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minute) -> {
                    String startTime = String.format("%02d:%02d", hourOfDay, minute);
                    String endTime = String.format("%02d:%02d", hourOfDay + 1, minute);
                    String timeRange = startTime + " - " + endTime;
                    binding.etTime.setText(timeRange);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void loadData() {
        if (scheduleItem != null) {
            binding.tvDialogTitle.setText("Редактировать занятие");
            binding.etTime.setText(scheduleItem.getTime());
            binding.etSubject.setText(scheduleItem.getSubject());
            binding.etTeacher.setText(scheduleItem.getTeacher());
        } else {
            binding.tvDialogTitle.setText("Новое занятие");
        }
    }

    private void saveData() {
        String time = binding.etTime.getText().toString().trim();
        String subject = binding.etSubject.getText().toString().trim();
        String teacher = binding.etTeacher.getText().toString().trim();

        if (time.isEmpty() || subject.isEmpty() || teacher.isEmpty()) {
            Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (scheduleItem == null) {
            scheduleItem = new ScheduleItem();
        }

        scheduleItem.setTime(time);
        scheduleItem.setSubject(subject);
        scheduleItem.setTeacher(teacher);

        if (listener != null) {
            listener.onSave(scheduleItem);
        }

        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
