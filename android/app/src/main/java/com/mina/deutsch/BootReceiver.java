package com.mina.deutsch;

import android.content.*;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) { Reminder.schedule(c); }
}
