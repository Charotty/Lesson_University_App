package com.example.myapplication.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.model.Student;

@Dao
public interface StudentDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Student student);
    
    @Update
    void update(Student student);
    
    @Query("SELECT * FROM students WHERE id = 1 LIMIT 1")
    Student getStudent();
    
    @Query("DELETE FROM students")
    void deleteAll();
}
