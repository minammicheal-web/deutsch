package com.mina.deutsch;

import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.Calendar;

/** One daily study reminder. */
public class Reminder extends BroadcastReceiver {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("deutsch", Context.MODE_PRIVATE); }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(c, 1, new Intent(c, Reminder.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if (!prefs(c).getBoolean("remind", false)) return;
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, prefs(c).getInt("hour", 20));
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 0);
        if (t.getTimeInMillis() <= System.currentTimeMillis()) t.add(Calendar.DAY_OF_MONTH, 1);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        boolean ar = "ar".equals(prefs(c).getString("lang", java.util.Locale.getDefault().getLanguage()));
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("study", "Deutsch", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(c, "study");
        } else b = new Notification.Builder(c);
        b.setSmallIcon(c.getApplicationInfo().icon).setContentTitle("Deutsch")
                .setContentText(ar ? "وقت درس الألماني" : "Time for your German lesson")
                .setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        try { nm.notify(1, b.build()); } catch (Exception ignored) { }
        schedule(c);
    }
}
