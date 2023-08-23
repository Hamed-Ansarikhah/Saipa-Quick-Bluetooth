package com.tw.bt.voice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

public class AIOSReceiveManager{

    private static final String TAG = "AIOSReceiveManager";

    private Context mContext;
    private IAIOSReceive iaiosReceive;

    public AIOSReceiveManager(Context mContext,IAIOSReceive iaiosReceive){
        this.mContext = mContext.getApplicationContext();
        this.iaiosReceive = iaiosReceive;
        registerBroadcast();
    }

    private void registerBroadcast() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(AIOSConstants.ReceiveAction.AIOS_BT_STATUS_REQ);
        intentFilter.addAction(AIOSConstants.ReceiveAction.AIOS_INCOMING_ACCEPT);
        intentFilter.addAction(AIOSConstants.ReceiveAction.AIOS_INCOMING_REJECT);
        intentFilter.addAction(AIOSConstants.ReceiveAction.AIOS_OUTGOING_DIAL);
        intentFilter.addAction(AIOSConstants.ReceiveAction.AIOS_SWITCH_VOICE);

        mContext.registerReceiver(aiosReceiver, intentFilter);
        Log.d(TAG,"registerBroadcast: lxw");
    }

    public void unRegister() {
        if (mContext != null) {
            mContext.unregisterReceiver(aiosReceiver);
        }
    }

    private BroadcastReceiver aiosReceiver = new BroadcastReceiver(){
        @Override
        public void onReceive(Context context,Intent intent){
            String action = intent.getAction();
            Log.d(TAG,"lxw:onReceive: "+action);
            if (AIOSConstants.ReceiveAction.AIOS_INCOMING_ACCEPT.equals(action)) { // 接听来电
                if(iaiosReceive != null){
                    iaiosReceive.requestHandleCall(1);
                }
//                twUtil.write(TWAT.REQUEST_CALL, 1);
            } else if (AIOSConstants.ReceiveAction.AIOS_INCOMING_REJECT.equals(action)) { // 拒绝来电
                if(iaiosReceive != null){
                    iaiosReceive.requestHandleCall(2);
                }
//                twUtil.write(TWAT.REQUEST_CALL, 2);
            } else if (AIOSConstants.ReceiveAction.AIOS_OUTGOING_DIAL.equals(action)) { //确认拨打电话
                String number = intent.getStringExtra("number");
                Log.d(TAG,"lxw:onReceive: "+number);
                if(iaiosReceive != null){
                    iaiosReceive.requestCall(number);
                }
//                if (number != null) {
//                    commonData.mCallNumber = number;
//                    twUtil.write(TWAT.REQUEST_CALL, 3, commonData.mCallNumber);
//                }
            } else if (AIOSConstants.ReceiveAction.AIOS_BT_STATUS_REQ.equals(action)) { // AIOS 查询蓝牙连接状态
//                if (commonData.mCurrentHFP == 2) {
//                    AIOSBroadcastHelper.notifyBTConnect(context);
//                } else {
//                    AIOSBroadcastHelper.notifyBTDisconnect(context);
//                }
                if(iaiosReceive != null){
                    iaiosReceive.requestConnectState();
                }
            } else if (AIOSConstants.ReceiveAction.AIOS_SWITCH_VOICE.equals(action)){ //切换声音输出
                if(iaiosReceive != null){
                    iaiosReceive.requestSwitchVoice();
                }
            } else if (AIOSConstants.ReceiveAction.AIOS_MUTE_VOICE.equals(action)){ //静音
                if(iaiosReceive != null){
                    iaiosReceive.requestMuteVoice();
                }
            }
        }
    };

    public interface IAIOSReceive{
        /**
         * 语音请求接听、挂断
         * @param type
         */
        void requestHandleCall(int type);

        /**
         * 语音请求拨号
         * @param number
         */
        void requestCall(String number);

        /**
         * 语音请求连接状态
         */
        void requestConnectState();

        /**
         * 语音请求切换声音输出(手机输出、车机输出)
         */
        void requestSwitchVoice();

        /**
         * 语音请求切换声音输出(手机输出、车机输出)
         */
        void requestMuteVoice();
    }

}
