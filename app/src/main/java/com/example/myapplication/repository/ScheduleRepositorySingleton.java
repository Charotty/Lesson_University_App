package com.example.myapplication.repository;

import android.app.Application;
import android.content.Context;
import com.example.myapplication.database.AppDatabase;
import com.example.myapplication.database.ScheduleDao;
import com.example.myapplication.database.ScheduleEntity;
import com.example.myapplication.ScheduleItem;
import com.example.myapplication.DayOfWeek;
import com.example.myapplication.ScheduleType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleRepositorySingleton {
    private static ScheduleRepositorySingleton instance;
    private final ScheduleDao scheduleDao;
    private final ExecutorService executorService;
    
    public interface DatabaseCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
    
    private ScheduleRepositorySingleton(Context context) {
        try {
            AppDatabase database = AppDatabase.getInstance(context);
            this.scheduleDao = database.scheduleDao();
            this.executorService = Executors.newSingleThreadExecutor();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
    
    public static synchronized ScheduleRepositorySingleton getInstance(Context context) {
        if (instance == null) {
            instance = new ScheduleRepositorySingleton(context.getApplicationContext());
        }
        return instance;
    }
    
    public void insert(ScheduleItem item) {
        if (scheduleDao != null) {
            executorService.execute(() -> {
                try {
                    ScheduleEntity entity = convertToEntity(item);
                    scheduleDao.insert(entity);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
    
    public void insert(ScheduleItem item, DatabaseCallback<Boolean> callback) {
        if (scheduleDao != null) {
            executorService.execute(() -> {
                try {
                    ScheduleEntity entity = convertToEntity(item);
                    scheduleDao.insert(entity);
                    // Проверяем, что элемент сохранился
                    List<ScheduleEntity> entities = scheduleDao.getAllSchedules();
                    boolean saved = entities.stream().anyMatch(e -> 
                        e.getSubject().equals(item.getSubject()) &&
                        e.getStartTime().equals(item.getStartTime()) &&
                        e.getDayOfWeek().equals(item.getDayOfWeek().getDisplayName())
                    );
                    
                    if (callback != null) {
                        callback.onSuccess(saved);
                    }
                } catch (Exception e) {
                    if (callback != null) {
                        callback.onError(e);
                    }
                }
            });
        } else if (callback != null) {
            callback.onError(new RuntimeException("Database not available"));
        }
    }
    
    public void update(ScheduleItem oldItem, ScheduleItem newItem) {
        if (scheduleDao != null) {
            executorService.execute(() -> {
                try {
                    // Находим ID старого элемента
                    List<ScheduleEntity> entities = scheduleDao.getAllSchedules();
                    for (ScheduleEntity entity : entities) {
                        if (entity.getSubject().equals(oldItem.getSubject()) &&
                            entity.getStartTime().equals(oldItem.getStartTime()) &&
                            entity.getDayOfWeek().equals(oldItem.getDayOfWeek().getDisplayName())) {
                            
                            ScheduleEntity updatedEntity = convertToEntity(newItem);
                            updatedEntity.setId(entity.getId());
                            scheduleDao.update(updatedEntity);
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
    
    public void update(ScheduleItem oldItem, ScheduleItem newItem, DatabaseCallback<Boolean> callback) {
        if (scheduleDao != null) {
            executorService.execute(() -> {
                try {
                    // Находим ID старого элемента
                    List<ScheduleEntity> entities = scheduleDao.getAllSchedules();
                    boolean found = false;
                    for (ScheduleEntity entity : entities) {
                        if (entity.getSubject().equals(oldItem.getSubject()) &&
                            entity.getStartTime().equals(oldItem.getStartTime()) &&
                            entity.getDayOfWeek().equals(oldItem.getDayOfWeek().getDisplayName())) {
                            
                            ScheduleEntity updatedEntity = convertToEntity(newItem);
                            updatedEntity.setId(entity.getId());
                            scheduleDao.update(updatedEntity);
                            found = true;
                            break;
                        }
                    }
                    
                    if (callback != null) {
                        callback.onSuccess(found);
                    }
                } catch (Exception e) {
                    if (callback != null) {
                        callback.onError(e);
                    }
                }
            });
        } else if (callback != null) {
            callback.onError(new RuntimeException("Database not available"));
        }
    }
    
    public void delete(ScheduleItem item) {
        if (scheduleDao != null) {
            executorService.execute(() -> {
                try {
                    List<ScheduleEntity> entities = scheduleDao.getAllSchedules();
                    for (ScheduleEntity entity : entities) {
                        if (entity.getSubject().equals(item.getSubject()) &&
                            entity.getStartTime().equals(item.getStartTime()) &&
                            entity.getDayOfWeek().equals(item.getDayOfWeek().getDisplayName())) {
                            
                            scheduleDao.delete(entity);
                            break;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
    
    public List<ScheduleItem> getAllSchedules() {
        if (scheduleDao != null) {
            try {
                List<ScheduleEntity> entities = scheduleDao.getAllSchedules();
                List<ScheduleItem> items = new ArrayList<>();
                if (entities != null) {
                    for (ScheduleEntity entity : entities) {
                        items.add(convertToScheduleItem(entity));
                    }
                }
                return items;
            } catch (Exception e) {
                e.printStackTrace();
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }
    
    public int getScheduleCount() {
        if (scheduleDao != null) {
            try {
                return scheduleDao.getScheduleCount();
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        }
        return 0;
    }
    
    public int getScheduleCountByType(ScheduleType type) {
        if (scheduleDao != null) {
            try {
                return scheduleDao.getScheduleCountByType(type.getDisplayName());
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        }
        return 0;
    }
    
    private ScheduleEntity convertToEntity(ScheduleItem item) {
        return new ScheduleEntity(
            item.getDayOfWeek().getDisplayName(),
            item.getStartTime(),
            item.getEndTime(),
            item.getSubject(),
            item.getTeacher(),
            item.getType().getDisplayName()
        );
    }
    
    private ScheduleItem convertToScheduleItem(ScheduleEntity entity) {
        return new ScheduleItem(
            DayOfWeek.fromDisplayName(entity.getDayOfWeek()),
            entity.getStartTime(),
            entity.getEndTime(),
            entity.getSubject(),
            entity.getTeacher(),
            ScheduleType.fromDisplayName(entity.getType())
        );
    }
}
