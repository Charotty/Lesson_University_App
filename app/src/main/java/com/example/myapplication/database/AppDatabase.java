package com.example.myapplication.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {ScheduleEntity.class, com.example.myapplication.model.Student.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    
    private static AppDatabase instance;
    
    // Миграция с версии 1 на 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Создаем таблицы заново если их нет
            database.execSQL("CREATE TABLE IF NOT EXISTS schedules (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "dayOfWeek TEXT NOT NULL, " +
                    "startTime TEXT NOT NULL, " +
                    "endTime TEXT NOT NULL, " +
                    "subject TEXT NOT NULL, " +
                    "teacher TEXT NOT NULL, " +
                    "type TEXT NOT NULL)");
                    
            database.execSQL("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY NOT NULL, " +
                    "fullName TEXT, " +
                    "birthDate TEXT, " +
                    "groupNumber TEXT, " +
                    "gender TEXT, " +
                    "phoneNumber TEXT, " +
                    "email TEXT, " +
                    "faculty TEXT, " +
                    "department TEXT)");
        }
    };
    
    public abstract ScheduleDao scheduleDao();
    public abstract com.example.myapplication.dao.StudentDao studentDao();
    
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "app_database")
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
