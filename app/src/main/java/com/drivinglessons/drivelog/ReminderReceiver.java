package com.drivinglessons.drivelog;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

/** Shows the "session in 30 minutes" notification with an alarm ringtone. */
public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL = "sessions_v1";

    @Override
    public void onReceive(Context c, Intent i) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Session reminders",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(sound, new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }

        int id = i.getIntExtra("id", 0);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        Intent open = new Intent(c, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, id, open, flags);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CHANNEL)
                : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(i.getStringExtra("title"))
                .setContentText(i.getStringExtra("text"))
                .setContentIntent(openPi)
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT < 26) {
            b.setSound(sound);
            b.setPriority(Notification.PRIORITY_HIGH);
        }

        String phone = i.getStringExtra("phone");
        if (phone != null && phone.length() > 0) {
            String text = i.getStringExtra("wa");
            Intent wa = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + phone + "?text=" + Uri.encode(text == null ? "" : text)));
            wa.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            b.addAction(0, "WhatsApp student", PendingIntent.getActivity(c, id + 1000003, wa, flags));
        }
        nm.notify(id, b.build());
    }
}
