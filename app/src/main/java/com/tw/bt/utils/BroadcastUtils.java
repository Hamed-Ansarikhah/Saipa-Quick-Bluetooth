package com.tw.bt.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BroadcastUtils {

    public static void sendStatusBarBroadcast(Context ctx , String title , int calling){
        final Intent intent=new Intent();
        intent.setAction("com.android.statusstate");
        intent.putExtra("statusbar_title",title);
        intent.putExtra("statusbar_btcalling",calling);
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        intent.setComponent(
                new ComponentName("com.rayan.rayanquickbase3","com.rayan.rayanquickbase3.receivers.StatusBarConfigReceiver"));
        ctx.sendBroadcast(intent);
    }

    public static void sendMediaStateBroadcast(Context ctx, boolean isPlaying) {
        if (ctx == null)
            return;
        Intent mIntent = new Intent("hosh_afzar.ACTION.MEDIA_STATE");
        mIntent.putExtra("isPlaying", isPlaying);
        mIntent.putExtra("media_type", "BLUETOOTH");
        ctx.sendBroadcast(mIntent);
    }

    public static void sendConnectionStateBroadcast(Context ctx, boolean connected) {
        if (ctx == null)
            return;
        final Intent intent=new Intent();
        if(connected){
            Log.i("RAYANBT","service 11111111111111111111");
            intent.setAction("com.android.bt.connected");
            intent.setComponent(
                    new ComponentName("com.rayan.rayanquickbase3","com.rayan.rayanquickbase3.receivers.BtReceiverConnected"));
        }else{
            Log.i("RAYANBT","service 00000000000000000000");
            intent.setAction("com.android.bt.disconnected");
            intent.setComponent(
                    new ComponentName("com.rayan.rayanquickbase3","com.rayan.rayanquickbase3.receivers.BtReceiverDisconnected"));
        }
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);


        ctx.sendBroadcast(intent);
    }


}
