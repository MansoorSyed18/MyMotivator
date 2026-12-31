package com.lifegrid.app.alarm;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

import com.lifegrid.app.R;

public class AlarmSoundPlayer {
    private static final String TAG = "LifeGridAlarmSound";

    private static MediaPlayer mediaPlayer;
    private static Vibrator vibrator;
    private static AudioManager audioManager;
    private static AudioFocusRequest focusRequest;
    private static boolean isRinging = false;

    public static int resolveSoundResId(String soundName) {
        if (soundName == null) return R.raw.gentle_chime;
        switch (soundName) {
            case "digital_beep":
                return R.raw.digital_beep;
            case "bell_chime":
                return R.raw.bell_chime;
            case "marimba":
                return R.raw.marimba;
            case "gentle_chime":
            default:
                return R.raw.gentle_chime;
        }
    }

    public static synchronized void startAlarm(Context context, String soundName, boolean vibrate) {
        stopAll();
        Context appCtx = context.getApplicationContext();
        audioManager = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        requestAudioFocus(attrs);

        try {
            int resId = resolveSoundResId(soundName);
            Uri uri = Uri.parse("android.resource://" + appCtx.getPackageName() + "/" + resId);
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(attrs);
            mediaPlayer.setDataSource(appCtx, uri);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
            isRinging = true;
        } catch (Exception e) {
            Log.w(TAG, "Raw alarm tone failed, falling back to system alarm ringtone", e);
            try {
                Uri fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                if (fallback == null) {
                    fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                }
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setAudioAttributes(attrs);
                mediaPlayer.setDataSource(appCtx, fallback);
                mediaPlayer.setLooping(true);
                mediaPlayer.prepare();
                mediaPlayer.start();
                isRinging = true;
            } catch (Exception ex) {
                Log.e(TAG, "Unable to play alarm audio", ex);
            }
        }

        if (vibrate) {
            startVibration(appCtx);
        }
    }

    public static synchronized void playPreview(Context context, String soundName) {
        stopAll();
        Context appCtx = context.getApplicationContext();
        try {
            int resId = resolveSoundResId(soundName);
            Uri uri = Uri.parse("android.resource://" + appCtx.getPackageName() + "/" + resId);
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(attrs);
            mediaPlayer.setDataSource(appCtx, uri);
            mediaPlayer.setLooping(false);
            mediaPlayer.setOnCompletionListener(mp -> stopAll());
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (Exception e) {
            Log.e(TAG, "Preview playback failed", e);
        }
    }

    private static void startVibration(Context appCtx) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                vibrator = vm != null ? vm.getDefaultVibrator() : null;
            } else {
                vibrator = (Vibrator) appCtx.getSystemService(Context.VIBRATOR_SERVICE);
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = new long[]{0, 600, 400, 600, 600};
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
                } else {
                    vibrator.vibrate(pattern, 0);
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Vibration unavailable", e);
        }
    }

    private static void requestAudioFocus(AudioAttributes attrs) {
        if (audioManager == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                        .setAudioAttributes(attrs)
                        .setOnAudioFocusChangeListener(focusChange -> { /* keep ringing */ })
                        .build();
                audioManager.requestAudioFocus(focusRequest);
            } else {
                audioManager.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            }
        } catch (Exception ignored) {
        }
    }

    private static void abandonAudioFocus() {
        if (audioManager == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
                audioManager.abandonAudioFocusRequest(focusRequest);
                focusRequest = null;
            } else {
                audioManager.abandonAudioFocus(null);
            }
        } catch (Exception ignored) {
        }
    }

    public static synchronized void stopAll() {
        isRinging = false;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
        if (vibrator != null) {
            try {
                vibrator.cancel();
            } catch (Exception ignored) {
            }
            vibrator = null;
        }
        abandonAudioFocus();
    }

    public static synchronized boolean isRinging() {
        return isRinging;
    }
}
