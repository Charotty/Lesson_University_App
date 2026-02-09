package com.example.myapplication.utils;

import android.content.Context;
import android.util.Log;
import com.example.myapplication.ScheduleItem;
import com.example.myapplication.ScheduleType;
import com.example.myapplication.repository.ScheduleRepositorySingleton;
import com.example.myapplication.storage.ScheduleStorage;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ScheduleStatsUtils {
    
    public static class ScheduleStats {
        public int totalClasses;
        public int lecturesCount;
        public int practicesCount;
        public int labsCount;
        public String mostBusyDay;
        public String nextClass;
        
        public ScheduleStats() {
            totalClasses = 0;
            lecturesCount = 0;
            practicesCount = 0;
            labsCount = 0;
            mostBusyDay = "Нет данных";
            nextClass = "Нет занятий";
        }
    }
    
    public static ScheduleStats getScheduleStats(Context context) {
        ScheduleStats stats = new ScheduleStats();
        
        try {
            Log.d("ScheduleStats", "Начинаем загрузку статистики");
            
            // Используем БД
            ScheduleRepositorySingleton repository = ScheduleRepositorySingleton.getInstance(context);
            List<ScheduleItem> items = repository.getAllSchedules();
            
            Log.d("ScheduleStats", "Получено занятий из БД: " + (items != null ? items.size() : 0));
            
            // Если БД пуста, пробуем SharedPreferences
            if (items == null || items.isEmpty()) {
                try {
                    ScheduleStorage storage = new ScheduleStorage(context);
                    List<ScheduleItem> storageItems = storage.loadSchedules();
                    Log.d("ScheduleStats", "Получено занятий из SharedPreferences: " + (storageItems != null ? storageItems.size() : 0));
                    
                    if (storageItems != null && !storageItems.isEmpty()) {
                        items = storageItems;
                    }
                } catch (Exception e) {
                    Log.e("ScheduleStats", "Ошибка загрузки из SharedPreferences", e);
                }
            }
            
            if (items == null || items.isEmpty()) {
                Log.d("ScheduleStats", "Список занятий пуст, возвращаем пустую статистику");
                return stats;
            }
            
            stats.totalClasses = items.size();
            Log.d("ScheduleStats", "Всего занятий: " + stats.totalClasses);
            
            // Сортируем занятия по дню недели и времени
            items.sort((item1, item2) -> {
                int dayCompare = Integer.compare(item1.getDayOfWeek().getOrder(), item2.getDayOfWeek().getOrder());
                if (dayCompare != 0) {
                    return dayCompare;
                }
                return Integer.compare(item1.getStartTimeInMinutes(), item2.getStartTimeInMinutes());
            });
            
            // Считаем по типам
            Map<String, Integer> typeCount = new HashMap<>();
            Map<String, Integer> dayCount = new HashMap<>();
            
            for (ScheduleItem item : items) {
                // Считаем типы занятий
                String type = item.getType().getDisplayName();
                typeCount.put(type, typeCount.getOrDefault(type, 0) + 1);
                
                // Считаем занятия по дням
                String day = item.getDayOfWeek().getDisplayName();
                dayCount.put(day, dayCount.getOrDefault(day, 0) + 1);
                
                Log.d("ScheduleStats", "Обработка занятия: " + item.getSubject() + " (" + day + ", " + item.getStartTime() + ")");
            }
            
            // Заполняем счетчики по типам
            stats.lecturesCount = typeCount.getOrDefault("Лекция", 0);
            stats.practicesCount = typeCount.getOrDefault("Практическое занятие", 0);
            stats.labsCount = typeCount.getOrDefault("Лабораторная работа", 0);
            
            Log.d("ScheduleStats", "Счетчики: лекций=" + stats.lecturesCount + 
                    ", практик=" + stats.practicesCount + ", лаб=" + stats.labsCount);
            
            // Находим самый загруженный день
            String mostBusyDay = "Нет данных";
            int maxCount = 0;
            for (Map.Entry<String, Integer> entry : dayCount.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    mostBusyDay = entry.getKey();
                }
            }
            stats.mostBusyDay = mostBusyDay + " (" + maxCount + " занятий)";
            
            // Находим следующее занятие (учитываем текущее время и день недели)
            ScheduleItem nextClass = findNextClass(items);
            if (nextClass != null) {
                stats.nextClass = nextClass.getSubject() + " (" + 
                    nextClass.getDayOfWeek().getDisplayName() + ", " + 
                    nextClass.getStartTime() + ")";
                Log.d("ScheduleStats", "Ближайшее занятие: " + stats.nextClass);
            } else {
                stats.nextClass = "Нет ближайших занятий";
                Log.d("ScheduleStats", "Ближайшее занятие не найдено");
            }
            
        } catch (Exception e) {
            Log.e("ScheduleStats", "Ошибка при загрузке статистики", e);
            e.printStackTrace();
        }
        
        return stats;
    }
    
    private static ScheduleItem findNextClass(List<ScheduleItem> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        
        // Получаем текущий день недели и время
        java.util.Calendar now = java.util.Calendar.getInstance();
        int currentDayOfWeek = now.get(java.util.Calendar.DAY_OF_WEEK) - 1; // Конвертируем в наш формат (0-6)
        if (currentDayOfWeek == 0) currentDayOfWeek = 7; // Воскресенье = 7
        int currentHour = now.get(java.util.Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(java.util.Calendar.MINUTE);
        int currentTimeInMinutes = currentHour * 60 + currentMinute;
        
        Log.d("ScheduleStats", "Текущее время: день=" + currentDayOfWeek + ", время=" + currentHour + ":" + currentMinute);
        
        // Ищем следующее занятие
        ScheduleItem nextClass = null;
        int minDiff = Integer.MAX_VALUE;
        
        for (ScheduleItem item : items) {
            int itemDay = item.getDayOfWeek().getOrder();
            int itemTime = item.getStartTimeInMinutes();
            
            // Если занятие сегодня и еще не началось
            if (itemDay == currentDayOfWeek && itemTime > currentTimeInMinutes) {
                int diff = itemTime - currentTimeInMinutes;
                if (diff < minDiff) {
                    minDiff = diff;
                    nextClass = item;
                }
            }
            // Если занятие на следующей неделе
            else if (itemDay > currentDayOfWeek) {
                int diff = (itemDay - currentDayOfWeek) * 24 * 60 + itemTime;
                if (diff < minDiff) {
                    minDiff = diff;
                    nextClass = item;
                }
            }
            // Если занятие в начале следующей недели (понедельник)
            else if (itemDay < currentDayOfWeek) {
                int diff = (7 - currentDayOfWeek + itemDay) * 24 * 60 + itemTime;
                if (diff < minDiff) {
                    minDiff = diff;
                    nextClass = item;
                }
            }
        }
        
        return nextClass;
    }
    
    public static String getAverageGrade(Context context) {
        // В реальном приложении здесь была бы логика расчета средней оценки
        // Пока возвращаем заглушку
        return "4.5";
    }
}
