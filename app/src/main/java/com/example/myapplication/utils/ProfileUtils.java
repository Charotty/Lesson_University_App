package com.example.myapplication.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.myapplication.model.Student;

public class ProfileUtils {
    private static final String PREFS_NAME = "student_profile";
    
    public static Student getCurrentStudent(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Student student = new Student();
        
        student.setFullName(prefs.getString("fullName", ""));
        student.setBirthDate(prefs.getString("birthDate", ""));
        student.setGroupNumber(prefs.getString("groupNumber", ""));
        student.setGender(prefs.getString("gender", ""));
        student.setPhoneNumber(prefs.getString("phoneNumber", ""));
        student.setEmail(prefs.getString("email", ""));
        student.setFaculty(prefs.getString("faculty", ""));
        student.setDepartment(prefs.getString("department", ""));
        
        return student;
    }
    
    public static String getDisplayName(Context context) {
        Student student = getCurrentStudent(context);
        String fullName = student.getFullName();
        
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Студент";
        }
        
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 1) {
            return parts[0]; // Возвращаем только имя
        }
        
        return fullName;
    }
    
    public static String getGroupNumber(Context context) {
        return getCurrentStudent(context).getGroupNumber();
    }
    
    public static String getInitials(Context context) {
        return getCurrentStudent(context).getInitials();
    }
    
    public static String getGreeting(Context context) {
        String name = getDisplayName(context);
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int hour = calendar.get(java.util.Calendar.HOUR_OF_DAY);
        
        String timeGreeting;
        if (hour >= 5 && hour < 12) {
            timeGreeting = "Доброе утро";
        } else if (hour >= 12 && hour < 17) {
            timeGreeting = "Добрый день";
        } else if (hour >= 17 && hour < 22) {
            timeGreeting = "Добрый вечер";
        } else {
            timeGreeting = "Доброй ночи";
        }
        
        return timeGreeting + ", " + name + "!";
    }
}
