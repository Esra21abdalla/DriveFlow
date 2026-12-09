package com.driveflow.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DriveFlow.db";
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_USERS = "users";
    private static final String TABLE_LESSONS = "lessons";
    private static final String TABLE_NOTIFICATIONS = "notifications";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "phone TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL, " +
                "city TEXT, " +
                "teacher_id INTEGER, " +
                "lessons_remaining INTEGER DEFAULT 0)";

        db.execSQL(createUsersTable);

        createLessonsTable(db);
        createNotificationsTable(db);

        ContentValues admin = new ContentValues();
        admin.put("phone", "0900000000");
        admin.put("password", "Admin@123");
        admin.put("role", "admin");

        db.insert(TABLE_USERS, null, admin);
    }

    private void createLessonsTable(SQLiteDatabase db) {

        String createTable = "CREATE TABLE IF NOT EXISTS " + TABLE_LESSONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id INTEGER NOT NULL, " +
                "teacher_id INTEGER NOT NULL, " +
                "scheduled_at INTEGER NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'scheduled', " +
                "postponements_count INTEGER DEFAULT 0)";

        db.execSQL(createTable);
    }

        private void createNotificationsTable(SQLiteDatabase db) {
       
        String createTable = "CREATE TABLE IF NOT EXISTS " +
                TABLE_NOTIFICATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "recipient_phone TEXT NOT NULL, " +
                "title TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "type TEXT, " +
                "created_at INTEGER NOT NULL, " +
                "is_read INTEGER DEFAULT 0, " +
                "lesson_id INTEGER)";

            db.execSQL(createTable);
        }

  
        private void saveNotification(SQLiteDatabase db, String phone,String title,
            String message,String type, int lessonId) {
    
        ContentValues values = new ContentValues();
        values.put("recipient_phone", phone);
        values.put("title", title);
        values.put("message", message);
        values.put("type", type);
        values.put("created_at", System.currentTimeMillis());
        values.put("is_read", 0);
        values.put("lesson_id", lessonId);
    
        db.insert(TABLE_NOTIFICATIONS, null, values);
    }

        private void notifyLessonParticipants(SQLiteDatabase db, int lessonId,String title,
            String message,String type) {

            Cursor cursor = db.rawQuery(
                    "SELECT s.phone, t.phone " +
                    "FROM " + TABLE_LESSONS + " l " +
                    "INNER JOIN " + TABLE_USERS + " s ON l.student_id = s.id " +
                    "INNER JOIN " + TABLE_USERS + " t ON l.teacher_id = t.id " +
                            "WHERE l.id = ?",
                    new String[]{String.valueOf(lessonId)}
            );
          
            if (cursor.moveToFirst()) {
                String studentPhone = cursor.getString(0);
                String teacherPhone = cursor.getString(1);

                saveNotification(db, studentPhone, title, message, type, lessonId);
                saveNotification(db, teacherPhone, title, message, type, lessonId);
            }
        
            cursor.close();
        }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN name TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN city TEXT");
        }

        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN teacher_id INTEGER");
            db.execSQL("ALTER TABLE " + TABLE_USERS +
                    " ADD COLUMN lessons_remaining INTEGER DEFAULT 0");

            createLessonsTable(db);
        }
            if (oldVersion < 4) {
                createNotificationsTable(db);
            }
    }

    public boolean registerStudent(String name, String phone, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("password", password);
        values.put("role", "student");
        values.put("lessons_remaining", 12);

        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean registerStudent(String phone, String password) {
        return registerStudent("", phone, password);
    }

    public String login(String phone, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT role FROM " + TABLE_USERS +
                        " WHERE phone = ? AND password = ?",
                new String[]{phone, password}
        );

        String role = null;

        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }

        cursor.close();

        return role;
    }

    public String getUserName(String phone) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM " + TABLE_USERS +
                        " WHERE phone = ?",
                new String[]{phone}
        );

        String name = "";

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);

            if (name == null) {
                name = "";
            }
        }

        cursor.close();

        return name;
    }

    public int getUsersCount(String role) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_USERS +
                        " WHERE role = ?",
                new String[]{role}
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public boolean registerTeacher(String name, String phone,
                                   String password, String city) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("password", password);
        values.put("role", "teacher");
        values.put("city", city);

        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean registerTeacher(String phone, String password) {
        return registerTeacher("", phone, password, "");
    }

    public List<String> getTeachers() {

        SQLiteDatabase db = this.getReadableDatabase();

        List<String> teachers = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT name, phone, city FROM " + TABLE_USERS +
                        " WHERE role = ? ORDER BY id DESC",
                new String[]{"teacher"}
        );

        while (cursor.moveToNext()) {

            String name = cursor.getString(0);
            String phone = cursor.getString(1);
            String city = cursor.getString(2);

            if (name == null || name.isEmpty()) {
                name = "غير محدد";
            }

            if (city == null || city.isEmpty()) {
                city = "غير محددة";
            }

            teachers.add(
                    "الاسم: " + name +
                            "\nالهاتف: " + phone +
                            "\nالمدينة: " + city
            );
        }

        cursor.close();

        return teachers;
    }

    public boolean assignStudentToTeacher(String studentPhone, String teacherPhone,
                                          int lessonsCount) {

        if (lessonsCount < 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS +
                        " WHERE phone = ? AND role = 'teacher'",
                new String[]{teacherPhone}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        int teacherId = cursor.getInt(0);
        cursor.close();

        ContentValues values = new ContentValues();
        values.put("teacher_id", teacherId);
        values.put("lessons_remaining", lessonsCount);

        int result = db.update(
                TABLE_USERS,
                values,
                "phone = ? AND role = 'student'",
                new String[]{studentPhone}
        );

        return result > 0;
    }

    public boolean setStudentLessons(String studentPhone, int lessonsCount) {

        if (lessonsCount < 0) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("lessons_remaining", lessonsCount);

        int result = db.update(
                TABLE_USERS,
                values,
                "phone = ? AND role = 'student'",
                new String[]{studentPhone}
        );

        return result > 0;
    }

    public List<String> getTeacherStudents(String teacherPhone) {

        SQLiteDatabase db = this.getReadableDatabase();

        List<String> students = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT s.name, s.phone, s.lessons_remaining " +
                        "FROM " + TABLE_USERS + " s " +
                        "INNER JOIN " + TABLE_USERS + " t " +
                        "ON s.teacher_id = t.id " +
                        "WHERE t.phone = ? AND t.role = 'teacher' " +
                        "AND s.role = 'student' ORDER BY s.name",
                new String[]{teacherPhone}
        );

        while (cursor.moveToNext()) {

            String name = cursor.getString(0);
            String phone = cursor.getString(1);
            int lessons = cursor.getInt(2);

            if (name == null || name.isEmpty()) {
                name = "غير محدد";
            }

            students.add(
                    "الاسم: " + name +
                            "\nالهاتف: " + phone +
                            "\nالحصص المتبقية: " + lessons
            );
        }

        cursor.close();

        return students;
    }

    public boolean scheduleLesson(String studentPhone, long scheduledAt) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, teacher_id, lessons_remaining FROM " + TABLE_USERS +
                        " WHERE phone = ? AND role = 'student'",
                new String[]{studentPhone}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        int studentId = cursor.getInt(0);
        int teacherId = cursor.getInt(1);
        int lessonsRemaining = cursor.getInt(2);

        cursor.close();

        if (teacherId == 0 || lessonsRemaining <= 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("student_id", studentId);
        values.put("teacher_id", teacherId);
        values.put("scheduled_at", scheduledAt);
        values.put("status", "scheduled");
        values.put("postponements_count", 0);

        return db.insert(TABLE_LESSONS, null, values) != -1;
    }

    public LessonInfo getNextLesson(String teacherPhone) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT l.id, s.name, s.phone, l.scheduled_at, " +
                        "l.postponements_count, s.lessons_remaining " +
                        "FROM " + TABLE_LESSONS + " l " +
                        "INNER JOIN " + TABLE_USERS + " t ON l.teacher_id = t.id " +
                        "INNER JOIN " + TABLE_USERS + " s ON l.student_id = s.id " +
                        "WHERE t.phone = ? AND l.status = 'scheduled' " +
                        "AND l.scheduled_at >= ? " +
                        "ORDER BY l.scheduled_at ASC LIMIT 1",
                new String[]{
                        teacherPhone,
                        String.valueOf(System.currentTimeMillis())
                }
        );

        LessonInfo lesson = null;

        if (cursor.moveToFirst()) {
            lesson = new LessonInfo(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getLong(3),
                    cursor.getInt(4),
                    cursor.getInt(5)
            );
        }

        cursor.close();

        return lesson;
    }

    public boolean postponeLesson(int lessonId, int minutes) {

        if (minutes != 30 && minutes != 60) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT scheduled_at, postponements_count, status " +
                        "FROM " + TABLE_LESSONS + " WHERE id = ?",
                new String[]{String.valueOf(lessonId)}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        long scheduledAt = cursor.getLong(0);
        int postponements = cursor.getInt(1);
        String status = cursor.getString(2);

        cursor.close();

        long now = System.currentTimeMillis();

        if (!"scheduled".equals(status) ||
                postponements >= 1 ||
                scheduledAt - now < 3 * 60 * 60 * 1000L) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("scheduled_at", scheduledAt + minutes * 60 * 1000L);
        values.put("postponements_count", 1);

       int result = db.update(
        TABLE_LESSONS,
        values,
        "id = ? AND status = 'scheduled' AND postponements_count = 0",
        new String[]{String.valueOf(lessonId)}
);

        if (result > 0) {
        
            String message = "تم تأجيل الحصة لمدة " + minutes + " دقيقة.";

            notifyLessonParticipants(
                db,
                lessonId,
                "تأجيل الحصة",
                message,
                "postponed"
                );
        
            return true;
        }
        
        return false;
    }

    public boolean cancelLesson(int lessonId) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT scheduled_at, status FROM " + TABLE_LESSONS +
                        " WHERE id = ?",
                new String[]{String.valueOf(lessonId)}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        long scheduledAt = cursor.getLong(0);
        String status = cursor.getString(1);

        cursor.close();

        long now = System.currentTimeMillis();

        if (!"scheduled".equals(status) ||
                scheduledAt - now < 12 * 60 * 60 * 1000L) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("status", "cancelled");

        int result = db.update(
        TABLE_LESSONS,
        values,
        "id = ? AND status = 'scheduled'",
        new String[]{String.valueOf(lessonId)}
    );

        if (result > 0) {

            notifyLessonParticipants(
                    db,
                    lessonId,
                    "إلغاء الحصة",
                    "تم إلغاء الحصة المجدولة.",
                    "cancelled"
            );
        
            return true;
        }
        
        return false;
    }

    
    public boolean completeLesson(int lessonId) {
    
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
    
        try {
            Cursor cursor = db.rawQuery(
                    "SELECT student_id FROM " + TABLE_LESSONS +
                            " WHERE id = ? AND status = 'scheduled'",
                    new String[]{String.valueOf(lessonId)}
            );
    
            if (!cursor.moveToFirst()) {
                cursor.close();
                return false;
            }
    
            int studentId = cursor.getInt(0);
            cursor.close();
    
            android.database.sqlite.SQLiteStatement statement =
                    db.compileStatement(
                            "UPDATE " + TABLE_USERS +
                                    " SET lessons_remaining = lessons_remaining - 1 " +
                                    "WHERE id = ? AND lessons_remaining > 0"
                    );
    
            statement.bindLong(1, studentId);
            int studentUpdated = statement.executeUpdateDelete();
            statement.close();
    
            if (studentUpdated == 0) {
                return false;
            }
    
            ContentValues lessonValues = new ContentValues();
            lessonValues.put("status", "completed");
    
            int lessonUpdated = db.update(
                    TABLE_LESSONS,
                    lessonValues,
                    "id = ? AND status = 'scheduled'",
                    new String[]{String.valueOf(lessonId)}
            );
    
            if (lessonUpdated == 0) {
                return false;
            }
    
            db.setTransactionSuccessful();
            return true;
    
        } finally {
            db.endTransaction();
        }
    }
    
      public List<TeacherInfo> getTeacherOptions() {
    
        SQLiteDatabase db = this.getReadableDatabase();
        List<TeacherInfo> teachers = new ArrayList<>();
    
        Cursor cursor = db.rawQuery(
                "SELECT t.name, t.phone, COUNT(s.id) " +
                        "FROM " + TABLE_USERS + " t " +
                        "LEFT JOIN " + TABLE_USERS + " s " +
                        "ON s.teacher_id = t.id AND s.role = 'student' " +
                        "WHERE t.role = 'teacher' " +
                        "GROUP BY t.id, t.name, t.phone " +
                        "ORDER BY COUNT(s.id), t.name",
                null
        );
    
        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            String phone = cursor.getString(1);
            int studentsCount = cursor.getInt(2);
    
            if (name == null || name.isEmpty()) {
                name = "معلم بدون اسم";
            }
    
            teachers.add(new TeacherInfo(name, phone, studentsCount));
        }
    
        cursor.close();
        return teachers;
    }
    
    public String getStudentTeacher(String studentPhone) {
    
        SQLiteDatabase db = this.getReadableDatabase();
    
        Cursor cursor = db.rawQuery(
                "SELECT t.name FROM " + TABLE_USERS + " s " +
                        "INNER JOIN " + TABLE_USERS + " t " +
                        "ON s.teacher_id = t.id " +
                        "WHERE s.phone = ? AND s.role = 'student'",
                new String[]{studentPhone}
        );
    
        String teacherName = null;
    
        if (cursor.moveToFirst()) {
            teacherName = cursor.getString(0);
        }
    
        cursor.close();
        return teacherName;
    }
    
  
    public boolean chooseTeacherForStudent(String studentPhone, String teacherPhone) {
    
        SQLiteDatabase db = this.getWritableDatabase();
    
        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_USERS +
                        " WHERE phone = ? AND role = 'teacher'",
                new String[]{teacherPhone}
        );
    
        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }
    
        int teacherId = cursor.getInt(0);
        cursor.close();
    
        ContentValues values = new ContentValues();
        values.put("teacher_id", teacherId);
    
        int result = db.update(
                TABLE_USERS,
                values,
                "phone = ? AND role = 'student' AND teacher_id IS NULL",
                new String[]{studentPhone}
        );
    
        return result > 0;
    }

    
    public int getStudentLessonsRemaining(String studentPhone) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT lessons_remaining FROM " + TABLE_USERS +
                        " WHERE phone = ? AND role = 'student'",
                new String[]{studentPhone}
        );

        int lessonsRemaining = 0;

        if (cursor.moveToFirst()) {
            lessonsRemaining = cursor.getInt(0);
        }

        cursor.close();
        return lessonsRemaining;
    }

    public List<StudentLessonInfo> getStudentLessons(String studentPhone) {

        SQLiteDatabase db = this.getReadableDatabase();
        List<StudentLessonInfo> lessons = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT l.id, l.scheduled_at, t.name, t.phone, " +
                        "l.postponements_count " +
                        "FROM " + TABLE_LESSONS + " l " +
                        "INNER JOIN " + TABLE_USERS + " s ON l.student_id = s.id " +
                        "INNER JOIN " + TABLE_USERS + " t ON l.teacher_id = t.id " +
                        "WHERE s.phone = ? AND s.role = 'student' " +
                        "AND l.status = 'scheduled' " +
                        "AND l.scheduled_at >= ? " +
                        "ORDER BY l.scheduled_at ASC",
                new String[]{
                        studentPhone,
                        String.valueOf(System.currentTimeMillis())
                }
        );

        while (cursor.moveToNext()) {
            String teacherName = cursor.getString(2);

            if (teacherName == null || teacherName.isEmpty()) {
                teacherName = "غير محدد";
            }

            lessons.add(new StudentLessonInfo(
                    cursor.getInt(0),
                    cursor.getLong(1),
                    teacherName,
                    cursor.getString(3),
                    cursor.getInt(4)
            ));
        }

        cursor.close();
        return lessons;
    }

    public static class TeacherInfo {
    
        public String name;
        public String phone;
        public int studentsCount;
    
        public TeacherInfo(String name, String phone, int studentsCount) {
            this.name = name;
            this.phone = phone;
            this.studentsCount = studentsCount;
        }
    }

    public static class StudentLessonInfo {

        public int id;
        public long scheduledAt;
        public String teacherName;
        public String teacherPhone;
        public int postponementsCount;

        public StudentLessonInfo(int id, long scheduledAt, String teacherName,
                                 String teacherPhone, int postponementsCount) {
            this.id = id;
            this.scheduledAt = scheduledAt;
            this.teacherName = teacherName;
            this.teacherPhone = teacherPhone;
            this.postponementsCount = postponementsCount;
        }
    }

    public static class LessonInfo {

        public int id;
        public String studentName;
        public String studentPhone;
        public long scheduledAt;
        public int postponementsCount;
        public int lessonsRemaining;

        public LessonInfo(int id, String studentName, String studentPhone,
                          long scheduledAt, int postponementsCount,
                          int lessonsRemaining) {

            this.id = id;
            this.studentName = studentName;
            this.studentPhone = studentPhone;
            this.scheduledAt = scheduledAt;
            this.postponementsCount = postponementsCount;
            this.lessonsRemaining = lessonsRemaining;
        }
    }
public static class NotificationInfo {

        public int id;
        public String title;
        public String message;
        public String type;
        public long createdAt;
        public boolean isRead;
        public int lessonId;

        public NotificationInfo(int id, String title, String message,
                                String type, long createdAt,
                                boolean isRead, int lessonId) {

            this.id = id;
            this.title = title;
            this.message = message;
            this.type = type;
            this.createdAt = createdAt;
            this.isRead = isRead;
            this.lessonId = lessonId;
        }
    }
public List<NotificationInfo> getNotifications(String phone) {

    SQLiteDatabase db = this.getReadableDatabase();

    List<NotificationInfo> notifications = new ArrayList<>();

    Cursor cursor = db.rawQuery(
            "SELECT id, title, message, type, created_at, is_read, lesson_id " +
                    "FROM " + TABLE_NOTIFICATIONS +
                    " WHERE recipient_phone = ? " +
                    "ORDER BY created_at DESC",
            new String[]{phone}
    );

    while (cursor.moveToNext()) {

        notifications.add(new NotificationInfo(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getLong(4),
                cursor.getInt(5) == 1,
                cursor.getInt(6)
        ));
    }

    cursor.close();

    return notifications;
}
public boolean markNotificationAsRead(int notificationId) {

    SQLiteDatabase db = this.getWritableDatabase();

    ContentValues values = new ContentValues();
    values.put("is_read", 1);

    int result = db.update(
            TABLE_NOTIFICATIONS,
            values,
            "id = ?",
            new String[]{String.valueOf(notificationId)}
    );

    return result > 0;
}
public int getUnreadNotificationsCount(String phone) {

    SQLiteDatabase db = this.getReadableDatabase();

    Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + TABLE_NOTIFICATIONS +
                    " WHERE recipient_phone = ? AND is_read = 0",
            new String[]{phone}
    );

    int count = 0;

    if (cursor.moveToFirst()) {
        count = cursor.getInt(0);
    }

    cursor.close();

    return count;
}

}
