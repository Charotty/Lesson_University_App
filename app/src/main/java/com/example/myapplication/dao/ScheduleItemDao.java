package com.example.myapplication.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.model.ScheduleItem;

import java.util.List;

@Dao
public interface ScheduleItemDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ScheduleItem scheduleItem);
    
    @Update
    void update(ScheduleItem scheduleItem);
    
    @Delete
    void delete(ScheduleItem scheduleItem);
    
    @Query("SELECT * FROM schedule_items ORDER BY time")
    List<ScheduleItem> getAllScheduleItems();
    
    @Query("SELECT * FROM schedule_items WHERE id = :id LIMIT 1")
    ScheduleItem getScheduleItemById(int id);
    
    @Query("DELETE FROM schedule_items")
    void deleteAll();
}
