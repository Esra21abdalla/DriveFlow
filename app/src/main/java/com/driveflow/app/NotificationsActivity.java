package com.driveflow.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationsActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private String userPhone;

    private LinearLayout notificationContainer;
    private TextView emptyText;
    private TextView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        databaseHelper = new DatabaseHelper(this);

        userPhone = getIntent().getStringExtra("phone");

        notificationContainer = findViewById(R.id.notificationContainer);
        emptyText = findViewById(R.id.emptyText);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());

        if (userPhone == null || userPhone.trim().isEmpty()) {
            Toast.makeText(this,
                    "تعذر تحديد الحساب الحالي",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadNotifications();
    }

    private void loadNotifications() {

        notificationContainer.removeAllViews();

        List<DatabaseHelper.NotificationInfo> notifications =
                databaseHelper.getNotifications(userPhone);

        if (notifications.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            return;
        }

        emptyText.setVisibility(View.GONE);

        for (DatabaseHelper.NotificationInfo notification : notifications) {
            addNotificationCard(notification);
        }
    }

    private void addNotificationCard(
            DatabaseHelper.NotificationInfo notification) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);
        card.setBackgroundColor(
                notification.isRead ? Color.WHITE : Color.rgb(232, 239, 250)
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = 14;
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(notification.title);
        title.setTextSize(17);
        title.setTextColor(Color.rgb(23, 43, 77));
        title.setTypeface(null, Typeface.BOLD);

        TextView message = new TextView(this);
        message.setText(notification.message);
        message.setTextSize(15);
        message.setTextColor(Color.rgb(80, 90, 105));
        message.setPadding(0, 8, 0, 8);

        TextView date = new TextView(this);

        SimpleDateFormat formatter = new SimpleDateFormat(
                "yyyy/MM/dd - hh:mm a",
                Locale.getDefault()
        );

        date.setText(formatter.format(
                new Date(notification.createdAt)
        ));

        date.setTextSize(12);
        date.setTextColor(Color.GRAY);
        date.setGravity(Gravity.END);

        card.addView(title);
        card.addView(message);
        card.addView(date);

        if (!notification.isRead) {
            TextView newLabel = new TextView(this);
            newLabel.setText("جديد");
            newLabel.setTextSize(12);
            newLabel.setTextColor(Color.rgb(35, 90, 160));
            newLabel.setPadding(0, 0, 0, 8);

            card.addView(newLabel, 0);
        }

        card.setOnClickListener(v -> {

            if (!notification.isRead) {
                databaseHelper.markNotificationAsRead(notification.id);
                loadNotifications();
            }
        });

        notificationContainer.addView(card);
    }
}
