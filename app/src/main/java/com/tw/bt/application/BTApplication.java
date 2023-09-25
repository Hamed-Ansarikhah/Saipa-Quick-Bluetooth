package com.tw.bt.application;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

public class BTApplication extends Application {


    public static boolean isBluetoothConnected = false ;
    @Override
    public void onCreate() {
        super.onCreate();
        // startService(new Intent(this, ATBluetoothService.class));
    }

}
