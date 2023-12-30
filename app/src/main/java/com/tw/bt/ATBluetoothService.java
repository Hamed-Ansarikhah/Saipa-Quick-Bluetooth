package com.tw.bt;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.bt.model.BTModel;
import com.eckom.xtlibrary.twproject.bt.service.BTMusicService;
import com.eckom.xtlibrary.twproject.bt.service.BTMusicService.IMusicService;
import com.eckom.xtlibrary.twproject.utils.DeviceUtils;
import com.tw.bt.receivers.MediaStateReceiver;
import com.tw.bt.utils.BroadcastUtils;
import com.tw.bt.voice.AIOSBroadcastHelper;
import com.tw.bt.voice.AIOSReceiveManager;
import com.tw.bt.voice.AIOSReceiveManager.IAIOSReceive;
import com.eckom.xtlibrary.twproject.service.BaseBTService;
import com.eckom.xtlibrary.twproject.bt.broadcast.BroadcastManager;
import com.eckom.xtlibrary.twproject.bt.broadcast.BroadcastManager.IBroadcast;
import com.tw.bt.utils.LogUtil;
import com.tw.bt.voice.Utils;
import com.tw.bt.widget.CallingView;
import com.tw.bt.widget.IncomingView;

import java.util.ArrayList;

public class ATBluetoothService extends BaseBTService implements IMusicService, IBroadcast, IAIOSReceive{

    public static final String TAG = "hamedBT";

    public static ATBluetoothService atBluetoothService ;

    private BTMusicService musicService;

    private CallingView callingView;
    private IncomingView incomingView;

    private BroadcastManager broadcastManager;
    private AIOSReceiveManager aiosReceiveManager;

    public boolean dial_ui = false;// 是否处在拨号界面

    MediaStateReceiver mediaStateReceiver ;

    @Override
    public String initDefaultDeviceName(){
        String systemVersion = DeviceUtils.getSystemVersion();
        int deviceID = mPresenter.getDeviceID();
        switch(systemVersion){
            default:{
                return getResources().getString(R.string.default_device_name);
            }
        }
    }


    @Override
    public String initDefaultDevicePin(){
        String systemVersion = DeviceUtils.getSystemVersion();
        int deviceID = mPresenter.getDeviceID();
        switch(systemVersion){
            default:{
                return getResources().getString(R.string.default_device_pin);
            }
        }
    }

    public static ATBluetoothService getInstance(){
        return atBluetoothService ;
    }

    @Override
    public String initPresenterTag(){
        return TAG;
    }

    @Override
    public void onCreate(){
        super.onCreate();

        // 蓝牙音乐数据和控制相关的服务
        musicService = new BTMusicService(this);

        atBluetoothService = this ;

        // 广播发送和接收处理
        broadcastManager = new BroadcastManager(this,this);
        aiosReceiveManager = new AIOSReceiveManager(this,this);
        // 来电、通话悬浮框
        incomingView = new IncomingView(this,mPresenter);
        callingView = new CallingView(this,mPresenter);

        mPresenter.getConnectState();//获取连接状态
        mPresenter.getDeviceInfo();//获取设备名称和密码
        mPresenter.querySource();//获取当前声音源

        mediaStateReceiver = new MediaStateReceiver();
        registerReceiver(mediaStateReceiver,new IntentFilter("hosh_afzar.ACTION.MEDIA_STATE"));

        Log.d(TAG,"onCreate: ");
    }



    @Override
    public IBinder onBind(Intent intent){
        return new ServiceBinder();
    }

    @Override
    public void requestHandleCall(int type){
        switch(type){
            case 1://接听
                mPresenter.answer();
                break;
            case 2://拒接
                mPresenter.reject();
                break;
        }
    }

    @Override
    public void requestCall(String number){
        Log.d(TAG,"requestCall: "+number);
        mPresenter.callOut(number);
    }

    @Override
    public void requestConnectState(){
        if(commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT){
            Log.i("hamedBTTT","Connected");
//            AIOSBroadcastHelper.notifyBTConnect(this);
            BroadcastUtils.sendConnectionStateBroadcast(this,true);
        }else {
            Log.i("hamedBTTT","DisConnected");
//            AIOSBroadcastHelper.notifyBTDisconnect(this);
            BroadcastUtils.sendConnectionStateBroadcast(this,false);

        }
    }

    @Override
    public void requestSwitchVoice(){
        mPresenter.switchVoice();
    }

    @Override
    public void requestMuteVoice(){
        mPresenter.muteVoice();
    }




    public class ServiceBinder extends Binder{

        /**
         * 拨号界面和其他界面切换
         *
         * @param dialFragment 是否在拨号界面
         */
        public void onFragmentChange(boolean dialFragment){
            dial_ui = dialFragment;
            LogUtil.d(TAG,"onFragmentChange:" + dial_ui);
            handleCallFloatView(dialFragment);
        }

        /**
         * 蓝牙Activity被销毁，需要停止蓝牙音乐
         */
        public void onActivityDestroy(){
            if(commonData.mSource == CommonData.BT_MUSIC_SOURCE){
                mPresenter.requestSource(false);
            }
        }
    }

    @Override
    public void onBtNameInfo(String btName){
        super.onBtNameInfo(btName);
    }

    /**
     * 其他apk请求蓝牙音乐源
     *
     * @param request true or false
     */
    @Override
    public void requestSource(boolean request){
        mPresenter.requestSource(request);
    }

    /**
     * 其他apk请求控制蓝牙音乐
     *
     * @param controlId
     */
    @Override
    public void requestControlMusic(int controlId){
        mPresenter.controlMusic(controlId);
    }

    @Override
    public void onSourceChange(int source){

    }

    @Override
    public void onRingState(int state){

    }

    @Override
    public void onVoiceSwitch(int state){
        mPresenter.voiceSwitch(state);
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(connectState == CommonData.CONNECT_STATE_CONNECT){
            musicService.startDataThread();
            musicService.startControlThread();
            if(commonData.mSource == CommonData.BT_MUSIC_SOURCE){
                mPresenter.musicPlayStart();
            }

//            sendStatusBroadcast(1);
//            AIOSBroadcastHelper.notifyBTConnect(this);
            BroadcastUtils.sendConnectionStateBroadcast(this,true);

            Log.i("RAYANBT","11111111111111111111");
        }else{
            musicService.stopData();
            musicService.stopControl();
            commonData.playState = false;

//            sendStatusBroadcast(0);
//            AIOSBroadcastHelper.notifyBTDisconnect(this);
            BroadcastUtils.sendConnectionStateBroadcast(this,false);

            Log.i("RAYANBT","000000000000000000000");

        }
        Log.d(TAG,"onDeviceHFP: "+commonData.mCurrentHFP);
        broadcastManager.notifyIcon(commonData.mCurrentHFP);
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        if(connectState >= CommonData.CONNECT_STATE_CONNECT){
            musicService.startDataThread();
            musicService.startControlThread();
            if(commonData.mSource == CommonData.BT_MUSIC_SOURCE){
                mPresenter.musicPlayStart();
            }
        }else{
            musicService.stopData();
            musicService.stopControl();
            commonData.playState = false;
        }
        broadcastManager.notifyIcon(commonData.mCurrentHFP);
    }

    @Override
    public void onPairInfo(int pairState,String deviceName,String deviceMac){
        Log.i("notifyPhoneInfo","onPairInfo");

        if((commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT) && (commonData.mCurrentMac != null)){
            sendBroadcast(new Intent(BroadcastManager.YZS_SYNC_CONTACTS).putExtra("mac",commonData.mCurrentMac));
        }
    }

    @Override
    public void onCallStateInfo(int callState,String name,String number){
        super.onCallStateInfo(callState,name,number);
        handleCallFloatView(dial_ui);
        switch (commonData.mCallState) {
            case CommonData.CALL_STATE_IDLE:
                if (mCurrentType == 2) {
                    AIOSBroadcastHelper.notifyIncomingIDLE(this);
                } else if (mCurrentType == 1) {
                    AIOSBroadcastHelper.notifyOutgoingIdle(this);
                }
                setDofunIdle();
                break;
            case CommonData.CALL_STATE_INCOMING:
                setDofunIncoming();
                AIOSBroadcastHelper.notifyIncomingRinging(this,commonData.mCallName, commonData.mCallNumber);
                break;
            case CommonData.CALL_STATE_CALLING:
                if (mCurrentType == 2) {
                    AIOSBroadcastHelper.notifyInIncomingOffHook(this);
                } else if (mCurrentType == 1) {
                    AIOSBroadcastHelper.notifyOutgoingOffhook(this);
                }
                break;
            case CommonData.CALL_STATE_DIALING1:
                setDofunOutgoing();
                AIOSBroadcastHelper.notifyOutgoingRinging(this);
                break;
        }
    }

    @Override
    public void onCallStateInfo2(int callState,String callName,String callNumber){
        View v = callingView.getView();
        switch(callState){
            case 3:{// 三方来电及号码
                if(!callingView.isShow){
                    callingView.show();
                }
                v.findViewById(R.id.ll_incalling2).setVisibility(View.VISIBLE);
                v.findViewById(R.id.ll_incalling1).setVisibility(View.GONE);

                if(!TextUtils.isEmpty(callName)){
                    ((TextView) v.findViewById(R.id.tv_call_number3)).setText(callName);
                }else{
                    ((TextView) v.findViewById(R.id.tv_call_number3)).setText(callNumber);
                }
                break;
            }
            case 2:{// 当前通话号码
                if(!TextUtils.isEmpty(callName)){
                    ((TextView) v.findViewById(R.id.tv_call_number3)).setText(callName);
                }else{
                    ((TextView) v.findViewById(R.id.tv_call_number3)).setText(callNumber);
                }
                v.findViewById(R.id.iv_on_in_change3).getBackground().setLevel(1);
                break;
            }
            case 0:// 当前通话的电话挂断
            case 1:// 保持中的电话挂断
                v.findViewById(R.id.ll_incalling1).setVisibility(View.VISIBLE);
                v.findViewById(R.id.ll_incalling2).setVisibility(View.GONE);
                v.findViewById(R.id.iv_on_in_change3).getBackground().setLevel(0);
                break;

            default:
                break;
        }
    }

    @Override
    public void onPhoneBookData(String contactName,String contactNumber){
        super.onPhoneBookData(contactName,contactNumber);
        syncContactToDofun(contactName,contactNumber);
    }

    @Override
    public void notifyPhoneInfo(int mSignal,int mPower){
        super.notifyPhoneInfo(mSignal,mPower);
        broadcastManager.notifyPhoneInfo(mSignal,mPower);
        Log.i("notifyPhoneInfo","notifyPhoneInfo");

    }

    /*------------以下三个实现方法是对蓝牙音乐服务的操作------------*/
    @Override
    public void startMusicDataThread(){
        musicService.startDataThread();
    }

    @Override
    public void startMusicControlThread(){
        musicService.startControlThread();
    }

    @Override
    public void control(String command){
        musicService.control(command);
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
        if(broadcastManager != null){
            broadcastManager.unRegister();
        }
        if(aiosReceiveManager != null){
            aiosReceiveManager.unRegister();
        }
        Log.d(TAG,"onDestroy: ");
        incomingView.hide();
        incomingView = null;
        callingView.hide();
        callingView = null;

        unregisterReceiver(mediaStateReceiver);
    }

    /**
     * 处理通话悬浮框状态
     *
     * @param dialFragment 是否在拨号界面
     */
    private void handleCallFloatView(boolean dialFragment){
        try{
            if(dialFragment){
                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_IDLE:
                        break;
                    case CommonData.CALL_STATE_INCOMING:
                        break;
                    case CommonData.CALL_STATE_CALLING:
                        if(!commonData.multiCall){
                            incomingView.hide();// 拨号界面：来电接通后需要把来电悬浮框隐藏
                        }
                        break;
                    case CommonData.CALL_STATE_DIALING1:
                        break;
                    case CommonData.CALL_STATE_DIALING2:
                        break;
                    default:
                        break;
                }

                if(commonData.multiCall){
                    callingView.show();
                }else{
                    callingView.hide();
                }
            }else{
                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_IDLE:
                        incomingView.hide();
                        callingView.hide();
                        break;
                    case CommonData.CALL_STATE_INCOMING:
                        incomingView.show(true,commonData.mCallName,commonData.mCallNumber);
                        break;
                    case CommonData.CALL_STATE_CALLING:
                        incomingView.hide();
                        callingView.show();
                        break;
                    case CommonData.CALL_STATE_DIALING1:
                    case CommonData.CALL_STATE_DIALING2:
                        callingView.show();
                        break;
                }
            }

            //1.解决通话结束后悬浮框INT不消失问题 2.解决三方通话关acc起来蓝牙未连接时，仍显示三方通话的悬浮框问题
            if(commonData.mCallState == CommonData.CALL_STATE_IDLE || commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
                incomingView.hide();
                callingView.hide();
            }
        }catch(Exception e){
            LogUtil.e(TAG,"handleCallFloatView:" + e.getMessage());
        }

    }

    /*------------------Dofun AIOS------------------*/

    private Handler mCheckContactsSyncFinsh;
    private boolean isSyncContactsNow;
    private int mCurrentType;
    private ArrayList<ContactCoordinateHelper> mContactCoordinateHelpers;


    private void setDofunOutgoing() {
        mCurrentType = 1;
    }

    private void setDofunIncoming() {
        mCurrentType = 2;
    }

    private void setDofunIdle() {
        mCurrentType = 0;
    }

    private void syncContactToDofun(String contactName,String contactNumber){
        isSyncContactsNow = true;
        // 临时保存同步的联系人
        if (mContactCoordinateHelpers == null) {
            mContactCoordinateHelpers = new ArrayList<ContactCoordinateHelper>();
        }
        ContactCoordinateHelper contactCoordinateHelper = new ContactCoordinateHelper(contactName, contactNumber);

        if (!mContactCoordinateHelpers.contains(contactCoordinateHelper)) {
            mContactCoordinateHelpers.add(contactCoordinateHelper);
        }
        // 检查同步是否完成
        if (mCheckContactsSyncFinsh == null){
            mCheckContactsSyncFinsh = new Handler();
            mCheckContactsSyncFinsh.post(new Runnable(){
                @Override
                public void run(){
                    try{
                        if(isSyncContactsNow){
                            isSyncContactsNow = false;
                            if(mCheckContactsSyncFinsh != null){
                                mCheckContactsSyncFinsh.postDelayed(this,1000);
                            }
                        }else{
                            int size = mContactCoordinateHelpers.size();
                            String json = Utils.contactListToJson(mContactCoordinateHelpers);
                            json = Utils.compressString(json);
                            try{//老版本
                                AIOSBroadcastHelper.notifyContactsSyncSuccess(ATBluetoothService.this,mContactCoordinateHelpers);
                            }catch(Exception e){
                                Log.e(TAG,"syncContactToDofun: notifyContactsSyncSuccess:"+e.getMessage());
                            }

                            try{//新版本
                                AIOSBroadcastHelper.notifyZipContactsSyncSuccess(ATBluetoothService.this,json);
                            }catch(Exception e){
                                Log.e(TAG,"syncContactToDofun: notifyZipContactsSyncSuccess:"+e.getMessage());
                            }
                            mContactCoordinateHelpers.clear();
                            mContactCoordinateHelpers = null;
                            if(mCheckContactsSyncFinsh != null){
                                mCheckContactsSyncFinsh.removeCallbacksAndMessages(null);
                                mCheckContactsSyncFinsh = null;
                            }
                        }
                    }catch(Exception e){
                        Log.e(TAG,"syncContactToDofun: "+e.getMessage());
                    }
                }
            });
        }
    }



    public void clearCash(){
        mPresenter.disconnectDevice();

        mPresenter.deleteContact();
        mPresenter.deleteCallRecord();
        mPresenter.deleteCallRecord();


        ArrayList<TWDevice> pairDevices = new ArrayList<>(commonData.pairList);//
        mPresenter.deletePairDevice(pairDevices);
        commonData.pairList.clear();
        commonData.collectDataList.clear();
        commonData.phoneBookList.clear();
        commonData.inCallRecordList.clear();
        commonData.outCallRecordList.clear();
        commonData.missCallRecordList.clear();
    }


}
