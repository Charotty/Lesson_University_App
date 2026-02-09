package com.example.myapplication.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "schedule_items")
public class ScheduleItem implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String time;
    private String subject;
    private String teacher;
    private int color; // Цвет для индикатора

    public ScheduleItem() {}

    @Ignore
    public ScheduleItem(String time, String subject, String teacher, int color) {
        this.time = time;
        this.subject = subject;
        this.teacher = teacher;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
