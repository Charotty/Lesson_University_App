package com.example.myapplication.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "students")
public class Student {
    @PrimaryKey
    private int id = 1; // Всегда один студент в приложении
    
    private String fullName;
    private String birthDate;
    private String groupNumber;
    private String gender; // "Мужской" или "Женский"
    private String phoneNumber;
    private String email;
    private String faculty;
    private String department;

    public Student() {}

    @Ignore
    public Student(String fullName, String birthDate, String groupNumber, String gender, 
                  String phoneNumber, String email, String faculty, String department) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.groupNumber = groupNumber;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.faculty = faculty;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getGroupNumber() {
        return groupNumber;
    }

    public void setGroupNumber(String groupNumber) {
        this.groupNumber = groupNumber;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // Вспомогательный метод для получения возраста
    public int getAge() {
        if (birthDate == null || birthDate.isEmpty()) {
            return 0;
        }
        
        try {
            String[] parts = birthDate.split("\\.");
            if (parts.length != 3) {
                return 0;
            }
            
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
            
            return age;
        } catch (Exception e) {
            return 0;
        }
    }

    // Вспомогательный метод для получения инициалов
    public String getInitials() {
        if (fullName == null || fullName.isEmpty()) {
            return "?";
        }
        
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        
        for (String part : parts) {
            if (!part.isEmpty()) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        
        return initials.toString();
    }
}
