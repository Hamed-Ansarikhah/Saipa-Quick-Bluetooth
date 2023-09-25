package com.tw.bt.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.ATBluetoothService;

import java.util.ArrayList;

public class ClearCashReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            ATBluetoothService.getInstance().clearCash();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
