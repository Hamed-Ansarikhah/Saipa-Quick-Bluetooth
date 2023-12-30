package com.tw.bt.fragment;

import android.app.FragmentManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.utils.BroadcastUtils;
import com.tw.bt.utils.LogUtil;

import java.util.Locale;
import java.util.Map;

public class DialFragment2 extends BaseBTFragment implements OnClickListener, View.OnLongClickListener{

    public static final String TAG = "DialFragment2";

    private View v;

    private ImageView iv_call;
    private ImageView iv_hung;
//    private ImageView iv_voice;
    private ImageView iv_mute;
    private ImageView iv_calling;

    private TextView tv_call_number;
    private TextView tv_call_time;
    private TextView tv_switch_audio_output;
    private ImageView iv_delete;

    boolean OUT_CAR = true ;

    private TextView iv_digit_1;
    private TextView iv_digit_2;
    private TextView iv_digit_3;
    private TextView iv_digit_4;
    private TextView iv_digit_5;
    private TextView iv_digit_6;
    private TextView iv_digit_7;
    private TextView iv_digit_8;
    private TextView iv_digit_9;
    private TextView iv_digit_xing;
    private TextView iv_digit_0;
    private TextView iv_digit_jing;

    private LinearLayout btn_dialer_switch_audio_output;
    private LinearLayout btn_dialer_remove;
    private LinearLayout btn_dialer_dial;
    private LinearLayout btn_dialer_music;
    private LinearLayout btn_dialer_setting;
    private LinearLayout container_dial;


    private boolean btSpeech = false;
    private OnClickListener onClickListener;

    public interface OnClickListener{
        void onClick_DialFragment(int id);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        v = inflater.inflate(R.layout.fragment_dial2,container,false);
        return v;
    }



    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        iv_call = (ImageView) v.findViewById(R.id.iv_call);
        iv_hung = (ImageView) v.findViewById(R.id.iv_hung);
//        iv_voice = (ImageView) v.findViewById(R.id.iv_voice);
        iv_mute = (ImageView) v.findViewById(R.id.iv_mute);
        tv_call_number = (TextView) v.findViewById(R.id.tv_call_number);
        iv_delete = (ImageView) v.findViewById(R.id.iv_delete);
        iv_calling = (ImageView) v.findViewById(R.id.iv_calling);
        tv_call_time = (TextView) v.findViewById(R.id.tv_call_time);
        tv_switch_audio_output = (TextView) v.findViewById(R.id.tv_switch_audio_output);

        iv_digit_1 = (TextView) v.findViewById(R.id.iv_digit_1);
        iv_digit_2 = (TextView) v.findViewById(R.id.iv_digit_2);
        iv_digit_3 = (TextView) v.findViewById(R.id.iv_digit_3);
        iv_digit_4 = (TextView) v.findViewById(R.id.iv_digit_4);
        iv_digit_5 = (TextView) v.findViewById(R.id.iv_digit_5);
        iv_digit_6 = (TextView) v.findViewById(R.id.iv_digit_6);
        iv_digit_7 = (TextView) v.findViewById(R.id.iv_digit_7);
        iv_digit_8 = (TextView) v.findViewById(R.id.iv_digit_8);
        iv_digit_9 = (TextView) v.findViewById(R.id.iv_digit_9);
        iv_digit_xing = (TextView) v.findViewById(R.id.iv_digit_xing);
        iv_digit_0 = (TextView) v.findViewById(R.id.iv_digit_0);
        iv_digit_jing = (TextView) v.findViewById(R.id.iv_digit_jing);


        btn_dialer_switch_audio_output = v.findViewById(R.id.btn_dialer_switch_audio_output);
        btn_dialer_remove =  v.findViewById(R.id.btn_dialer_remove);
        btn_dialer_dial =  v.findViewById(R.id.btn_dialer_dial);
        btn_dialer_music =  v.findViewById(R.id.btn_dialer_music);
        btn_dialer_setting =  v.findViewById(R.id.btn_dialer_setting);
        container_dial =  v.findViewById(R.id.container_dial);

        initListener();
    }

    private void initListener(){
        iv_call.setOnClickListener(this);
        iv_hung.setOnClickListener(this);
//        iv_voice.setOnClickListener(this);
        iv_mute.setOnClickListener(this);
        iv_delete.setOnClickListener(this);
        iv_delete.setOnLongClickListener(this);

        iv_digit_0.setOnClickListener(this);
        iv_digit_1.setOnClickListener(this);
        iv_digit_2.setOnClickListener(this);
        iv_digit_3.setOnClickListener(this);
        iv_digit_4.setOnClickListener(this);
        iv_digit_5.setOnClickListener(this);
        iv_digit_6.setOnClickListener(this);
        iv_digit_7.setOnClickListener(this);
        iv_digit_8.setOnClickListener(this);
        iv_digit_9.setOnClickListener(this);
        iv_digit_xing.setOnClickListener(this);
        iv_digit_jing.setOnClickListener(this);

        btn_dialer_switch_audio_output.setOnClickListener(this);
        btn_dialer_remove.setOnClickListener(this);
        btn_dialer_dial.setOnClickListener(this);
        btn_dialer_music.setOnClickListener(this);
        btn_dialer_setting.setOnClickListener(this);

        iv_digit_0.setOnLongClickListener(this);
    }

    @Override
    public void initData(){
    }

    @Override
    public void onResume(){
        super.onResume();



        if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
            tv_call_number.setText("");
            tv_call_time.setVisibility(View.GONE);
            iv_calling.setVisibility(View.GONE);
            btn_dialer_switch_audio_output.setVisibility(View.INVISIBLE);
            BroadcastUtils.sendStatusBarBroadcast(mContext ,"",0);
            iv_delete.setVisibility(View.VISIBLE);
        }else {
            if(!TextUtils.isEmpty(commonData.mCallName)){
                tv_call_number.setText(commonData.mCallName);
            }else if(!TextUtils.isEmpty(commonData.mCallNumber)){
                tv_call_number.setText(commonData.mCallNumber);
            }
            iv_delete.setVisibility(View.INVISIBLE);
        }
    }


    @Override
    public void onClick(View view){
        switch(view.getId()){
            case R.id.iv_call:{
                if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                    commonData.mCallNumber = tv_call_number.getText().toString();
                    if(!TextUtils.isEmpty(commonData.mCallNumber)){
                        commonData.mCallName = null;
                        mPresenter.callOut(commonData.mCallNumber);
                    }else if((commonData.mHCallNumber != null) && (commonData.mHCallNumber.length() != 0)){
                        tv_call_number.setText(commonData.mHCallNumber);
                    }
                }else if(commonData.mCallState == CommonData.CALL_STATE_INCOMING){
                    mPresenter.recall();
                }
                break;
            }
            case R.id.iv_hung:{
                if(commonData.mCallState == CommonData.CALL_STATE_INCOMING){
                    mPresenter.reject();
                }else{
                    mPresenter.hungUp();
                }
                break;
            }
            case R.id.btn_dialer_switch_audio_output:{

                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_IDLE:{
                        if(!btSpeech){
                            mPresenter.wakeUpVoiceAssist();
                        }else{
                            mPresenter.dismissVoiceAssist();
                        }
                        break;
                    }
                    case CommonData.CALL_STATE_CALLING:{
                        mPresenter.switchVoice();

                        if(OUT_CAR){
                            tv_switch_audio_output.setText(R.string.output_car);
                            OUT_CAR = false ;
                        }else{
                            tv_switch_audio_output.setText(R.string.output_phone);
                            OUT_CAR = true ;
                        }

                        break;
                    }
                    case CommonData.CALL_STATE_DIALING1:
                    case CommonData.CALL_STATE_DIALING2:
                        break;

                    default:
                        break;
                }
                break;
            }
            case R.id.iv_mute:{
                mPresenter.muteVoice();
                break;
            }
            case R.id.iv_delete:{
                String str = tv_call_number.getText().toString();
                if(str.length() > 0){
                    tv_call_number.setText(str.substring(0,str.length() - 1));
                }
                break;
            }
            case R.id.btn_dialer_remove:{

                    tv_call_number.setText("");

                break;
            }
            case R.id.btn_dialer_setting:{
                Log.v("hamed","btn_dialer_setting clicked");
//                ATBluetoothActivity.rbPair.callOnClick();
                onClickListener.onClick_DialFragment(R.id.btn_dialer_setting);
                break;
            }
            case R.id.btn_dialer_music:{
//                ATBluetoothActivity.rbPair.callOnClick();
                onClickListener.onClick_DialFragment(R.id.btn_dialer_music);
                break;
            }
            case R.id.btn_dialer_dial:{
//                ATBluetoothActivity.rbPair.callOnClick();
                onClickListener.onClick_DialFragment(R.id.btn_dialer_dial);
                break;
            }
            case R.id.iv_digit_0:
            case R.id.iv_digit_1:
            case R.id.iv_digit_2:
            case R.id.iv_digit_3:
            case R.id.iv_digit_4:
            case R.id.iv_digit_5:
            case R.id.iv_digit_6:
            case R.id.iv_digit_7:
            case R.id.iv_digit_8:
            case R.id.iv_digit_9:
            case R.id.iv_digit_xing:
            case R.id.iv_digit_jing:{
                char c = view.getTag().toString().charAt(0);
                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_CALLING:
                        mPresenter.callShortNumber(c);
                    case CommonData.CALL_STATE_IDLE:
                        tv_call_number.setText("" + tv_call_number.getText() + c);
                        break;
                }
                break;
            }

        }
    }

    @Override
    public boolean onLongClick(View view){
        switch(view.getId()){
            case R.id.iv_digit_0:{
                char c = '+';
                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_CALLING:
                        mPresenter.callShortNumber(c);
                    case CommonData.CALL_STATE_IDLE:
                        tv_call_number.setText("" + tv_call_number.getText() + c);
                        break;
                }
                break;
            }
            case R.id.iv_delete:{
                if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                    tv_call_number.setText("");
                }
                break;
            }
        }
        return true;
    }

    @Override
    public void onKeyDown(int keyCode,boolean longClick){
        super.onKeyDown(keyCode,longClick);
        try{
            switch(keyCode){
                case 0x18:{// 拨号
                    if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                        commonData.mCallNumber = tv_call_number.getText().toString();
                        if(!TextUtils.isEmpty(commonData.mCallNumber)){
                            commonData.mCallName = null;
                            mPresenter.callOut(commonData.mCallNumber);
                        }
                    }
                    break;
                }
                case 0x30:{
                    char c = '0';
                    if(longClick){
                        c = '+';
                    }
                    switch(commonData.mCallState){
                        case CommonData.CALL_STATE_CALLING:
                            mPresenter.callShortNumber(c);
                        case 0:
                            tv_call_number.setText("" + tv_call_number.getText() + c);
                            break;
                    }
                    break;
                }
                case 0x31:
                case 0x32:
                case 0x33:
                case 0x34:
                case 0x35:
                case 0x36:
                case 0x37:
                case 0x38:
                case 0x39:{
                    char c = (char) keyCode;
                    switch(commonData.mCallState){
                        case CommonData.CALL_STATE_CALLING:
                            mPresenter.callShortNumber(c);
                        case CommonData.CALL_STATE_IDLE:
                            tv_call_number.setText("" + tv_call_number.getText() + c);
                            break;
                    }
                    break;
                }
                case 0x4e:{
                    char c = '*';
                    switch(commonData.mCallState){
                        case CommonData.CALL_STATE_CALLING:
                            mPresenter.callShortNumber(c);
                        case CommonData.CALL_STATE_IDLE:
                            tv_call_number.setText("" + tv_call_number.getText() + c);
                            break;
                    }
                    break;
                }
                case 0x4f:{
                    char c = '#';
                    switch(commonData.mCallState){
                        case CommonData.CALL_STATE_CALLING:
                            mPresenter.callShortNumber(c);
                        case CommonData.CALL_STATE_IDLE:
                            tv_call_number.setText("" + tv_call_number.getText() + c);
                            break;
                    }
                    break;
                }
                case 0x67:{
                    if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                        if(!longClick){
                            String str = tv_call_number.getText().toString();
                            if(str.length() > 0){
                                tv_call_number.setText(str.substring(0,str.length() - 1));
                            }
                        }else{
                            tv_call_number.setText("");
                        }
                    }
                    break;
                }
            }
        }catch(Exception e){
            LogUtil.e(TAG,"handleKey:" + e.getMessage());
        }
    }

    @Override
    public void onCallTime(int callTime){
        super.onCallTime(callTime);
        if(commonData.mCallState == CommonData.CALL_STATE_CALLING){
            int s = commonData.callTime;
            int m = s / 60;
            s %= 60;
            tv_call_time.setText(String.format(Locale.US,"%d:%02d",m,s));
            tv_call_time.setVisibility(View.VISIBLE);
            iv_calling.setVisibility(View.VISIBLE);
            btn_dialer_switch_audio_output.setVisibility(View.VISIBLE);
            BroadcastUtils.sendStatusBarBroadcast(mContext ,"",1);
            iv_delete.setVisibility(View.INVISIBLE);
        }else{
            tv_call_time.setVisibility(View.GONE);
            iv_calling.setVisibility(View.GONE);
            btn_dialer_switch_audio_output.setVisibility(View.INVISIBLE);
            BroadcastUtils.sendStatusBarBroadcast(mContext ,"",0);
            iv_delete.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onCallStateInfo(int callState,String name,String number){
        super.onCallStateInfo(callState,name,number);
        String s = null;
        switch(commonData.mCallState){
            case CommonData.CALL_STATE_IDLE:{
                tv_call_number.setText("");
                tv_call_time.setVisibility(View.GONE);
                iv_calling.setVisibility(View.GONE);
                btn_dialer_switch_audio_output.setVisibility(View.INVISIBLE);
                BroadcastUtils.sendStatusBarBroadcast(mContext ,"",0);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;
                setButtonsEnabled(true);
                break;
            }
            case CommonData.CALL_STATE_INCOMING:{
                if(!TextUtils.isEmpty(commonData.mCallName)){
                    s = commonData.mCallName;
                }else{
                    s = commonData.mCallNumber;
                }
                tv_call_number.setText(s);

                btSpeech = true;
                iv_calling.setImageResource(R.drawable.incoming);
                tv_call_time.setVisibility(View.GONE);
                iv_calling.setVisibility(View.VISIBLE);
                btn_dialer_switch_audio_output.setVisibility(View.VISIBLE);
                BroadcastUtils.sendStatusBarBroadcast(mContext ,"",1);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;
                setButtonsEnabled(false);

                break;
            }
            case CommonData.CALL_STATE_CALLING:{
                if(!TextUtils.isEmpty(commonData.mCallName)){
                    s = commonData.mCallName;
                }else{
                    s = commonData.mCallNumber;
                }
                tv_call_number.setText(s);
                iv_calling.setImageResource(R.drawable.calling);
                tv_call_time.setVisibility(View.GONE);
                iv_calling.setVisibility(View.VISIBLE);
                btn_dialer_switch_audio_output.setVisibility(View.VISIBLE);
                BroadcastUtils.sendStatusBarBroadcast(mContext ,"",1);
                iv_delete.setVisibility(View.VISIBLE);
                setButtonsEnabled(false);

                break;
            }
            case CommonData.CALL_STATE_DIALING1:
            case CommonData.CALL_STATE_DIALING2:{
                commonData.mHCallNumber = commonData.mCallNumber;
                if(!TextUtils.isEmpty(commonData.mCallName)){
                    s = commonData.mCallName;
                }else{
                    s = commonData.mCallNumber;
                }
//                s += "...";
                tv_call_number.setText(s);
                iv_calling.setImageResource(R.drawable.calling);

                tv_call_time.setVisibility(View.GONE);
                iv_calling.setVisibility(View.VISIBLE);
                btn_dialer_switch_audio_output.setVisibility(View.VISIBLE);
                BroadcastUtils.sendStatusBarBroadcast(mContext ,"",1);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;

                setButtonsEnabled(false);

                break;
            }

        }
    }

    private void setButtonsEnabled(boolean enabled) {
        btn_dialer_remove.setEnabled(enabled);
        btn_dialer_dial.setEnabled(enabled);
        btn_dialer_music.setEnabled(enabled);
        btn_dialer_setting.setEnabled(enabled);
    }

    @Override
    public void onCallStateInfo2(int callState,String name,String number){
        super.onCallStateInfo2(callState,name,number);
        switch(callState){
            case CommonData.CALL_STATE_IDLE:{// 当前通话的电话挂断
                if(!TextUtils.isEmpty(name)){
                    tv_call_number.setText(name);
                }else{
                    if(!TextUtils.isEmpty(number)){
                        tv_call_number.setText(number);
                    }else{
                        tv_call_number.setText("");
                    }
                }
                break;
            }
            case CommonData.CALL_STATE_INCOMING:{// 保持中的电话挂断
                if(!TextUtils.isEmpty(commonData.mCallName2)){
                    tv_call_number.setText(commonData.mCallName2);
                }else{
                    if(!TextUtils.isEmpty(commonData.mCallNumber2)){
                        tv_call_number.setText(commonData.mCallNumber2);
                    }else{
                        tv_call_number.setText("");
                    }
                }
                break;
            }
            case CommonData.CALL_STATE_DIALING1:{// 三方来电及号码
                commonData.mCallNumber2 = number;
                commonData.mCallName2 = name;
                break;
            }
            case CommonData.CALL_STATE_CALLING:{// 当前通话号码
                commonData.mCallNumber2 = number;
                commonData.mCallName2 = name;
                if(TextUtils.isEmpty(commonData.mCallName2)){
                    tv_call_number.setText(commonData.mCallName2);
                }else{
                    if(!TextUtils.isEmpty(commonData.mCallNumber2)){
                        tv_call_number.setText(commonData.mCallNumber2);
                    }else{
                        tv_call_number.setText("");
                    }
                }
                break;
            }
        }
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_call_number.setText("");
        }
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        super.onDeviceHFPInfo(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_call_number.setText("");
        }
    }


    public void disableItems(boolean Enable){
        float alpha = 1 ;
        if(!Enable) alpha = 0.5f ;
        if(btn_dialer_remove!=null) {
            btn_dialer_switch_audio_output.setAlpha(alpha);
            btn_dialer_remove.setAlpha(alpha);
            btn_dialer_dial.setAlpha(alpha);
            btn_dialer_music.setAlpha(alpha);
            container_dial.setAlpha(alpha);

            btn_dialer_switch_audio_output.setEnabled(Enable);
            btn_dialer_remove.setEnabled(Enable);
            btn_dialer_dial.setEnabled(Enable);
            btn_dialer_music.setEnabled(Enable);

            disableChildObjects(container_dial,Enable);
        }

    }


    private void disableChildObjects(ViewGroup viewGroup,boolean enable) {

        int count = viewGroup.getChildCount();
        for (int i = 0; i < count; i++) {
            View view = viewGroup.getChildAt(i);
            if (view instanceof ViewGroup)
                disableChildObjects((ViewGroup) view,enable);
            else {
                view.setEnabled(enable);
            }
        }
    }



    /* 显示fragment */
    private void showFragment(String tag, Fragment fragment , androidx.fragment.app.FragmentManager fm){
        if(fragment == null){
            Log.e(TAG,"showFragment: fragment is null !!!");
            return;
        }



        /*添加Fragment*/
        try{
            fm.executePendingTransactions();// 由于fragment的commit是异步的，在查询isAdded之前需要执行一下这个方法
            /* 判断该fragment是否已经被添加过 如果没有被添加 则添加 */
            if(!fragment.isAdded()){
                fm.beginTransaction().add(R.id.main_frame_layout,fragment,tag).commitAllowingStateLoss();
                /* 添加到 fragmentList */
//                addToList(tag,fragment);
            }

        }catch(Exception e){
            Log.e(TAG,"addFragment error:" + e.getMessage());
        }

        /*显示Fragment*/
        fm.executePendingTransactions();
        fm.beginTransaction().show(fragment).commitAllowingStateLoss();



        fragment.setUserVisibleHint(true);
    }

}
