# 🗄️ Структура базы данных приложения

## 📋 Общая информация

**Тип БД:** Room Database (SQLite)
**Название файла:** `app_database`
**Версия:** 1
**Пакет:** `com.example.myapplication.database`

---

## 🏗️ Структура таблиц

### 📚 Таблица `schedules`
**Назначение:** Хранение расписания занятий

```sql
CREATE TABLE schedules (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dayOfWeek TEXT NOT NULL,
    startTime TEXT NOT NULL,
    endTime TEXT NOT NULL,
    subject TEXT NOT NULL,
    teacher TEXT NOT NULL,
    type TEXT NOT NULL
);
```

**Поля:**
- `id` - уникальный идентификатор занятия
- `dayOfWeek` - день недели (Понедельник, Вторник, ...)
- `startTime` - время начала (ЧЧ:ММ)
- `endTime` - время окончания (ЧЧ:ММ)
- `subject` - название предмета
- `teacher` - имя преподавателя
- `type` - тип занятия (Лекция, Практическое занятие, Лабораторная работа)

**Entity класс:** `ScheduleEntity.java`

---

### 👨‍🎓 Таблица `students`
**Назначение:** Хранение данных о студенте

```sql
CREATE TABLE students (
    id INTEGER PRIMARY KEY,
    fullName TEXT,
    birthDate TEXT,
    groupNumber TEXT,
    gender TEXT,
    phoneNumber TEXT,
    email TEXT,
    faculty TEXT,
    department TEXT
);
```

**Поля:**
- `id` - идентификатор (всегда = 1)
- `fullName` - полное имя студента
- `birthDate` - дата рождения (ДД.ММ.ГГГГ)
- `groupNumber` - номер группы
- `gender` - пол (Мужской/Женский)
- `phoneNumber` - контактный телефон
- `email` - email адрес
- `faculty` - факультет
- `department` - кафедра

**Entity класс:** `Student.java`

---

## 🔧 DAO интерфейсы

### 📅 ScheduleDao
**Файл:** `ScheduleDao.java`
**Методы:**
- `getAllSchedules()` - получить все занятия с сортировкой
- `insert(ScheduleEntity schedule)` - добавить занятие
- `update(ScheduleEntity schedule)` - обновить занятие
- `delete(ScheduleEntity schedule)` - удалить занятие
- `getScheduleCount()` - количество занятий
- `getScheduleCountByType(String type)` - количество по типу

### 👨‍🎓 StudentDao
**Файл:** `StudentDao.java`
**Методы:**
- `getStudent()` - получить данные студента
- `insert(Student student)` - сохранить/обновить данные

---

## 🏭 Repository Pattern

### 📚 ScheduleRepository
**Файл:** `ScheduleRepository.java`
**Функциональность:**
- Обертка над ScheduleDao
- Асинхронные операции с ExecutorService
- Конвертация между Entity и Domain моделями
- Обработка ошибок и исключений

### 💾 ScheduleStorage
**Файл:** `ScheduleStorage.java`
**Функциональность:**
- Резервное хранилище в SharedPreferences
- JSON сериализация данных расписания
- Graceful degradation при сбоях БД

---

## 🔄 Двойное сохранение данных

### 📋 Приоритеты:
1. **Room Database** - основное хранилище
2. **SharedPreferences** - резервная копия

### 🔄 Процесс сохранения:
```java
// При изменении данных:
repository.insert(item);           // Сохраняем в Room
storage.saveSchedules(items);      // Сохраняем в SharedPreferences
```

### 🔄 Процесс загрузки:
```java
// При запуске фрагмента:
try {
    items = repository.getAllSchedules();  // Пробуем Room
} catch (Exception e) {
    items = storage.loadSchedules();   // Используем SharedPreferences
}
```

---

## 🎯 Особенности реализации

### ✅ Преимущества:
- **Надежность:** Данные не теряются при сбоях
- **Производительность:** Room оптимизирует запросы
- **Совместимость:** Работает на всех Android версиях
- **Масштабируемость:** Легко добавлять новые поля

### 🔧 Технические детали:
- **FallbackToDestructiveMigration:** Автоматическое пересоздание БД при изменениях
- **ExecutorService:** Асинхронные операции для UI
- **ViewBinding:** Безопасная работа с UI элементами
- **Material Design 3:** Современный интерфейс

---

## 📊 Статистика и аналитика

### 📈 ScheduleStatsUtils
**Файл:** `ScheduleStatsUtils.java`
**Возможности:**
- Подсчет общего количества занятий
- Распределение по типам (лекции/практики/лабы)
- Определение самого загруженного дня
- Поиск ближайшего занятия

### 👤 ProfileUtils
**Файл:** `ProfileUtils.java`
**Возможности:**
- Получение данных текущего студента
- Генерация приветствий по времени суток
- Извлечение инициалов для аватара
- Расчет возраста из даты рождения

---

## 🚀 Интеграция с UI

### 📱 BasicScheduleFragment:
- Автоматическая загрузка при открытии
- Обновление после каждого изменения
- Приветствие с именем студента
- Отображение группы в шапке

### 👤 BasicProfileFragment:
- Редактирование всех полей студента
- Автоматический расчет возраста
- Отображение статистики занятий
- Аватар с инициалами

---

## 📁 Файлы базы данных

### 📂 Основные файлы:
```
app/src/main/java/com/example/myapplication/database/
├── AppDatabase.java          # Главный класс БД
├── ScheduleDao.java          # DAO для расписания
└── ScheduleEntity.java       # Entity для занятий

app/src/main/java/com/example/myapplication/dao/
└── StudentDao.java          # DAO для студентов

app/src/main/java/com/example/myapplication/model/
└── Student.java             # Entity для студента

app/src/main/java/com/example/myapplication/repository/
└── ScheduleRepository.java   # Repository для расписания

app/src/main/java/com/example/myapplication/storage/
└── ScheduleStorage.java     # SharedPreferences хранилище

app/src/main/java/com/example/myapplication/utils/
├── ProfileUtils.java        # Утилиты профиля
└── ScheduleStatsUtils.java  # Статистика занятий
```

---

## 🔮 Будущие улучшения

### 📅 Для расписания:
- [ ] Повторяющиеся занятия
- [ ] Уведомления о занятиях
- [ ] Экспорт в календарь

### 👤 Для профиля:
- [ ] Фото профиля
- [ ] История изменений
- [ ] Резервное копирование

### 🗄️ Для базы данных:
- [ ] Миграции между версиями
- [ ] Шифрование данных
- [ ] Backup/Restore функционал

---

**🎯 Итог:** Надежная система хранения данных с двойным резервированием и современным UI!
