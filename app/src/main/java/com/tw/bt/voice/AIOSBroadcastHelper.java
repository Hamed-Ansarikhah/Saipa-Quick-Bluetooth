package com.tw.bt.voice;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.tw.bt.ContactCoordinateHelper;

import java.util.ArrayList;

public class AIOSBroadcastHelper {

    private static final String TAG = "AIOSBroadcastHelper";

    public static void notifyBTConnect(Context context) {
        Log.i("RAYANBTTTTT","cccccccccccccccccccccccccccccc1");
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_BTSTATE_CONNECTED));
    }

    public static void notifyBTDisconnect(Context context) {
        Log.i("RAYANBTTTTT","dddddddddddddddddddddddddddddd1");
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_BTSTATE_DISCONNECTED));
    }

    public static void notifyIncomingRinging(Context context, String name, String number) {
        Intent intent = new Intent(AIOSConstants.SendAction.AIOS_INCOMING_RINGING);
        intent.putExtra("name", name);
        intent.putExtra("number", number);
        context.sendBroadcast(intent);
    }

    public static void notifyIncomingIDLE(Context context) {
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_INCOMING_IDLE));
    }

    public static void notifyInIncomingOffHook(Context context) {
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_INCOMING_OFFHOOK));
    }

    public static void notifyOutgoingOffhook(Context context) {
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_OUTGOING_OFFHOOK));
    }

    public static void notifyOutgoingIdle(Context context) {
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_OUTGOING_IDLE));
    }

    public static void notifyOutgoingRinging(Context context) {
        context.sendBroadcast(new Intent(AIOSConstants.SendAction.AIOS_OUTGOING_RINGING));
    }

    public static void notifyContactsSyncSuccess(Context context, ArrayList<ContactCoordinateHelper> contactInfos) {
        try{
            Log.d(TAG,"notifyContactsSyncSuccess: "+(context == null));
            Intent intent = new Intent(AIOSConstants.SendAction.AIOS_BT_CONTACTS_SYNC_SUCCESS);
            intent.putParcelableArrayListExtra("ContactsSyncSuccess", contactInfos);
            context.sendBroadcast(intent);
        }catch(Exception e){
            Log.e(TAG,"notifyContactsSyncSuccess: " + e.getMessage());
        }
    }

    public static void notifyZipContactsSyncSuccess(Context context, String contactZipInfos) {
        try{
            Log.d(TAG,"notifyZipContactsSyncSuccess: "+(context == null));
            Intent intent = new Intent(AIOSConstants.SendAction.AIOS_BT_CONTACTS_SYNC_SUCCESS);
            intent.putExtra("ContactsZipSyncSuccess", contactZipInfos);
            context.sendBroadcast(intent);
        }catch(Exception e){
            Log.e(TAG,"notifyZipContactsSyncSuccess: " + e.getMessage());
        }
    }
}
