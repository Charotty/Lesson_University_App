package com.example.myapplication;

public enum DayOfWeek {
    MONDAY("Понедельник", 1),
    TUESDAY("Вторник", 2),
    WEDNESDAY("Среда", 3),
    THURSDAY("Четверг", 4),
    FRIDAY("Пятница", 5),
    SATURDAY("Суббота", 6),
    SUNDAY("Воскресенье", 7);

    private final String displayName;
    private final int order;

    DayOfWeek(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getOrder() {
        return order;
    }

    public static DayOfWeek fromDisplayName(String displayName) {
        for (DayOfWeek day : values()) {
            if (day.getDisplayName().equals(displayName)) {
                return day;
            }
        }
        return MONDAY; // значение по умолчанию
    }

    public static String[] getDisplayNames() {
        String[] names = new String[values().length];
        for (int i = 0; i < values().length; i++) {
            names[i] = values()[i].getDisplayName();
        }
        return names;
    }
}
