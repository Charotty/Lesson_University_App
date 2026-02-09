package com.example.myapplication;

public enum ScheduleType {
    LECTURE("Лекция", "#1976D2"),
    PRACTICE("Практическое занятие", "#388E3C"),
    LABORATORY("Лабораторная работа", "#7B1FA2");

    private final String displayName;
    private final String color;

    ScheduleType(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public static ScheduleType fromDisplayName(String displayName) {
        for (ScheduleType type : values()) {
            if (type.getDisplayName().equals(displayName)) {
                return type;
            }
        }
        return LECTURE; // значение по умолчанию
    }
}
