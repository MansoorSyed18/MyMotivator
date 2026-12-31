package com.lifegrid.app.alarm;

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AlarmRingingActivity extends AppCompatActivity {
    private long activityId = 0L;
    private String title = "LifeGrid Alarm";
    private String category = "Routine";
    private String startTime = "";
    private String endTime = "";
    private String sound = "gentle_chime";
    private int snoozeMinutes = 5;
    private boolean vibrate = true;
    private String timezone = AlarmScheduler.DEFAULT_TIMEZONE;

    private TextView clockText;
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            clockHandler.postDelayed(this, 1000L);
        }
    };

    private final BroadcastReceiver dismissReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureLockScreenFlags();
        extractExtras(getIntent());
        setContentView(buildUi());

        IntentFilter filter = new IntentFilter(AlarmForegroundService.ACTION_ALARM_DISMISSED_BROADCAST);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(dismissReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(dismissReceiver, filter);
        }

        clockHandler.post(clockRunnable);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        extractExtras(intent);
        setContentView(buildUi());
    }

    private void configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null) {
                km.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                            | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            );
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(Color.parseColor("#020617"));
        getWindow().setNavigationBarColor(Color.parseColor("#020617"));
    }

    private void extractExtras(Intent intent) {
        if (intent == null) return;
        activityId = intent.getLongExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, 0L);
        String t = intent.getStringExtra(AlarmScheduler.EXTRA_TITLE);
        String c = intent.getStringExtra(AlarmScheduler.EXTRA_CATEGORY);
        String st = intent.getStringExtra(AlarmScheduler.EXTRA_START_TIME);
        String et = intent.getStringExtra(AlarmScheduler.EXTRA_END_TIME);
        String s = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND);
        String tz = intent.getStringExtra(AlarmScheduler.EXTRA_TIMEZONE);

        title = (t != null && !t.isEmpty()) ? t : "LifeGrid Alarm";
        category = (c != null && !c.isEmpty()) ? c : "Routine";
        startTime = st != null ? st : "";
        endTime = et != null ? et : "";
        sound = (s != null && !s.isEmpty()) ? s : "gentle_chime";
        snoozeMinutes = Math.max(1, intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 5));
        vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true);
        timezone = (tz != null && !tz.isEmpty()) ? tz : AlarmScheduler.DEFAULT_TIMEZONE;
    }

    private LinearLayout buildUi() {
        float dp = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#020617"));
        root.setPadding((int) (24 * dp), (int) (64 * dp), (int) (24 * dp), (int) (48 * dp));

        // Badge
        TextView badge = new TextView(this);
        badge.setText("LIFEGRID ACTIVITY ALARM");
        badge.setTextColor(Color.parseColor("#fbbf24"));
        badge.setTextSize(12f);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding((int) (16 * dp), (int) (6 * dp), (int) (16 * dp), (int) (6 * dp));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor("#291e06"));
        badgeBg.setCornerRadius(999 * dp);
        badgeBg.setStroke((int) (1 * dp), Color.parseColor("#f59e0b"));
        badge.setBackground(badgeBg);
        root.addView(badge);

        // Live IST Clock
        clockText = new TextView(this);
        clockText.setTextColor(Color.WHITE);
        clockText.setTextSize(48f);
        clockText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        clockText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams clockLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clockLp.topMargin = (int) (28 * dp);
        root.addView(clockText, clockLp);
        updateClock();

        // Timezone hint
        TextView tzText = new TextView(this);
        tzText.setText(timezone + " (IST)");
        tzText.setTextColor(Color.parseColor("#38bdf8"));
        tzText.setTextSize(12f);
        tzText.setGravity(Gravity.CENTER);
        root.addView(tzText);

        // Center Card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding((int) (24 * dp), (int) (28 * dp), (int) (24 * dp), (int) (28 * dp));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#0f172a"));
        cardBg.setCornerRadius(24 * dp);
        cardBg.setStroke((int) (2 * dp), Color.parseColor("#d97706"));
        card.setBackground(cardBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = (int) (36 * dp);
        cardLp.bottomMargin = (int) (36 * dp);

        TextView catView = new TextView(this);
        catView.setText(category.toUpperCase(Locale.ROOT) + " ROUTINE");
        catView.setTextColor(Color.parseColor("#94a3b8"));
        catView.setTextSize(11f);
        catView.setTypeface(null, Typeface.BOLD);
        catView.setGravity(Gravity.CENTER);
        card.addView(catView);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(26f);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = (int) (10 * dp);
        card.addView(titleView, titleLp);

        String scheduleLabel = startTime.isEmpty()
                ? "Scheduled now"
                : ("Scheduled: " + trimTime(startTime) + (endTime.isEmpty() ? "" : " - " + trimTime(endTime)));
        TextView schedView = new TextView(this);
        schedView.setText(scheduleLabel);
        schedView.setTextColor(Color.parseColor("#38bdf8"));
        schedView.setTextSize(15f);
        schedView.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        schedView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams schedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        schedLp.topMargin = (int) (12 * dp);
        card.addView(schedView, schedLp);

        root.addView(card, cardLp);

        // Spacer
        LinearLayout spacer = new LinearLayout(this);
        root.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Snooze Button
        Button snoozeBtn = new Button(this);
        snoozeBtn.setText("Snooze (" + snoozeMinutes + " min)");
        snoozeBtn.setAllCaps(false);
        snoozeBtn.setTextColor(Color.parseColor("#e2e8f0"));
        snoozeBtn.setTextSize(16f);
        snoozeBtn.setTypeface(null, Typeface.BOLD);
        GradientDrawable snoozeBg = new GradientDrawable();
        snoozeBg.setColor(Color.parseColor("#1e293b"));
        snoozeBg.setCornerRadius(18 * dp);
        snoozeBg.setStroke((int) (1 * dp), Color.parseColor("#475569"));
        snoozeBtn.setBackground(snoozeBg);
        snoozeBtn.setOnClickListener(v -> sendServiceAction(AlarmForegroundService.ACTION_SNOOZE_ALARM));
        LinearLayout.LayoutParams snoozeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * dp));
        snoozeLp.bottomMargin = (int) (14 * dp);
        root.addView(snoozeBtn, snoozeLp);

        // Stop Alarm Button
        Button stopBtn = new Button(this);
        stopBtn.setText("Stop Alarm");
        stopBtn.setAllCaps(false);
        stopBtn.setTextColor(Color.parseColor("#020617"));
        stopBtn.setTextSize(18f);
        stopBtn.setTypeface(null, Typeface.BOLD);
        GradientDrawable stopBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#f59e0b"), Color.parseColor("#f43f5e")}
        );
        stopBg.setCornerRadius(18 * dp);
        stopBtn.setBackground(stopBg);
        stopBtn.setOnClickListener(v -> sendServiceAction(AlarmForegroundService.ACTION_STOP_ALARM));
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (60 * dp));
        root.addView(stopBtn, stopLp);

        // Note
        TextView noteView = new TextView(this);
        noteView.setText("Stopping this alarm does not mark the activity as completed.");
        noteView.setTextColor(Color.parseColor("#64748b"));
        noteView.setTextSize(11f);
        noteView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.topMargin = (int) (14 * dp);
        root.addView(noteView, noteLp);

        return root;
    }

    private void sendServiceAction(String action) {
        Intent i = new Intent(this, AlarmForegroundService.class);
        i.setAction(action);
        i.putExtra(AlarmScheduler.EXTRA_ACTIVITY_ID, activityId);
        i.putExtra(AlarmScheduler.EXTRA_TITLE, title);
        i.putExtra(AlarmScheduler.EXTRA_CATEGORY, category);
        i.putExtra(AlarmScheduler.EXTRA_START_TIME, startTime);
        i.putExtra(AlarmScheduler.EXTRA_END_TIME, endTime);
        i.putExtra(AlarmScheduler.EXTRA_SOUND, sound);
        i.putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes);
        i.putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate);
        i.putExtra(AlarmScheduler.EXTRA_TIMEZONE, timezone);
        startService(i);
        finish();
    }

    private void updateClock() {
        if (clockText == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone(timezone));
        clockText.setText(sdf.format(new Date()));
    }

    private String trimTime(String t) {
        return t.length() >= 5 ? t.substring(0, 5) : t;
    }

    @Override
    protected void onDestroy() {
        clockHandler.removeCallbacks(clockRunnable);
        try {
            unregisterReceiver(dismissReceiver);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }
}
