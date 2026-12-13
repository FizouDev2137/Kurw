package com.example.niggerjewwozniaktegonierobilnatanyahubingusmapa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class SMSReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Toast.makeText(context, "SMS received", Toast.LENGTH_LONG);
        Log.d("---- smsreceiver ---", "in smsreceiver");
    }
}
