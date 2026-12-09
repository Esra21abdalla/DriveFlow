package com.driveflow.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentActivity extends Activity {

    DatabaseHelper databaseHelper;
    String studentPhone;

    TextView welcomeText;
    TextView selectedTeacherText;
    TextView lessonsBalanceText;
    TextView nextLessonText;
    TextView lessonsListText;

    Button chooseTeacherButton;
    Button logoutButton;
    Button notificationsButton;

    List<DatabaseHelper.TeacherInfo> teachers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_screen);

        databaseHelper = new DatabaseHelper(this);

        studentPhone = getIntent().getStringExtra("userPhone");

        welcomeText = findViewById(R.id.welcomeText);
        selectedTeacherText = findViewById(R.id.selectedTeacherText);
        lessonsBalanceText = findViewById(R.id.lessonsBalanceText);
        nextLessonText = findViewById(R.id.nextLessonText);
        lessonsListText = findViewById(R.id.lessonsListText);

        chooseTeacherButton = findViewById(R.id.chooseTeacherButton);
        logoutButton = findViewById(R.id.logoutButton);
        notificationsButton = findViewById(R.id.notificationsButton);

        notificationsButton.setOnClickListener(v -> openNotifications());

        String userName = getIntent().getStringExtra("userName");

        if (userName == null || userName.isEmpty()) {
            userName = "الطالب";
        }

        welcomeText.setText("مرحباً، " + userName);

        chooseTeacherButton.setOnClickListener(v -> showTeachers());
        logoutButton.setOnClickListener(v -> logout());

        loadStudentTeacher();
        loadStudentLessons();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && studentPhone != null) {
            loadStudentLessons();
            loadStudentTeacher();
        }
        if (notificationsButton != null) {
            updateNotificationsButton();
        }
    }

    private void loadStudentTeacher() {

        if (studentPhone == null || studentPhone.isEmpty()) {
            selectedTeacherText.setText("تعذر تحديد حساب الطالب");
            chooseTeacherButton.setVisibility(android.view.View.GONE);
            return;
        }

        String teacherName = databaseHelper.getStudentTeacher(studentPhone);

        if (teacherName != null) {
            selectedTeacherText.setText("المعلم المختار: " + teacherName);
            chooseTeacherButton.setVisibility(android.view.View.GONE);
        } else {
            selectedTeacherText.setText("لم يتم اختيار معلم بعد");
            chooseTeacherButton.setVisibility(android.view.View.VISIBLE);
        }
    }

    private void loadStudentLessons() {

        if (studentPhone == null || studentPhone.isEmpty()) {
            lessonsBalanceText.setText("تعذر تحميل رصيد الحصص");
            nextLessonText.setText("تعذر تحميل الحصة القادمة");
            lessonsListText.setText("تعذر تحميل المواعيد");
            return;
        }

        int remaining =
                databaseHelper.getStudentLessonsRemaining(studentPhone);

        lessonsBalanceText.setText("الحصص المتبقية: " + remaining);

        List<DatabaseHelper.StudentLessonInfo> lessons =
                databaseHelper.getStudentLessons(studentPhone);

        if (lessons == null || lessons.isEmpty()) {
            nextLessonText.setText("لا توجد حصة قادمة مجدولة حالياً");
            lessonsListText.setText("لا توجد مواعيد قادمة");
            return;
        }

        DatabaseHelper.StudentLessonInfo nextLesson = lessons.get(0);

        nextLessonText.setText(
                "الحصة القادمة\n" +
                "المعلم: " + safeText(nextLesson.teacherName) + "\n" +
                "التاريخ والوقت: " + formatDate(nextLesson.scheduledAt)
        );

        StringBuilder allLessons = new StringBuilder();

        for (int i = 0; i < lessons.size(); i++) {

            DatabaseHelper.StudentLessonInfo lesson = lessons.get(i);

            allLessons.append("الحصة ")
                    .append(i + 1)
                    .append("\n")
                    .append("المعلم: ")
                    .append(safeText(lesson.teacherName))
                    .append("\n")
                    .append("التاريخ والوقت: ")
                    .append(formatDate(lesson.scheduledAt));

            if (lesson.postponementsCount > 0) {
                allLessons.append("\nتم تأجيل هذه الحصة");
            }

            if (i < lessons.size() - 1) {
                allLessons.append("\n\n");
            }
        }

        lessonsListText.setText(allLessons.toString());
    }

    private String formatDate(long scheduledAt) {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "yyyy/MM/dd - hh:mm a",
                        Locale.getDefault()
                );

        return formatter.format(new Date(scheduledAt));
    }

    private String safeText(String value) {

        return (value == null || value.trim().isEmpty())
                ? "غير محدد"
                : value;
    }

    private void showTeachers() {

        teachers = databaseHelper.getTeacherOptions();

        if (teachers.isEmpty()) {
            Toast.makeText(
                    this,
                    "لا يوجد معلمون مسجلون حالياً",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String[] teacherNames = new String[teachers.size()];

        for (int i = 0; i < teachers.size(); i++) {

            DatabaseHelper.TeacherInfo teacher = teachers.get(i);

            teacherNames[i] = teacher.name +
                    "\nعدد الطلاب الحالي: " + teacher.studentsCount;
        }

        new AlertDialog.Builder(this)
                .setTitle("اختاري المعلم المناسب")
                .setItems(teacherNames, (dialog, which) ->
                        confirmTeacherSelection(teachers.get(which)))
                .setNegativeButton("إغلاق", null)
                .show();

    }
    private void confirmTeacherSelection(
            DatabaseHelper.TeacherInfo teacher) {

        new AlertDialog.Builder(this)
                .setTitle("تأكيد اختيار المعلم")
                .setMessage(
                        "هل تريد اعتماد المعلم " +
                        teacher.name +
                        "؟\n\nبعد الاعتماد لن تتمكن من تغيير اختيارك."
                )
                .setPositiveButton("اعتماد الاختيار", (dialog, which) -> {

                    boolean success =
                            databaseHelper.chooseTeacherForStudent(
                                    studentPhone,
                                    teacher.phone
                            );

                    if (success) {

                        Toast.makeText(
                                this,
                                "تم اعتماد المعلم بنجاح",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "تعذر اعتماد الاختيار",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    loadStudentTeacher();
                    loadStudentLessons();
                })
                .setNegativeButton("رجوع", null)
                .show();
    }

    private void logout() {

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void openNotifications() {

    Intent intent = new Intent(this, NotificationsActivity.class);
    intent.putExtra("phone", studentPhone);
    startActivity(intent);
}

private void updateNotificationsButton() {

    if (studentPhone == null || studentPhone.isEmpty()) {
        notificationsButton.setText("الإشعارات");
        return;
    }

    int unreadCount =
            databaseHelper.getUnreadNotificationsCount(studentPhone);

    notificationsButton.setText(
            unreadCount > 0
                    ? "الإشعارات (" + unreadCount + ")"
                    : "الإشعارات"
    );
}

}