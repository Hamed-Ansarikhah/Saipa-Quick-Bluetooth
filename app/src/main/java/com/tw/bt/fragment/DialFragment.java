package com.tw.bt.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.R;
import com.tw.bt.utils.LogUtil;

import java.util.Locale;

public class DialFragment extends BaseBTFragment implements OnClickListener, View.OnLongClickListener{

    public static final String TAG = "DialFragment";

    private View v;

    private ImageView iv_call;
    private ImageView iv_hung;
    private ImageView iv_voice;
    private ImageView iv_mute;

    private TextView tv_call_number;
    private TextView tv_call_time;
    private ImageView iv_delete;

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

    private boolean btSpeech = false;

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        v = inflater.inflate(R.layout.fragment_dial,container,false);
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
        iv_voice = (ImageView) v.findViewById(R.id.iv_voice);
        iv_mute = (ImageView) v.findViewById(R.id.iv_mute);
        tv_call_number = (TextView) v.findViewById(R.id.tv_call_number);
        iv_delete = (ImageView) v.findViewById(R.id.iv_delete);
        tv_call_time = (TextView) v.findViewById(R.id.tv_call_time);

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

        initListener();
    }

    private void initListener(){
        iv_call.setOnClickListener(this);
        iv_hung.setOnClickListener(this);
        iv_voice.setOnClickListener(this);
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
            tv_call_time.setVisibility(View.INVISIBLE);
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
            case R.id.iv_voice:{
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
            iv_delete.setVisibility(View.INVISIBLE);
        }else{
            tv_call_time.setVisibility(View.INVISIBLE);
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
                tv_call_time.setVisibility(View.INVISIBLE);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;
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
                tv_call_time.setVisibility(View.INVISIBLE);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;
                break;
            }
            case CommonData.CALL_STATE_CALLING:{
                if(!TextUtils.isEmpty(commonData.mCallName)){
                    s = commonData.mCallName;
                }else{
                    s = commonData.mCallNumber;
                }
                tv_call_number.setText(s);
                tv_call_time.setVisibility(View.INVISIBLE);
                iv_delete.setVisibility(View.VISIBLE);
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
                s += "...";
                tv_call_number.setText(s);
                tv_call_time.setVisibility(View.INVISIBLE);
                iv_delete.setVisibility(View.VISIBLE);
                btSpeech = false;
                break;
            }

        }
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
}
