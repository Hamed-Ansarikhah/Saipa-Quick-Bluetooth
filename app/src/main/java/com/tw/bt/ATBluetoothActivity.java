package com.tw.bt;

import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.PersistableBundle;
import android.telephony.PhoneNumberUtils;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.eckom.xtlibrary.twproject.activity.BaseBTActivity;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.application.BTApplication;
import com.tw.bt.fragment.A2dpFragment;
import com.tw.bt.fragment.CallRecordFragment2;
import com.tw.bt.fragment.ContactFragment2;
import com.tw.bt.fragment.DialFragment2;
import com.tw.bt.fragment.PairFragment;
import com.tw.bt.fragment.PairFragment2;
import com.tw.bt.fragment.SettingFragment;
import com.tw.bt.fragment.SplitFragment;
import com.tw.bt.utils.BroadcastUtils;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ATBluetoothActivity extends BaseBTActivity implements PairFragment2.OnClickListener, DialFragment2.OnClickListener, ContactFragment2.OnClickListener, CallRecordFragment2.OnClickListener {


    private static final String TAG = "ATBluetoothActivity";

    //    THIS RESULTED TO MEMORY LEAK
//    public static ATBluetoothActivity atBluetoothActivity ;
    private static WeakReference<ATBluetoothActivity> atBluetoothActivityWeakReference;

    public CommonData commonData = CommonData.getInstance();
    private ATBluetoothService.ServiceBinder serviceBinder;

    private FragmentManager fm;

    private ImageView rbDial;
    private ImageView rbPair;

    private ImageView iv_home;
    private ImageView rbCallRecord;
    private ImageView rbPhoneBook;
    private ImageView rbA2dp;

    private ImageView rbSetting;
    private ImageView iv_back;

    protected DialFragment2 dialFragment2;
    //    protected CallRecordFragment callRecordFragment;
    protected CallRecordFragment2 callRecordFragment2;
    //    protected ContactFragment phoneBookFragment;
    protected ContactFragment2 phoneBookFragment2;
    protected A2dpFragment a2dpFragment;
    protected PairFragment pairFragment;
    protected PairFragment2 pairFragment2;
    protected SettingFragment settingFragment;
    protected SplitFragment splitFragment;

    private Fragment mCurrentFragment;
    private String lastFragment = null;

    private TextView tv_tip;
    private LinearLayout ll_bottom_item;

    private Map<String, Fragment> fragments = new HashMap<>();
    private List<ImageView> bottomViews = new ArrayList<>();

    private boolean showZoomModeSplit = false;//分屏模式是否采用全屏缩放模式

    public static boolean AUTOCONNECT = true;

    final int PAGE_CONTACTS = 1;
    final int PAGE_MUSIC = 2;
    final int PAGE_SETTINGS = 3;

    boolean CALLFROMOUTSIDE = false;
    int page = -1;

    //tw service hamed
//    private TWTW mTW = null;


    public static ATBluetoothActivity getInstance() {
        return atBluetoothActivityWeakReference != null ? atBluetoothActivityWeakReference.get() : null;
    }

    @Override
    protected int getContentView() {
        return R.layout.activity_main2;
    }

    @Override
    public String initPresenterTag() {
        return TAG;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

//        atBluetoothActivity = this;
        atBluetoothActivityWeakReference = new WeakReference<>(this);


        showZoomModeSplit = getResources().getBoolean(R.bool.show_zoom_mode_split);
        super.onCreate(savedInstanceState);
        initService();
        initFragment(savedInstanceState);
        initView(savedInstanceState);
        resetCurrentViewId(commonData.mCurrentHFP);
        onConnectStateChange(commonData.mCurrentHFP);

        //tw service hamed
//        mTW = TWTW.open();

        if (!commonData.mDeviceName.equals("SAIPA")) {
            mPresenter.setDeviceName("SAIPA");
        }


    }

    private void initFragment(Bundle savedInstanceState) {

        fm = getFragmentManager();

//        if(savedInstanceState != null){
//            dialFragment = (DialFragment) fm.findFragmentByTag(DialFragment.TAG);
//            if(dialFragment == null){
//                dialFragment = new DialFragment();
//            }

        if (savedInstanceState != null) {
            dialFragment2 = (DialFragment2) fm.findFragmentByTag(DialFragment2.TAG);
            if (dialFragment2 == null) {
                dialFragment2 = new DialFragment2();
            }

            callRecordFragment2 = (CallRecordFragment2) fm.findFragmentByTag(CallRecordFragment2.TAG);
            if (callRecordFragment2 == null) {
                callRecordFragment2 = new CallRecordFragment2();
            }

//            phoneBookFragment = (ContactFragment) fm.findFragmentByTag(ContactFragment.TAG);
//            if(phoneBookFragment == null){
//                phoneBookFragment = new ContactFragment();
//            }

            phoneBookFragment2 = (ContactFragment2) fm.findFragmentByTag(ContactFragment2.TAG);
            if (phoneBookFragment2 == null) {
                phoneBookFragment2 = new ContactFragment2();
            }

            a2dpFragment = (A2dpFragment) fm.findFragmentByTag(A2dpFragment.TAG);
            if (a2dpFragment == null) {
                a2dpFragment = new A2dpFragment();
            }

            pairFragment = (PairFragment) fm.findFragmentByTag(PairFragment.TAG);
            if (pairFragment == null) {
                pairFragment = new PairFragment();
            }

            pairFragment2 = (PairFragment2) fm.findFragmentByTag(PairFragment2.TAG);
            if (pairFragment2 == null) {
                pairFragment2 = new PairFragment2();

            }
            settingFragment = (SettingFragment) fm.findFragmentByTag(SettingFragment.TAG);
            if (settingFragment == null) {
                settingFragment = new SettingFragment();
            }

            splitFragment = (SplitFragment) fm.findFragmentByTag(SplitFragment.TAG);
            if (splitFragment == null) {
                splitFragment = new SplitFragment();
            }
        } else {

//            if(dialFragment == null){
//                dialFragment = new DialFragment();
//            }
            if (dialFragment2 == null) {
                dialFragment2 = new DialFragment2();
            }
            if (callRecordFragment2 == null) {
                callRecordFragment2 = new CallRecordFragment2();
            }
//            if(phoneBookFragment == null){
//                phoneBookFragment = new ContactFragment();
//            }
            if (phoneBookFragment2 == null) {
                phoneBookFragment2 = new ContactFragment2();
            }
            if (a2dpFragment == null) {
                a2dpFragment = new A2dpFragment();
            }
            if (pairFragment == null) {
                pairFragment = new PairFragment();
            }
            if (pairFragment2 == null) {
                pairFragment2 = new PairFragment2();

            }
            if (settingFragment == null) {
                settingFragment = new SettingFragment();
            }
            if (splitFragment == null) {
                splitFragment = new SplitFragment();
            }
        }
        pairFragment2.setOnClickListener(this);
        dialFragment2.setOnClickListener(this);
        phoneBookFragment2.setOnClickListener(this);
        callRecordFragment2.setOnClickListener(this);

//        addToList(DialFragment.TAG,dialFragment);
        addToList(DialFragment2.TAG, dialFragment2);
        addToList(CallRecordFragment2.TAG, callRecordFragment2);
//        addToList(ContactFragment.TAG,phoneBookFragment);
        addToList(ContactFragment2.TAG, phoneBookFragment2);
        addToList(A2dpFragment.TAG, a2dpFragment);
        addToList(PairFragment.TAG, pairFragment);
        addToList(SettingFragment.TAG, settingFragment);
        addToList(SplitFragment.TAG, splitFragment);


        getExtras();
//        JumpToFragment();
    }

    private void getExtras() {
        Intent intent = getIntent();

        try {
            page = intent.getIntExtra("page", -1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void JumpToFragment() {
        CALLFROMOUTSIDE = false;


        switch (page) {
            case PAGE_CONTACTS:
                CALLFROMOUTSIDE = true;
                showFragment(phoneBookFragment2.TAG, phoneBookFragment2, "title_bt_phonebook");
                break;
            case PAGE_MUSIC:
                CALLFROMOUTSIDE = true;
                showFragment(a2dpFragment.TAG, a2dpFragment, "title_bt_music");
                break;
            case PAGE_SETTINGS:
                CALLFROMOUTSIDE = true;
                showFragment(settingFragment.TAG, settingFragment, null);
                break;
            default:
                showFragment(DialFragment2.TAG, dialFragment2, "title_bt_handsfree");
                break;
        }

    }

    private void initView(Bundle savedInstanceState) {
        super.initView();

        tv_tip = (TextView) findViewById(R.id.tv_tip);
        ll_bottom_item = (LinearLayout) findViewById(R.id.ll_bottom_item);

        iv_home = (ImageView) findViewById(R.id.iv_home);
        rbDial = (ImageView) findViewById(R.id.ib_dial);
        rbCallRecord = (ImageView) findViewById(R.id.ib_call_records);
        rbPhoneBook = (ImageView) findViewById(R.id.ib_phone_book);
        rbA2dp = (ImageView) findViewById(R.id.ib_a2dp);
        rbPair = (ImageView) findViewById(R.id.ib_pair);
        rbSetting = (ImageView) findViewById(R.id.ib_setting);
        iv_back = (ImageView) findViewById(R.id.iv_back);

        bottomViews.clear();
        bottomViews.add(rbDial);
        bottomViews.add(rbCallRecord);
        bottomViews.add(rbPhoneBook);
        bottomViews.add(rbA2dp);
        bottomViews.add(rbPair);
        bottomViews.add(rbSetting);

        initBottomViewListener();
    }

    private void addToList(String tag, Fragment fragment) {
        if (fragment != null && !fragments.containsKey(tag)) {
            if (TextUtils.isEmpty(tag)) {
                return;
            }
            fragments.put(tag, fragment);
        }
    }

    private void initBottomViewListener() {
        for (int i = 0; i < bottomViews.size(); i++) {
            bottomViews.get(i).setOnClickListener(bottomViewClickListener);
        }

        iv_home.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(Intent.ACTION_MAIN);
                it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                it.addCategory(Intent.CATEGORY_HOME);
                startActivity(it);
            }
        });

        iv_back.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private OnClickListener bottomViewClickListener = new OnClickListener() {
        @Override
        public void onClick(View view) {
            commonData.currentViewId = view.getId();
            switch (commonData.currentViewId) {
                case R.id.ib_dial:
//                    if(dialFragment == null){
//                        dialFragment = new DialFragment();
//                    }
                    if (dialFragment2 == null) {
                        dialFragment2 = new DialFragment2();
                    }
                    showFragment(DialFragment2.TAG, dialFragment2, "title_bt_handsfree");

                    break;
                case R.id.ib_call_records:
                    if (callRecordFragment2 == null) {
                        callRecordFragment2 = new CallRecordFragment2();
                    }
                    showFragment(CallRecordFragment2.TAG, callRecordFragment2, "title_bt_phonebook");
                    break;
                case R.id.ib_phone_book:
//                    if(phoneBookFragment == null){
//                        phoneBookFragment = new ContactFragment();
//                    }
//                    showFragment(ContactFragment.TAG,phoneBookFragment);
                    if (phoneBookFragment2 == null) {
                        phoneBookFragment2 = new ContactFragment2();
                    }
                    showFragment(ContactFragment2.TAG, phoneBookFragment2, "title_bt_phonebook");
                    break;
                case R.id.ib_a2dp:
                    if (a2dpFragment == null) {
                        a2dpFragment = new A2dpFragment();
                    }
                    showFragment(A2dpFragment.TAG, a2dpFragment, "title_bt_music");
                    break;
                case R.id.ib_pair:
//                    if(pairFragment == null){
//                        pairFragment = new PairFragment();
//                    }
//                    showFragment(PairFragment.TAG,pairFragment);

                    if (pairFragment2 == null) {
                        pairFragment2 = new PairFragment2();
                    }
                    showFragment(PairFragment2.TAG, pairFragment2, null);


                    break;
                case R.id.ib_setting:
                    if (settingFragment == null) {
                        settingFragment = new SettingFragment();
                    }
                    showFragment(SettingFragment.TAG, settingFragment, null);
                    break;
                default:
                    break;

            }
            changeBottomViewState();
        }
    };

    @Override
    protected void loadData() {
        super.loadData();
        mPresenter.getContact();
    }

    @Override
    protected void setListener() {
        super.setListener();
    }

    @Override
    protected void onResume() {
        super.onResume();

        getExtras();

        mPresenter.onResume(TAG);
        mPresenter.getConnectState();


//            ll_bottom_item.setVisibility(View.VISIBLE);
        if (mCurrentFragment == null) {
//                mCurrentFragment = dialFragment;//hamed
            mCurrentFragment = dialFragment2;//hamed
        }


        showFragment(((BaseBTFragment) mCurrentFragment).fragmentTag, mCurrentFragment, null);


        changeBottomViewState();

        if (serviceBinder != null) {
            serviceBinder.onFragmentChange(commonData.currentViewId == R.id.ib_dial);
        }

        Intent it = getIntent();
        if (it != null) {
            if (Intent.ACTION_CALL.equals(it.getAction())) {
                String number = PhoneNumberUtils.getNumberFromIntent(it, this);
                if ((number != null) && (number.length() > 0)) {
                    if (!number.equals(commonData.mCallNumber)) {
                        commonData.mCallNumber = null;
                    }
                    commonData.mCallNumber = number;
                    getPresenter().callOut(commonData.mCallNumber);
                    if (!isSplitMode()) {
                        showFragmentById(R.id.ib_dial);
                    }
                    changeBottomViewState();
                }
            }
            setIntent(null);
        }
        onConnectStateChange(commonData.mCurrentHFP);

        JumpToFragment();
    }


    @Override
    public void notifyPhoneInfo(int mSignal, int mPower) {
        super.notifyPhoneInfo(mSignal, mPower);

        Log.i("notifyPhoneInfo", "notifyPhoneInfo");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        setIntent(intent);
    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {
        for (Map.Entry<String, Fragment> entry : fragments.entrySet()) {
            fm.beginTransaction().hide(entry.getValue()).commitAllowingStateLoss();
        }
//        if(dialFragment != null){
//            fm.putFragment(outState,DialFragment.TAG,dialFragment);
//        }
        if (dialFragment2 != null) {
            fm.putFragment(outState, DialFragment2.TAG, dialFragment2);
        } else if (callRecordFragment2 != null) {
            fm.putFragment(outState, CallRecordFragment2.TAG, callRecordFragment2);
        }
//        else if(phoneBookFragment != null){
//            fm.putFragment(outState,ContactFragment.TAG,phoneBookFragment);
//        }
        else if (phoneBookFragment2 != null) {
            fm.putFragment(outState, ContactFragment2.TAG, phoneBookFragment2);
        } else if (a2dpFragment != null) {
            fm.putFragment(outState, A2dpFragment.TAG, a2dpFragment);
        } else if (pairFragment != null) {
            fm.putFragment(outState, PairFragment.TAG, pairFragment);
        } else if (pairFragment2 != null) {
            fm.putFragment(outState, PairFragment.TAG, pairFragment2);
        } else if (settingFragment != null) {
            fm.putFragment(outState, SettingFragment.TAG, settingFragment);
        } else if (splitFragment != null) {
            fm.putFragment(outState, SplitFragment.TAG, splitFragment);
        }
        outState.putParcelable("android:fragments", null);

        super.onSaveInstanceState(outState, outPersistentState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        mPresenter.onPause(TAG);

        if (serviceBinder != null) {
            serviceBinder.onFragmentChange(false);
        }
        tv_tip.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        Release  weak instance of activity for garbage collection
        atBluetoothActivityWeakReference = null;

        if (serviceBinder != null) {
            serviceBinder.onActivityDestroy();
        }
        unbindService(serviceConnection);
        commonData.currentViewId = R.id.ib_dial;

    }

    @Override
    public void onDeviceHFPInfo(int connectState) {
        super.onDeviceHFPInfo(connectState);
        resetCurrentViewId(connectState);
        onConnectStateChange(commonData.mCurrentHFP);
    }


    @Override
    public void onDeviceHFP(int connectState) {
        super.onDeviceHFP(connectState);
        resetCurrentViewId(connectState);
        onConnectStateChange(commonData.mCurrentHFP);
    }

    @Override
    public void onCallStateInfo(int callState, String name, String number) {
        switch (callState) {
            case CommonData.CALL_STATE_IDLE: {
                if (lastFragment != null) {
                    if (lastFragment.equals("title_bt_phonebook")) {
                        showFragment(ContactFragment2.TAG, phoneBookFragment2, "title_bt_phonebook");
                        lastFragment = null;
                    } else if (lastFragment.equals("title_bt_music")) {
                        showFragment(A2dpFragment.TAG, a2dpFragment, "title_bt_music");
                        lastFragment = null;
                    } else if (lastFragment.equals("title_bt_pair")) {
                        showFragment(PairFragment2.TAG, pairFragment2, null);
                        lastFragment = null;
                    }
                }

                if (!isSplitMode()) {
                    showFragmentById(commonData.prevViewId);// 切换到通话前的界面
                }
                break;
            }
            case CommonData.CALL_STATE_CALLING:
            case CommonData.CALL_STATE_DIALING1:
            case CommonData.CALL_STATE_DIALING2: {

                if (!isSplitMode()) {

                    if (mCurrentFragment == phoneBookFragment2) {
                        lastFragment = "title_bt_phonebook";
                    } else if (mCurrentFragment == a2dpFragment) {
                        lastFragment = "title_bt_music";
                    } else if (mCurrentFragment == pairFragment2) {
                        lastFragment = "title_bt_pair";
                    }

                    showFragmentById(R.id.ib_dial);

                }
                break;
            }
        }
    }

    private void initService() {
        startService(new Intent(this, ATBluetoothService.class));
        Intent intent = new Intent(this, ATBluetoothService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    ServiceConnection serviceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            serviceBinder = ((ATBluetoothService.ServiceBinder) service);
            serviceBinder.onFragmentChange(commonData.currentViewId == R.id.ib_dial);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    /* 显示fragment */
    private void showFragment(String tag, Fragment fragment, String title) {


        if (title != null) {
            BroadcastUtils.sendStatusBarBroadcast(this, title, -1);
        }

        if (fragment == null) {
            Log.e(TAG, "showFragment: fragment is null !!!");
            return;
        }

        /* 先隐藏其他fragment */
        for (Map.Entry<String, Fragment> entry : fragments.entrySet()) {
            Fragment fragmentTemp = entry.getValue();
            if (fragmentTemp != fragment) {
                fragmentTemp.setUserVisibleHint(false);
                fm.beginTransaction().hide(fragmentTemp).commitAllowingStateLoss();
            }
        }

        /*添加Fragment*/
        try {
            fm.executePendingTransactions();// 由于fragment的commit是异步的，在查询isAdded之前需要执行一下这个方法
            /* 判断该fragment是否已经被添加过 如果没有被添加 则添加 */
            if (!fragment.isAdded()) {
                fm.beginTransaction().add(R.id.main_frame_layout, fragment, tag).commitAllowingStateLoss();
                /* 添加到 fragmentList */
                addToList(tag, fragment);
            }

        } catch (Exception e) {
            Log.e(TAG, "addFragment error:" + e.getMessage());
        }

        /*显示Fragment*/
        fm.executePendingTransactions();
        fm.beginTransaction().show(fragment).commitAllowingStateLoss();

        if (!isNormalModeSplit()) {
            mCurrentFragment = fragment;
            if (serviceBinder != null) {
                serviceBinder.onFragmentChange(commonData.currentViewId == R.id.ib_dial);
            }
        }

        fragment.setUserVisibleHint(true);
    }

    /*根据ID显示对应的Fragment*/
    public void showFragmentById(int id) {
        if (id == -1) {
            return;
        }

        try {
            findViewById(id).callOnClick();
        } catch (Exception e) {
            Log.e(TAG, "showFragmentById: " + e.getMessage());
        }
    }

    @Override
    public void onClick_pairFragment(int id) {
        switch (id) {
            case 0:
                onConnectStateChange(commonData.mCurrentHFP);
                break;
            case R.id.iv_closebt:
                showFragmentById(R.id.ib_dial);
                break;
        }

    }

    @Override
    public void onClick_DialFragment(int id) {
        switch (id) {
            case R.id.btn_dialer_setting:
                showFragmentById(R.id.ib_pair);


//                int b = 5/0 ;

                //tw service hamed
//                Toast.makeText(this, "btn_dialer_setting Clicked", Toast.LENGTH_SHORT).show();

//                mTW.sendHandler("ReverseActivity", 0x0304,1);
//                mTW.sendHandler("TWService", 0x9f1c,1);
//                mTW.write(0x0201, 1,0x3b);


//                InteractionController.sendKey(KeyEvent.KEYCODE_DPAD_DOWN, 0);
//                mTW.write(0x9f1c, 0);

//                mTW.ssWrite(0x9f1c,1);
//                mTW.ssWrite(0xFF00,0);
//                mTW.ssWrite(0x0304,1);
//                mTW.ssWrite(0x9f1c,1);
//                mTW.ssWrite(0xFF00,0);
//                mTW.ssWrite(0xFF00,1);
//                mTW.ssWrite(0x9f1c,1);

//                mTW.write(0x0304,1);
//                mTW.write(0x9e14,1);
//                mTW.write(0xff00,1);
//                mTW.write(0xff0f,1);
//                mTW.write(0x9f1c,1);
//                mTW.write(0x0304,1);
//                mTW.write(0xff0d,1);
//                mTW.write(0xFF00,1);
//                mTW.write(0x9f1c,1);
//                mTW.write(0xFF00,1);
//                mTW.write(0xFF00,1);
//                mTW.write(0x9f1c,1);
//

//                mTW.write(0x9e10, 1);
//                mHandler.removeMessages(BV_HIDE);
//                mHandler.sendEmptyMessageDelayed(BV_HIDE, 3000);

                break;
            case R.id.btn_dialer_music:
                showFragmentById(R.id.ib_a2dp);
                break;

            case R.id.btn_dialer_dial:
                showFragmentById(R.id.ib_phone_book);
                if (phoneBookFragment2 != null) {
                    phoneBookFragment2.resetState();
                }
                break;
        }
    }

    @Override
    public void onClick_contactFragment(int id) {
        switch (id) {
            case R.id.iv_back_pb:
                onBackPressed();
//                showFragmentById(R.id.ib_dial);
//                showFragmentById(R.id.ib_call_records);
                break;
            case R.id.container_call_record:
                showFragmentById(R.id.ib_call_records);
//                showFragmentById(R.id.ib_call_records);
                break;
        }
    }

    @Override
    public void onClick_callrecordFragment(int id) {
        switch (id) {
            case R.id.container_phone_book1:
                showFragmentById(R.id.ib_phone_book);
//                showFragmentById(R.id.ib_call_records);
                break;
        }
    }


    public interface OnConnectStateChange {
        void onStateChange(boolean connected);
    }

    /*连接/断开连接，改变底部按钮可点击状态*/
    public void onConnectStateChange(int connectState) {
        if (connectState >= CommonData.CONNECT_STATE_CONNECT) {
            rbDial.setEnabled(true);
            rbCallRecord.setEnabled(true);
            rbPhoneBook.setEnabled(true);
            rbA2dp.setEnabled(true);
            if (pairFragment2 != null) pairFragment2.onStateChange(true);

        } else {
            rbDial.setEnabled(false);
            rbCallRecord.setEnabled(false);
            rbPhoneBook.setEnabled(false);
            rbA2dp.setEnabled(false);
            showFragmentById(R.id.ib_dial);
            if (pairFragment2 != null) pairFragment2.onStateChange(false);
        }
        changeBottomViewState();

        //蓝牙断开连接或者未连接上，则显示配对界面
        if (!isSplitMode() && connectState < CommonData.CONNECT_STATE_CONNECT) {//hamed
//            showFragmentById(R.id.ib_pair);
            if (dialFragment2 != null) dialFragment2.disableItems(false);
            BTApplication.isBluetoothConnected = false;
//            Toast.makeText(this, "hide items", Toast.LENGTH_SHORT).show();
        } else {
            if (dialFragment2 != null) dialFragment2.disableItems(true);
            BTApplication.isBluetoothConnected = true;

//            Toast.makeText(this, "show items", Toast.LENGTH_SHORT).show();
        }
    }

    /*改变底部按钮选中状态*/
    public void changeBottomViewState() {
        for (int i = 0; i < bottomViews.size(); i++) {
            if (bottomViews.get(i).getId() == commonData.currentViewId) {
                bottomViews.get(i).getBackground().setLevel(1);
            } else {
                bottomViews.get(i).getBackground().setLevel(0);
            }
        }
    }

    public void showTip(String tip) {
        tv_tip.setVisibility(View.VISIBLE);
        tv_tip.setText(tip);
    }

    public void hideTipDelay(int delayTime) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                tv_tip.setVisibility(View.GONE);
            }
        }, delayTime);
    }

    public void hideTip() {
        tv_tip.setVisibility(View.GONE);
    }

    private void resetCurrentViewId(int connectState) {
        if (connectState < CommonData.CONNECT_STATE_CONNECT) {
            if (commonData.currentViewId == -1) {
                commonData.currentViewId = R.id.ib_pair;
            }
        } else {
            if (commonData.currentViewId == -1) {
                commonData.currentViewId = R.id.ib_dial;
            }
        }
    }

    /**
     * 是否处于分屏模式
     *
     * @return true or false
     */
    public boolean isSplitMode() {
        return commonData.isSplit;
    }

    /**
     * 是否处于缩放模式的分屏模式（全屏Activity缩小到分屏区域显示）
     *
     * @return true or false
     */
    public boolean isZoomModeSplit() {
        return commonData.isSplit && showZoomModeSplit;
    }

    /**
     * 常规分屏模式（只显示部分内容）
     *
     * @return
     */
    public boolean isNormalModeSplit() {
        return commonData.isSplit && !showZoomModeSplit;
    }

    /**
     * @param iconRes  Dialog icon
     * @param title    Dialog title
     * @param content1 Dialog content1
     * @param content2 Dialog content2
     * @param type     Dialog type:    0:拨打通话记录的号码     1：拨打联系人中的号码     2：下载手机联系人    3：下载SIM联系人
     */
    public void showDialog(int iconRes, String title, String content1, final String content2, final int type) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_bt_download_contacts);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));


//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        LayoutInflater inflater = this.getLayoutInflater();
//        View dialogView = inflater.inflate(R.layout.dialog_bt_download_contacts, null);
//        Button btnYes = dialogView.findViewById(R.id.btn_dlcontact_yess);
//        Button btnNo = dialogView.findViewById(R.id.btn_dlcontact_no);
//        TextView txtMessage = dialogView.findViewById(R.id.txt_dlcontact_message);
//        TextView txtTitle = dialogView.findViewById(R.id.txt_dlcontact_title);

        Button btnYes = dialog.findViewById(R.id.btn_dlcontact_yess);
        Button btnNo = dialog.findViewById(R.id.btn_dlcontact_no);
        TextView txtMessage = dialog.findViewById(R.id.txt_dlcontact_message);
        TextView txtTitle = dialog.findViewById(R.id.txt_dlcontact_title);

        txtMessage.setText(content1);
        txtTitle.setText(title);

        btnYes.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (type) {
                    case 0:
                    case 1: {
                        mPresenter.callOut(content2);
                        break;
                    }
                    case 2: {
                        mPresenter.downLoadContactFromPhone();
                        break;
                    }
                    case 3: {
                        mPresenter.downLoadContactFromSim();
                        break;
                    }
                }

                dialog.dismiss();
            }
        });

        btnNo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });


//        builder.setIcon(R.drawable.ic_dialog_call);
//        builder.setTitle(title);
//        builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
//            public void onClick(DialogInterface dialog,int whichButton){
//                switch(type){
//                    case 0:
//                    case 1:{
//                        mPresenter.callOut(content2);
//                        break;
//                    }
//                    case 2:{
//                        mPresenter.downLoadContactFromPhone();
//                        break;
//                    }case 3:{
//                        mPresenter.downLoadContactFromSim();
//                        break;
//                    }
//                }
//            }
//        });

//        builder.setNeutralNeutralButton(content1,new DialogInterface.OnClickListener(){
//            public void onClick(DialogInterface dialog,int whichButton){
//                mPresenter.connectDeviceSPP2(content2);
//            }
//        });
//        builder.setNegativeButton(R.string.alert_dialog_cancel,new DialogInterface.OnClickListener(){
//            @Override
//            public void onClick(DialogInterface dialogInterface,int i){
//
//            }
//        });
//        builder.setView(dialogView);
//        builder.show();

        dialog.setCancelable(true);
        dialog.show();
    }

    public void callOut(final String content2) {
        mPresenter.callOut(content2);
    }

    @Override
    public void onBtNameInfo(String btName) {
        super.onBtNameInfo(btName);

        commonData.mDeviceName = btName;
//        Toast.makeText(this, btName, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        hideKeyboard();
        if (CALLFROMOUTSIDE || mCurrentFragment == dialFragment2) {
            super.onBackPressed();
        } else {
            showFragment(DialFragment2.TAG, dialFragment2, "title_bt_handsfree");
        }

    }

    public void hideKeyboard() {
        if (getCurrentFocus() != null) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }


}
