package com.tw.bt.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;


public class StatusReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if(CommonData.getInstance().mCurrentHFP>-1){
            Log.i("RAYANBT","connected");
        }else{
            Log.i("RAYANBT","disconnected");
        }
    }
}
