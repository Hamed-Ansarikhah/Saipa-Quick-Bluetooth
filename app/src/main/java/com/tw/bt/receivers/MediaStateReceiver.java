package com.tw.bt.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.tw.bt.ATBluetoothActivity;

public class MediaStateReceiver extends BroadcastReceiver {


    @Override
    public void onReceive(Context context, Intent intent) {


        if (intent.getAction().equals("hosh_afzar.ACTION.MEDIA_STATE")) {
            boolean isPlaying = intent.getBooleanExtra("isPlaying", false);
            String media = intent.getStringExtra("media_type");
            if (media == null) {
                return;
            }

            if(isPlaying && !media.equals("BLUETOOTH")){
                try {
                    ATBluetoothActivity.getInstance().finish();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


        }
    }
}