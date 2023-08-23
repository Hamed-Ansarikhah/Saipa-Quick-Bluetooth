package com.tw.bt.fragment;

import android.os.Bundle;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWContact;
import com.eckom.xtlibrary.twproject.bt.bean.TWRecorder;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.adapter.CallRecordAdapter;
import com.tw.bt.adapter.CallRecordAdapter.OnItemClickListener;
import com.tw.bt.adapter.ContactAdapter;
import com.tw.bt.utils.LogUtil;
import com.tw.bt.widget.DividerItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SplitFragment extends BaseBTFragment implements OnClickListener, OnLongClickListener{

    public static final String TAG = "SplitFragment";

    private View v;

    /*界面*/

    private View ll_dial_split, rl_a2dp_split;
    private RecyclerView rv_call_record_split, rv_contact_split;
    private Map<Integer,Integer> uiViewMap = new HashMap<>();

    /*电话本*/

    private ImageView iv_dial_split;
    private ImageView iv_call_record_split;
    private ImageView iv_contact_split;
    private ImageView iv_a2dp_split;

    private TextView tv_call_number_split;
    private TextView tv_call_time_split;
    private ImageView iv_delete_split;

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

    private ImageView iv_call_split, iv_hung_split;

    /*蓝牙音乐*/

    private ImageView iv_prev_split, iv_pp_split, iv_next_split;
    private TextView tv_artist_split, tv_song_split;

    /*已接来电*/
    private ArrayList<TWRecorder> inCallRecordList = new ArrayList<>();
    /*联系人*/
    private ArrayList<TWContact> allDataList = new ArrayList<>();

    /*通话记录、联系人列表*/
    private CallRecordAdapter callRecordAdapter;
    private ContactAdapter contactAdapter;

    /*是否显示收藏列表和收藏按钮*/
    private boolean showFavorite = false;

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        v = inflater.inflate(R.layout.fragment_split_layout,container,false);
        return v;
    }

    @Override
    public void onResume(){
        super.onResume();
        if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
            tv_call_time_split.setText("");
            tv_call_time_split.setVisibility(View.GONE);
            iv_delete_split.setVisibility(View.VISIBLE);
            setSongArtistText();
        }
    }

    @Override
    public void onPause(){
        super.onPause();
        if(commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START){
            mPresenter.cancelDownloadContact();
            commonData.mDownLoadState = CommonData.DOWNLOAD_TYPE_IDLE;
        }
    }

    @Override
    public void onClick(View view){

    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View view){
        initUIView();
        initBottomView();
        initDailView();
        initListView();
        initA2dpView();

        showUIByViewId(R.id.iv_dial_split);
    }

    @Override
    public void initData(){
        showFavorite = getResources().getBoolean(R.bool.show_favorite_list);
        if(commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT){
            if(commonData.allDataList.isEmpty()){
                mPresenter.getContact();
                mPresenter.getCollectContact();
            }else{
                allDataList = commonData.allDataList;
                contactAdapter.setDataList(allDataList);
                contactAdapter.setShowFavorite(showFavorite);
                contactAdapter.notifyDataSetChanged();
            }
        }
    }

    /*整体UI*/
    private void initUIView(){
        ll_dial_split = v.findViewById(R.id.ll_dial_split);
        rv_call_record_split = (RecyclerView) v.findViewById(R.id.rv_call_record_split);
        rv_contact_split = (RecyclerView) v.findViewById(R.id.rv_contact_split);
        rl_a2dp_split = v.findViewById(R.id.rl_a2dp_split);
    }

    /*底部按钮*/
    private void initBottomView(){
        iv_dial_split = (ImageView) v.findViewById(R.id.iv_dial_split);
        iv_call_record_split = (ImageView) v.findViewById(R.id.iv_call_record_split);
        iv_contact_split = (ImageView) v.findViewById(R.id.iv_contact_split);
        iv_a2dp_split = (ImageView) v.findViewById(R.id.iv_a2dp_split);

        iv_dial_split.setOnClickListener(switchUIListener);
        iv_call_record_split.setOnClickListener(switchUIListener);
        iv_contact_split.setOnClickListener(switchUIListener);
        iv_a2dp_split.setOnClickListener(switchUIListener);

        uiViewMap.clear();
        uiViewMap.put(R.id.iv_dial_split,R.id.ll_dial_split);
        uiViewMap.put(R.id.iv_call_record_split,R.id.rv_call_record_split);
        uiViewMap.put(R.id.iv_contact_split,R.id.rv_contact_split);
        uiViewMap.put(R.id.iv_a2dp_split,R.id.rl_a2dp_split);
    }

    /*拨号界面*/
    private void initDailView(){

        tv_call_number_split = (TextView) v.findViewById(R.id.tv_call_number_split);
        tv_call_time_split = (TextView) v.findViewById(R.id.tv_call_time_split);
        iv_delete_split = (ImageView) v.findViewById(R.id.iv_delete_split);
        iv_call_split = (ImageView) v.findViewById(R.id.iv_call_split);
        iv_hung_split = (ImageView) v.findViewById(R.id.iv_hung_split);

        iv_delete_split.setOnClickListener(dialListener);
        iv_call_split.setOnClickListener(dialListener);
        iv_hung_split.setOnClickListener(dialListener);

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

        iv_digit_0.setOnClickListener(dialListener);
        iv_digit_1.setOnClickListener(dialListener);
        iv_digit_2.setOnClickListener(dialListener);
        iv_digit_3.setOnClickListener(dialListener);
        iv_digit_4.setOnClickListener(dialListener);
        iv_digit_5.setOnClickListener(dialListener);
        iv_digit_6.setOnClickListener(dialListener);
        iv_digit_7.setOnClickListener(dialListener);
        iv_digit_8.setOnClickListener(dialListener);
        iv_digit_9.setOnClickListener(dialListener);
        iv_digit_xing.setOnClickListener(dialListener);
        iv_digit_jing.setOnClickListener(dialListener);

        iv_digit_0.setOnLongClickListener(this);
    }


    private void initListView(){
        /*通话记录*/
        LinearLayoutManager rlCallRecord = new LinearLayoutManager(getActivity());
        rv_call_record_split.setLayoutManager(rlCallRecord);
        rlCallRecord.setOrientation(RecyclerView.VERTICAL);
        callRecordAdapter = new CallRecordAdapter(getActivity(),inCallRecordList);
        rv_call_record_split.setAdapter(callRecordAdapter);
        rv_call_record_split.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider_split, DividerItem.VERTICAL_LIST));
        rv_call_record_split.setItemAnimator(new DefaultItemAnimator());
        callRecordAdapter.setOnItemClickListener(new OnItemClickListener(){
            @Override
            public void onItemClick(int position){
                TWRecorder twRecorder = inCallRecordList.get(position);
                if(twRecorder != null){
                    String dialogTitle = TextUtils.isEmpty(twRecorder.getRecorderName()) ?
                            twRecorder.getRecorderNumber() : twRecorder.getRecorderNumber();
                    ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_call_split,dialogTitle,"",
                            twRecorder.getRecorderNumber(),0);
                }
            }
        });
        rv_call_record_split.setFocusable(false);

        /*电话本*/
        LinearLayoutManager lmContact = new LinearLayoutManager(getActivity());
        rv_contact_split.setLayoutManager(lmContact);
        lmContact.setOrientation(RecyclerView.VERTICAL);
        contactAdapter = new ContactAdapter(getActivity(),allDataList);
        rv_contact_split.setAdapter(contactAdapter);
        rv_contact_split.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider_split, DividerItem.VERTICAL_LIST));
        rv_contact_split.setItemAnimator(new DefaultItemAnimator());
        contactAdapter.setOnItemClickListener(new ContactAdapter.OnItemClickListener(){
            @Override
            public void onItemClick(int position){
                TWContact twContact = contactAdapter.getDataList().get(position);
                String dialogTitle = TextUtils.isEmpty(twContact.getContactName()) ? twContact.getContactNumber() :
                        twContact.getContactName();
                ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_call_split,dialogTitle,"",
                        twContact.getContactNumber(),1);

            }
        });
    }

    /*蓝牙音乐界面*/
    private void initA2dpView(){
        iv_prev_split = (ImageView) v.findViewById(R.id.iv_prev_split);
        iv_pp_split = (ImageView) v.findViewById(R.id.iv_pp_split);
        iv_next_split = (ImageView) v.findViewById(R.id.iv_next_split);

        iv_prev_split.setOnClickListener(a2dpListener);
        iv_pp_split.setOnClickListener(a2dpListener);
        iv_next_split.setOnClickListener(a2dpListener);

        tv_artist_split = (TextView) v.findViewById(R.id.tv_artist_split);
        tv_song_split = (TextView) v.findViewById(R.id.tv_song_split);
    }

    private OnClickListener switchUIListener = new OnClickListener(){
        @Override
        public void onClick(View view){
            showUIByViewId(view.getId());
            switch(view.getId()){
                case R.id.iv_dial_split:
                    break;
                case R.id.iv_call_record_split:
                    break;
                case R.id.iv_collect_list:
                    break;
                case R.id.iv_a2dp_split:{
                    if(commonData.mSource != CommonData.BT_MUSIC_SOURCE){
                        mPresenter.requestSource();
                    }
                    break;
                }
            }
        }
    };

    private OnClickListener dialListener = new OnClickListener(){
        @Override
        public void onClick(View view){
            switch(view.getId()){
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
                            tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
                            break;
                    }
                    break;
                }
                case R.id.iv_delete_split:{
                    String str = tv_call_number_split.getText().toString();
                    if(str.length() > 0){
                        tv_call_number_split.setText(str.substring(0,str.length() - 1));
                    }
                    break;
                }
                case R.id.iv_call_split:{
                    if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                        commonData.mCallNumber = tv_call_number_split.getText().toString();
                        if(!TextUtils.isEmpty(commonData.mCallNumber)){
                            commonData.mCallName = null;
                            mPresenter.callOut(commonData.mCallNumber);
                        }else if((commonData.mHCallNumber != null) && (commonData.mHCallNumber.length() != 0)){
                            tv_call_number_split.setText(commonData.mHCallNumber);
                        }
                    }else if(commonData.mCallState == CommonData.CALL_STATE_INCOMING){
                        mPresenter.recall();
                    }
                    break;
                }
                case R.id.iv_hung_split:{
                    if(commonData.mCallState == CommonData.CALL_STATE_INCOMING){
                        mPresenter.reject();
                    }else{
                        mPresenter.hungUp();
                    }
                    break;
                }
            }
        }
    };

    private OnClickListener a2dpListener = new OnClickListener(){
        @Override
        public void onClick(View view){
            switch(view.getId()){
                case R.id.iv_prev_split:
                    mPresenter.prevMusic();
                    break;
                case R.id.iv_pp_split:
                    mPresenter.playPauseMusic();
                    break;
                case R.id.iv_next_split:
                    mPresenter.nextMusic();
                    break;
            }
        }
    };

    @Override
    public boolean onLongClick(View view){
        switch(view.getId()){
            case R.id.iv_digit_0:{
                char c = '+';
                switch(commonData.mCallState){
                    case CommonData.CALL_STATE_CALLING:
                        mPresenter.callShortNumber(c);
                    case CommonData.CALL_STATE_IDLE:
                        tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
                        break;
                }
                break;
            }
            case R.id.iv_delete:{
                if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                    tv_call_number_split.setText("");
                }
                break;
            }
        }
        return true;
    }

    /*显示UI View*/
    private void showUIByViewId(int viewId){
        try{
            for(Map.Entry<Integer,Integer> entry : uiViewMap.entrySet()){
                int key = entry.getKey();
                int value = entry.getValue();

                v.findViewById(key).getBackground().setLevel(viewId == key ? 1 : 0);
                v.findViewById(value).setVisibility(viewId == key ? View.VISIBLE : View.GONE);
            }
        }catch(Exception e){
            Log.e(TAG,"showUIByViewId: " + e.getMessage());
        }

    }

    public void setSongArtistText(){
        if(!TextUtils.isEmpty(commonData.musicTitle)){
            tv_song_split.setText(commonData.musicTitle);
        }else{
            tv_song_split.setText(R.string.unknown);
        }
        if(!TextUtils.isEmpty(commonData.musicArtist)){
            tv_artist_split.setText(commonData.musicArtist);
        }else{
            tv_artist_split.setText(R.string.unknown);
        }
    }

    @Override
    public void onCallTime(int callTime){
        super.onCallTime(callTime);
        if(commonData.mCallState == CommonData.CALL_STATE_CALLING){
            int s = commonData.callTime;
            int m = s / 60;
            s %= 60;
            tv_call_time_split.setText(String.format(Locale.US,"%d:%02d",m,s));
            tv_call_time_split.setVisibility(View.VISIBLE);
            iv_delete_split.setVisibility(View.GONE);
        }else{
            tv_call_time_split.setVisibility(View.GONE);
            iv_delete_split.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onKeyDown(int keyCode,boolean longClick){
        super.onKeyDown(keyCode,longClick);
        try{
            switch(keyCode){
                case 0x18:{// 拨号
                    if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                        commonData.mCallNumber = tv_call_number_split.getText().toString();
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
                            tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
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
                            tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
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
                            tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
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
                            tv_call_number_split.setText("" + tv_call_number_split.getText() + c);
                            break;
                    }
                    break;
                }
                case 0x67:{
                    if(commonData.mCallState == CommonData.CALL_STATE_IDLE){
                        if(!longClick){
                            String str = tv_call_number_split.getText().toString();
                            if(str.length() > 0){
                                tv_call_number_split.setText(str.substring(0,str.length() - 1));
                            }
                        }else{
                            tv_call_number_split.setText("");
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
    public void onCallStateInfo(int callState,String name,String number){
        super.onCallStateInfo(callState,name,number);
        String s = null;
        switch(commonData.mCallState){
            case CommonData.CALL_STATE_IDLE:{
                tv_call_number_split.setText("");
                tv_call_time_split.setVisibility(View.GONE);
                iv_delete_split.setVisibility(View.VISIBLE);
                break;
            }
            case CommonData.CALL_STATE_INCOMING:
            case CommonData.CALL_STATE_CALLING:{
                if(!TextUtils.isEmpty(commonData.mCallName)){
                    s = commonData.mCallName;
                }else{
                    s = commonData.mCallNumber;
                }
                tv_call_number_split.setText(s);
                tv_call_time_split.setVisibility(View.GONE);
                iv_delete_split.setVisibility(View.VISIBLE);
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
                tv_call_number_split.setText(s);
                tv_call_time_split.setVisibility(View.GONE);
                iv_delete_split.setVisibility(View.VISIBLE);
                break;
            }

        }
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_call_number_split.setText("");

            inCallRecordList.clear();
            callRecordAdapter.notifyDataSetChanged();

            allDataList.clear();
            contactAdapter.notifyDataSetChanged();

            setSongArtistText();
        }
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        super.onDeviceHFPInfo(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_call_number_split.setText("");


            inCallRecordList.clear();
            callRecordAdapter.notifyDataSetChanged();

            allDataList.clear();
            contactAdapter.notifyDataSetChanged();

            setSongArtistText();
        }
    }

    @Override
    public void onClearCallRecord(){
        super.onClearCallRecord();
        inCallRecordList.clear();
    }

    @Override
    public void onInCallRecord(String callName,String callNumber){
        super.onInCallRecord(callName,callNumber);
        inCallRecordList.add(0,new TWRecorder(callName,callNumber));
        callRecordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPhoneBookData(String contactName,String contactNumber){
        super.onPhoneBookData(contactName,contactNumber);

    }

    @Override
    public void onSIMData(String contactName,String contactNumber){
        super.onSIMData(contactName,contactNumber);
    }

    @Override
    public void onContactDownLoadState(int state){
        super.onContactDownLoadState(state);
    }

    @Override
    public void onBtContactData(ArrayList<TWContact> twContactList){
        super.onBtContactData(twContactList);
    }

    @Override
    public void onFavoriteContactData(ArrayList<TWContact> twContactList){
        super.onFavoriteContactData(twContactList);
    }

    @Override
    public void clearSimData(){
        super.clearSimData();
    }

    @Override
    public void handlerID3Info(String song,String artist){
        super.handlerID3Info(song,artist);
        setSongArtistText();
    }

    @Override
    public void btMusicPlayState(boolean isPlaying){
        super.btMusicPlayState(isPlaying);
    }

}
