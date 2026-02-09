package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentProfileBinding;
import com.example.myapplication.model.Student;
import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.dao.StudentDao;
import com.example.myapplication.utils.ScheduleStatsUtils;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SharedPreferences prefs;
    private StudentDao studentDao;
    private Student currentStudent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        
        prefs = requireContext().getSharedPreferences("student_profile", Context.MODE_PRIVATE);
        
        // Инициализация базы данных
        try {
            studentDao = AppDatabase.getInstance(requireContext()).studentDao();
        } catch (Exception e) {
            e.printStackTrace();
            // Если база недоступна, работаем только с SharedPreferences
        }
        
        setupGenderDropdown();
        setupTextWatchers();
        setupClickListeners();
        loadStudentData();
        updateStats();
        
        return binding.getRoot();
    }

    private void setupGenderDropdown() {
        String[] genders = {"Мужской", "Женский"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_dropdown_item_1line, genders);
        binding.etGender.setAdapter(adapter);
    }

    private void setupTextWatchers() {
        // Следим за изменением даты рождения для автоматического расчета возраста
        binding.etBirthDate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateAge();
                updateAvatar();
            }
        });

        // Следим за изменением ФИО для обновления аватара
        binding.etFullName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updateAvatar();
            }
        });
    }

    private void setupClickListeners() {
        binding.btnSave.setOnClickListener(v -> saveStudentData());
        binding.btnClear.setOnClickListener(v -> clearAllFields());
    }

    private void loadStudentData() {
        // Сначала пробуем загрузить из базы данных
        if (studentDao != null) {
            try {
                currentStudent = studentDao.getStudent();
                if (currentStudent != null) {
                    populateFields(currentStudent);
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Если база недоступна или пуста, загружаем из SharedPreferences
        loadFromSharedPreferences();
    }

    private void loadFromSharedPreferences() {
        currentStudent = new Student();
        currentStudent.setFullName(prefs.getString("fullName", ""));
        currentStudent.setBirthDate(prefs.getString("birthDate", ""));
        currentStudent.setGroupNumber(prefs.getString("groupNumber", ""));
        currentStudent.setGender(prefs.getString("gender", ""));
        currentStudent.setPhoneNumber(prefs.getString("phoneNumber", ""));
        currentStudent.setEmail(prefs.getString("email", ""));
        currentStudent.setFaculty(prefs.getString("faculty", ""));
        currentStudent.setDepartment(prefs.getString("department", ""));
        
        populateFields(currentStudent);
    }

    private void populateFields(Student student) {
        binding.etFullName.setText(student.getFullName());
        binding.etBirthDate.setText(student.getBirthDate());
        binding.etGroupNumber.setText(student.getGroupNumber());
        binding.etGender.setText(student.getGender(), false);
        binding.etPhoneNumber.setText(student.getPhoneNumber());
        binding.etEmail.setText(student.getEmail());
        binding.etFaculty.setText(student.getFaculty());
        binding.etDepartment.setText(student.getDepartment());
        
        updateAge();
        updateAvatar();
    }

    private void updateAge() {
        String birthDate = binding.etBirthDate.getText().toString().trim();
        if (!birthDate.isEmpty()) {
            try {
                String[] parts = birthDate.split("\\.");
                if (parts.length == 3) {
                    int birthYear = Integer.parseInt(parts[2]);
                    int birthMonth = Integer.parseInt(parts[1]);
                    int birthDay = Integer.parseInt(parts[0]);
                    
                    java.util.Calendar today = java.util.Calendar.getInstance();
                    int currentYear = today.get(java.util.Calendar.YEAR);
                    int currentMonth = today.get(java.util.Calendar.MONTH) + 1;
                    int currentDay = today.get(java.util.Calendar.DAY_OF_MONTH);
                    
                    int age = currentYear - birthYear;
                    
                    if (currentMonth < birthMonth || (currentMonth == birthMonth && currentDay < birthDay)) {
                        age--;
                    }
                    
                    binding.etAge.setText(String.valueOf(age));
                }
            } catch (Exception e) {
                binding.etAge.setText("");
            }
        } else {
            binding.etAge.setText("");
        }
    }

    private void updateAvatar() {
        String fullName = binding.etFullName.getText().toString().trim();
        String initials = "?";
        
        if (!fullName.isEmpty()) {
            String[] parts = fullName.trim().split("\\s+");
            StringBuilder sb = new StringBuilder();
            
            for (String part : parts) {
                if (!part.isEmpty()) {
                    sb.append(Character.toUpperCase(part.charAt(0)));
                    if (sb.length() >= 2) break; // Максимум 2 инициала
                }
            }
            
            initials = sb.toString();
        }
        
        binding.tvAvatar.setText(initials);
    }

    private void updateStats() {
        Log.d("ProfileFragment", "Начинаем обновление статистики");
        
        if (getContext() != null) {
            ScheduleStatsUtils.ScheduleStats stats = ScheduleStatsUtils.getScheduleStats(getContext());
            
            Log.d("ProfileFragment", "Получена статистика: всего=" + stats.totalClasses + 
                    ", лекций=" + stats.lecturesCount + 
                    ", практик=" + stats.practicesCount + 
                    ", лаб=" + stats.labsCount + 
                    ", ближайшее=" + stats.nextClass);
            
            // Обновляем общую статистику
            binding.tvTotalClasses.setText(String.valueOf(stats.totalClasses));
            binding.tvAverageGrade.setText(ScheduleStatsUtils.getAverageGrade(getContext()));
            
            // Извлекаем название дня из строки "Понедельник (3 занятия)"
            String busyDay = stats.mostBusyDay;
            if (busyDay.contains(" ")) {
                busyDay = busyDay.split(" ")[0];
            }
            binding.tvBusyDay.setText(busyDay);
            
            // Обновляем детальную статистику
            binding.tvLecturesCount.setText(String.valueOf(stats.lecturesCount));
            binding.tvPracticesCount.setText(String.valueOf(stats.practicesCount));
            binding.tvLabsCount.setText(String.valueOf(stats.labsCount));
            
            // Обновляем ближайшее занятие
            binding.tvNextClass.setText(stats.nextClass);
            
            Log.d("ProfileFragment", "Статистика обновлена в UI");
        } else {
            Log.e("ProfileFragment", "Context недоступен для обновления статистики");
        }
    }

    private void saveStudentData() {
        String fullName = binding.etFullName.getText().toString().trim();
        String birthDate = binding.etBirthDate.getText().toString().trim();
        String groupNumber = binding.etGroupNumber.getText().toString().trim();
        String gender = binding.etGender.getText().toString().trim();
        String phoneNumber = binding.etPhoneNumber.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String faculty = binding.etFaculty.getText().toString().trim();
        String department = binding.etDepartment.getText().toString().trim();

        if (fullName.isEmpty()) {
            Toast.makeText(getContext(), "Введите ФИО", Toast.LENGTH_SHORT).show();
            return;
        }

        if (birthDate.isEmpty()) {
            Toast.makeText(getContext(), "Введите дату рождения", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем или обновляем студента
        if (currentStudent == null) {
            currentStudent = new Student();
        }

        currentStudent.setFullName(fullName);
        currentStudent.setBirthDate(birthDate);
        currentStudent.setGroupNumber(groupNumber);
        currentStudent.setGender(gender);
        currentStudent.setPhoneNumber(phoneNumber);
        currentStudent.setEmail(email);
        currentStudent.setFaculty(faculty);
        currentStudent.setDepartment(department);

        // Сохраняем в базу данных
        if (studentDao != null) {
            try {
                studentDao.insert(currentStudent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Сохраняем в SharedPreferences как резерв
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("fullName", fullName);
        editor.putString("birthDate", birthDate);
        editor.putString("groupNumber", groupNumber);
        editor.putString("gender", gender);
        editor.putString("phoneNumber", phoneNumber);
        editor.putString("email", email);
        editor.putString("faculty", faculty);
        editor.putString("department", department);
        editor.apply();

        updateStats();
        Toast.makeText(getContext(), "Данные сохранены", Toast.LENGTH_SHORT).show();
    }

    private void clearAllFields() {
        binding.etFullName.setText("");
        binding.etBirthDate.setText("");
        binding.etGroupNumber.setText("");
        binding.etGender.setText("", false);
        binding.etPhoneNumber.setText("");
        binding.etEmail.setText("");
        binding.etFaculty.setText("");
        binding.etDepartment.setText("");
        binding.etAge.setText("");
        
        updateAvatar();
        
        Toast.makeText(getContext(), "Поля очищены", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
