package com.tw.bt.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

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


}
