package com.example.myapplication.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.myapplication.ScheduleItem;
import com.example.myapplication.DayOfWeek;
import com.example.myapplication.ScheduleType;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ScheduleStorage {
    private static final String PREFS_NAME = "schedule_storage";
    private static final String KEY_SCHEDULES = "schedules";
    
    private SharedPreferences prefs;
    
    public ScheduleStorage(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public void saveSchedules(List<ScheduleItem> items) {
        try {
            JSONArray jsonArray = new JSONArray();
            for (ScheduleItem item : items) {
                JSONObject jsonItem = new JSONObject();
                jsonItem.put("dayOfWeek", item.getDayOfWeek().getDisplayName());
                jsonItem.put("startTime", item.getStartTime());
                jsonItem.put("endTime", item.getEndTime());
                jsonItem.put("subject", item.getSubject());
                jsonItem.put("teacher", item.getTeacher());
                jsonItem.put("type", item.getType().getDisplayName());
                jsonArray.put(jsonItem);
            }
            
            prefs.edit().putString(KEY_SCHEDULES, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    public List<ScheduleItem> loadSchedules() {
        List<ScheduleItem> items = new ArrayList<>();
        try {
            String jsonString = prefs.getString(KEY_SCHEDULES, "[]");
            JSONArray jsonArray = new JSONArray(jsonString);
            
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonItem = jsonArray.getJSONObject(i);
                ScheduleItem item = new ScheduleItem(
                    DayOfWeek.fromDisplayName(jsonItem.getString("dayOfWeek")),
                    jsonItem.getString("startTime"),
                    jsonItem.getString("endTime"),
                    jsonItem.getString("subject"),
                    jsonItem.getString("teacher"),
                    ScheduleType.fromDisplayName(jsonItem.getString("type"))
                );
                items.add(item);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    public void clearSchedules() {
        prefs.edit().remove(KEY_SCHEDULES).apply();
    }
}
