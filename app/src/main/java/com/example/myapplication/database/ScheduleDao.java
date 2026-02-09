package com.example.myapplication.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ScheduleDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ScheduleEntity schedule);
    
    @Update
    void update(ScheduleEntity schedule);
    
    @Delete
    void delete(ScheduleEntity schedule);
    
    @Query("SELECT * FROM schedules ORDER BY CASE dayOfWeek " +
           "WHEN 'Понедельник' THEN 1 " +
           "WHEN 'Вторник' THEN 2 " +
           "WHEN 'Среда' THEN 3 " +
           "WHEN 'Четверг' THEN 4 " +
           "WHEN 'Пятница' THEN 5 " +
           "WHEN 'Суббота' THEN 6 " +
           "WHEN 'Воскресенье' THEN 7 " +
           "END, startTime")
    List<ScheduleEntity> getAllSchedules();
    
    @Query("SELECT * FROM schedules WHERE id = :id")
    ScheduleEntity getScheduleById(int id);
    
    @Query("DELETE FROM schedules WHERE id = :id")
    void deleteById(int id);
    
    @Query("SELECT COUNT(*) FROM schedules")
    int getScheduleCount();
    
    @Query("SELECT COUNT(*) FROM schedules WHERE type = :type")
    int getScheduleCountByType(String type);
}
