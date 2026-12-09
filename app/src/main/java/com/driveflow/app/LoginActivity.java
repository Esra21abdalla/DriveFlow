package com.driveflow.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    EditText phoneInput, passwordInput;
    Button loginButton;
    TextView registerButton;
    EditText registerPhoneInput, registerPasswordInput;
    Button registerSubmitButton;
    TextView backToLoginButton;
    EditText registerNameInput;
    

    DatabaseHelper databaseHelper;
    boolean isRegisterPage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        initializeLoginScreen();
    }

    private void initializeLoginScreen() {

        setContentView(R.layout.login_screen);
        isRegisterPage = false;

        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        loginButton.setOnClickListener(v -> loginUser());
        registerButton.setOnClickListener(v -> showRegisterPage());
    }

    private void showRegisterPage() {

        setContentView(R.layout.register_screen);
        isRegisterPage = true;
        
        registerPhoneInput = findViewById(R.id.registerPhoneInput);
        registerNameInput = findViewById(R.id.registerNameInput);
        registerPasswordInput = findViewById(R.id.registerPasswordInput);
        registerSubmitButton = findViewById(R.id.registerSubmitButton);
        backToLoginButton = findViewById(R.id.backToLoginButton);
    
        registerSubmitButton.setOnClickListener(v -> registerStudent());
    
        backToLoginButton.setOnClickListener(v -> {
            setContentView(R.layout.login_screen);
            initializeLoginScreen();
        });
    }

   private void registerStudent() {
    
        String name = registerNameInput.getText().toString().trim();
        String phone = registerPhoneInput.getText().toString().trim();
        String password = registerPasswordInput.getText().toString();
    
        if (name.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "يرجى إدخال جميع البيانات",
                    Toast.LENGTH_SHORT).show();
            return;
        }
    
        boolean registered = databaseHelper.registerStudent(name, phone, password);
    
        if (registered) {
            Toast.makeText(this,
                    "تم إنشاء الحساب بنجاح",
                    Toast.LENGTH_SHORT).show();
    
            initializeLoginScreen();
    
        } else {
            Toast.makeText(this,
                    "رقم الهاتف مستخدم من قبل",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loginUser() {

        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "يرجى إدخال رقم الهاتف وكلمة المرور",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String role = databaseHelper.login(phone, password);

        if (role == null) {
            Toast.makeText(this,
                   "رقم الهاتف أو كلمة المرور غير صحيحة",  
                   Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent;

        switch (role) {

            case "admin":
                intent = new Intent(this, AdminActivity.class);
                break;

            case "teacher":
                intent = new Intent(this, TeacherActivity.class);
                break;

            case "student":
                intent = new Intent(this, StudentActivity.class);
                break;

            default:
                return;
        }

        String userName = databaseHelper.getUserName(phone);

        intent.putExtra("userName", userName);
        intent.putExtra("userPhone", phone);
        
        startActivity(intent);
        finish();
    }
    @Override
    public void onBackPressed() {
    
        if (isRegisterPage) {
            initializeLoginScreen();
        } else {
            super.onBackPressed();
        }
    }

}
