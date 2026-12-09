package com.driveflow.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TeacherActivity extends Activity {

    DatabaseHelper databaseHelper;
    String teacherPhone;

    TextView welcomeText;
    LinearLayout studentsContainer;
    TextView nextStudentText;
    TextView nextLessonTimeText;
    Button postpone30Button;
    Button postpone60Button;
    Button completeLessonButton;
    Button cancelLessonButton;
    Button logoutButton;
    Button notificationsButton;

    DatabaseHelper.LessonInfo nextLesson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.teacher_screen);

        databaseHelper = new DatabaseHelper(this);

        teacherPhone = getIntent().getStringExtra("userPhone");

        welcomeText = findViewById(R.id.welcomeText);
        studentsContainer = findViewById(R.id.studentsContainer);
        nextStudentText = findViewById(R.id.nextStudentText);
        nextLessonTimeText = findViewById(R.id.nextLessonTimeText);

        postpone30Button = findViewById(R.id.postpone30Button);
        postpone60Button = findViewById(R.id.postpone60Button);
        completeLessonButton = findViewById(R.id.completeLessonButton);
        cancelLessonButton = findViewById(R.id.cancelLessonButton);
        logoutButton = findViewById(R.id.logoutButton);
        notificationsButton = findViewById(R.id.notificationsButton);

        notificationsButton.setOnClickListener(v -> openNotifications());

        String userName = getIntent().getStringExtra("userName");

        if (userName == null || userName.isEmpty()) {
            userName = "المعلم";
        }

        welcomeText.setText("مرحباً، " + userName);

        postpone30Button.setOnClickListener(v -> postponeLesson(30));
        postpone60Button.setOnClickListener(v -> postponeLesson(60));
        completeLessonButton.setOnClickListener(v -> completeLesson());
        cancelLessonButton.setOnClickListener(v -> confirmCancelLesson());
        logoutButton.setOnClickListener(v -> logout());

        loadTeacherData();
    }

    @Override
    protected void onResume() {
        super.onResume();
    
        if (databaseHelper != null && teacherPhone != null) {
            updateNotificationsButton();
        }
    }
    private void loadTeacherData() {

        if (teacherPhone == null || teacherPhone.isEmpty()) {
            Toast.makeText(this,
                    "تعذر تحديد حساب المعلم",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        loadStudents();
        loadNextLesson();
    }

    private void loadStudents() {

        studentsContainer.removeAllViews();

        List<String> students =
                databaseHelper.getTeacherStudents(teacherPhone);

        if (students.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("لا يوجد طلاب معيّنون لك حالياً");
            emptyText.setTextSize(15);
            emptyText.setPadding(12, 12, 12, 12);
            emptyText.setTextColor(getResources().getColor(R.color.text_secondary));

            studentsContainer.addView(emptyText);
            return;
        }

        for (String student : students) {

            LinearLayout studentLayout = new LinearLayout(this);
            studentLayout.setOrientation(LinearLayout.VERTICAL);
            studentLayout.setPadding(16, 16, 16, 16);
            studentLayout.setBackgroundColor(
                    getResources().getColor(R.color.white)
            );

            LinearLayout.LayoutParams layoutParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            layoutParams.bottomMargin = 12;
            studentLayout.setLayoutParams(layoutParams);

            TextView studentText = new TextView(this);
            studentText.setText(student);
            studentText.setTextSize(15);
            studentText.setTextColor(
                    getResources().getColor(R.color.text_primary)
            );

            Button scheduleButton = new Button(this);
            scheduleButton.setText("جدولة حصة");
            scheduleButton.setBackgroundTintList(
                    getResources().getColorStateList(R.color.turquoise)
            );
            scheduleButton.setTextColor(
                    getResources().getColor(R.color.white)
            );

            String studentPhone = getStudentPhone(student);

            scheduleButton.setOnClickListener(v -> {
                if (studentPhone == null || studentPhone.isEmpty()) {
                    Toast.makeText(this,
                            "تعذر تحديد رقم هاتف الطالب",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                showScheduleWarning(studentPhone);
            });

            studentLayout.addView(studentText);
            studentLayout.addView(scheduleButton);

            studentsContainer.addView(studentLayout);
        }
    }

    private String getStudentPhone(String student) {

        String[] lines = student.split("\n");

        for (String line : lines) {
            if (line.startsWith("الهاتف:")) {
                return line.substring("الهاتف:".length()).trim();
            }
        }

        return null;
    }

    private void showScheduleWarning(String studentPhone) {

        new AlertDialog.Builder(this)
                .setTitle("تنبيه قبل الجدولة")
                .setMessage("يرجى تحديد موعد الحصة قبل 24 ساعة على الأقل من وقتها.")
                .setPositiveButton("متابعة", (dialog, which) ->
                        showDatePicker(studentPhone))
                .setNegativeButton("رجوع", null)
                .show();
    }

    private void showDatePicker(String studentPhone) {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    showTimePicker(studentPhone, selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void showTimePicker(String studentPhone, Calendar selectedDate) {

        Calendar currentTime = Calendar.getInstance();

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    selectedDate.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDate.set(Calendar.MINUTE, minute);
                    selectedDate.set(Calendar.SECOND, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);

                    long scheduledAt = selectedDate.getTimeInMillis();

                    confirmSchedule(studentPhone, scheduledAt);
                },
                currentTime.get(Calendar.HOUR_OF_DAY),
                currentTime.get(Calendar.MINUTE),
                false
        );

        timePickerDialog.show();
    }

    private void confirmSchedule(String studentPhone, long scheduledAt) {

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd/MM/yyyy - hh:mm a",
                Locale.getDefault()
        );

        String lessonDate = dateFormat.format(new Date(scheduledAt));

        new AlertDialog.Builder(this)
                .setTitle("تأكيد موعد الحصة")
                .setMessage("موعد الحصة: " + lessonDate +
                        "\nمدة الحصة: ساعة واحدة")
                .setPositiveButton("تأكيد الجدولة", (dialog, which) ->
                        saveLesson(studentPhone, scheduledAt))
                .setNegativeButton("تعديل الموعد", (dialog, which) ->
                        showDatePicker(studentPhone))
                .show();
    }

    private void saveLesson(String studentPhone, long scheduledAt) {

        boolean success =
                databaseHelper.scheduleLesson(studentPhone, scheduledAt);

        if (success) {
            Toast.makeText(this,
                    "تمت جدولة الحصة بنجاح",
                    Toast.LENGTH_SHORT).show();

            loadTeacherData();

        } else {
            Toast.makeText(this,
                    "تعذرت جدولة الحصة. تأكدي من تعيين الطالب لك ووجود رصيد حصص",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadNextLesson() {

        nextLesson = databaseHelper.getNextLesson(teacherPhone);

        if (nextLesson == null) {

            nextStudentText.setText("لا توجد حصة قادمة");
            nextLessonTimeText.setText("");

            setLessonButtonsVisibility(View.GONE);
            return;
        }

        nextStudentText.setText("الطالب: " + nextLesson.studentName);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "dd/MM/yyyy - hh:mm a",
                        Locale.getDefault()
                );

        String lessonDate =
                dateFormat.format(new Date(nextLesson.scheduledAt));

        nextLessonTimeText.setText(
                "موعد الحصة: " + lessonDate + "\nمدة الحصة: ساعة واحدة"
        );

        setLessonButtonsVisibility(View.VISIBLE);

        if (nextLesson.postponementsCount >= 1) {
            postpone30Button.setEnabled(false);
            postpone60Button.setEnabled(false);
        } else {
            postpone30Button.setEnabled(true);
            postpone60Button.setEnabled(true);
        }
    }

    private void setLessonButtonsVisibility(int visibility) {

        postpone30Button.setVisibility(visibility);
        postpone60Button.setVisibility(visibility);
        completeLessonButton.setVisibility(visibility);
        cancelLessonButton.setVisibility(visibility);
    }

    private void postponeLesson(int minutes) {

        if (nextLesson == null) {
            return;
        }

        boolean success =
                databaseHelper.postponeLesson(nextLesson.id, minutes);

        if (success) {
            Toast.makeText(this,
                    "تم تأجيل الحصة بنجاح",
                    Toast.LENGTH_SHORT).show();

            loadTeacherData();

        } else {
            Toast.makeText(this,
                    "تعذر التأجيل. تأكدي من الشروط وموعد الحصة",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void completeLesson() {

        if (nextLesson == null) {
            return;
        }

        boolean success =
                databaseHelper.completeLesson(nextLesson.id);

        if (success) {
            Toast.makeText(this,
                    "تم إكمال الحصة وخصم حصة من رصيد الطالب",
                    Toast.LENGTH_SHORT).show();

            loadTeacherData();

        } else {
            Toast.makeText(this,
                    "تعذر إكمال الحصة. قد يكون رصيد الطالب غير كافٍ",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void confirmCancelLesson() {

        if (nextLesson == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("إلغاء الحصة")
                .setMessage("هل أنت متأكد من إلغاء حصة الطالب " +
                        nextLesson.studentName + "؟")
                .setPositiveButton("إلغاء الحصة",
                        (dialog, which) -> cancelLesson())
                .setNegativeButton("رجوع", null)
                .show();
    }

    private void cancelLesson() {

        boolean success =
                databaseHelper.cancelLesson(nextLesson.id);

        if (success) {
            Toast.makeText(this,
                    "تم إلغاء الحصة بنجاح",
                    Toast.LENGTH_SHORT).show();

            loadTeacherData();

        } else {
            Toast.makeText(this,
                    "تعذر الإلغاء. يجب الإلغاء قبل الموعد بـ12 ساعة على الأقل",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void logout() {

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
private void openNotifications() {

    Intent intent = new Intent(this, NotificationsActivity.class);
    intent.putExtra("phone", teacherPhone);
    startActivity(intent);
}

private void updateNotificationsButton() {

    if (teacherPhone == null || teacherPhone.isEmpty()) {
        notificationsButton.setText("الإشعارات");
        return;
    }

    int unreadCount =
            databaseHelper.getUnreadNotificationsCount(teacherPhone);

    notificationsButton.setText(
            unreadCount > 0
                    ? "الإشعارات (" + unreadCount + ")"
                    : "الإشعارات"
    );
}

}
