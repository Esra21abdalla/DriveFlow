package com.driveflow.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.content.Intent;

public class AdminActivity extends Activity {

    DatabaseHelper databaseHelper;
    TextView welcomeText;
    TextView studentsCount, teachersCount;
    String adminPhone;
    Button notificationsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_screen);

        welcomeText = findViewById(R.id.welcomeText);

        String userName = getIntent().getStringExtra("userName");
        welcomeText.setText("مرحباً، " + userName);

        databaseHelper = new DatabaseHelper(this);

        adminPhone = getIntent().getStringExtra("userPhone");

        
        notificationsButton = findViewById(R.id.notificationsButton);
        
        notificationsButton.setOnClickListener(v -> openNotifications());
        studentsCount = findViewById(R.id.studentsCount);
        teachersCount = findViewById(R.id.teachersCount);

        loadStatistics();
        Button addTeacherButton = findViewById(R.id.addTeacherButton);
        Button viewTeachersButton = findViewById(R.id.viewTeachersButton);
        Button logoutButton = findViewById(R.id.logoutButton);

        addTeacherButton.setOnClickListener(v -> showAddTeacherDialog());
        viewTeachersButton.setOnClickListener(v -> showTeachers());  
        logoutButton.setOnClickListener(v -> logout());
    }

     @Override
     protected void onResume() {
         super.onResume();
     
         if (databaseHelper != null) {
             updateNotificationsButton();
         }
     }

    private void loadStatistics() {

        int students = databaseHelper.getUsersCount("student");
        int teachers = databaseHelper.getUsersCount("teacher");

        studentsCount.setText("الطلاب\n" + students);
        teachersCount.setText("المعلمون\n" + teachers);
    }
   
private void showAddTeacherDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);
    
        EditText nameInput = new EditText(this);
        nameInput.setHint("اسم المعلم");
        nameInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
    
        EditText phoneInput = new EditText(this);
        phoneInput.setHint("رقم هاتف المعلم");
        phoneInput.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
    
        EditText passwordInput = new EditText(this);
        passwordInput.setHint("كلمة المرور");
        passwordInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
    
        Spinner citySpinner = new Spinner(this);
    
        String[] cities = {
                "اختر المدينة",
                "بحري",
                "الخرطوم",
                "أم درمان"
        };
    
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                cities
        );
    
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
    
        citySpinner.setAdapter(adapter);
    
        layout.addView(nameInput);
        layout.addView(phoneInput);
        layout.addView(passwordInput);
        layout.addView(citySpinner);
    
        new AlertDialog.Builder(this)
                .setTitle("إضافة معلم جديد")
                .setView(layout)
                .setPositiveButton("حفظ", (dialog, which) -> {
    
                    String name = nameInput.getText().toString().trim();
                    String phone = phoneInput.getText().toString().trim();
                    String password = passwordInput.getText().toString();
                    String city = citySpinner.getSelectedItem().toString();
    
                    if (name.isEmpty() || phone.isEmpty() ||
                            password.isEmpty() || citySpinner.getSelectedItemPosition() == 0) {
    
                        Toast.makeText(this,
                                "يرجى إدخال جميع البيانات",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
    
                    boolean added = databaseHelper.registerTeacher(
                            name, phone, password, city
                    );
    
                    if (added) {
    
                        Toast.makeText(this,
                                "تمت إضافة المعلم بنجاح",
                                Toast.LENGTH_SHORT).show();
    
                        loadStatistics();
    
                    } else {
    
                        Toast.makeText(this,
                                "رقم الهاتف مستخدم من قبل",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }


  
  
    private void showTeachers() {
    
        java.util.List<String> teachers = databaseHelper.getTeachers();
    
        if (teachers.isEmpty()) {
            Toast.makeText(this,
                    "لا يوجد معلمون مسجلون",
                    Toast.LENGTH_SHORT).show();
            return;
        }
    
        LinearLayout teacherListLayout = new LinearLayout(this);
        teacherListLayout.setOrientation(LinearLayout.VERTICAL);
        teacherListLayout.setPadding(32, 16, 32, 16);
    
        for (String teacher : teachers) {
    
            TextView teacherText = new TextView(this);
            teacherText.setText(teacher);
            teacherText.setTextSize(16);
            teacherText.setTextColor(getColor(R.color.text_primary));
            teacherText.setPadding(16, 20, 16, 20);
    
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
    
            params.setMargins(0, 12, 0, 12);
    
            teacherListLayout.addView(teacherText, params);
        }
    
        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        scrollView.addView(teacherListLayout);
    
        new AlertDialog.Builder(this)
                .setTitle("قائمة المعلمين")
                .setView(scrollView)
                .setPositiveButton("إغلاق", null)
                .show();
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
    intent.putExtra("phone", adminPhone);
    startActivity(intent);
}

private void updateNotificationsButton() {

    if (adminPhone == null || adminPhone.isEmpty()) {
        notificationsButton.setText("الإشعارات");
        return;
    }

    int unreadCount =
            databaseHelper.getUnreadNotificationsCount(adminPhone);

    notificationsButton.setText(
            unreadCount > 0
                    ? "الإشعارات (" + unreadCount + ")"
                    : "الإشعارات"
    );
}

}
