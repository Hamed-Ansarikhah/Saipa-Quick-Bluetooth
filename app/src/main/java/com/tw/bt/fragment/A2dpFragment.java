package com.tw.bt.fragment;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.tw.john.TWUtil;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.bt.btUtils.TWAT;
import com.eckom.xtlibrary.twproject.bt.model.BTModel;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.utils.BroadcastUtils;
import com.tw.bt.utils.LogUtil;

public class A2dpFragment extends BaseBTFragment implements OnClickListener{

    public static final String TAG = "A2dpFragment";

    private View v;

    private TextView tv_song;
    private TextView tv_artist;
    private TextView tv_album;
    private TextView tv_device;
    private ImageView iv_prev;
    private ImageView iv_pp;
    private ImageView iv_next;
    private ImageView iv_stp;
    private Button btn_eq;



    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
//        v = inflater.inflate(R.layout.fragment_a2dp,container,false);
        v = inflater.inflate(R.layout.fragment_a2dp2,container,false);
        return v;
    }

    @Override
    public void onViewCreated(final View v,Bundle savedInstanceState){
        super.onViewCreated(v,savedInstanceState);
        if(commonData.mSource != CommonData.BT_MUSIC_SOURCE && commonData.mCurrentHFP >= CommonData.CONNECT_STATE_CONNECT){// 请求源不能放到onResume()或者initData(),
            // 因为这两个方法都会在进入蓝牙界面的时候被调用，导致不在蓝牙音乐界面却抢源
            mPresenter.requestSource();
        }

    }



    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        tv_song = (TextView) v.findViewById(R.id.tv_song);
        tv_artist = (TextView) v.findViewById(R.id.tv_artist);
        tv_album = (TextView) v.findViewById(R.id.tv_album);
        tv_device = (TextView) v.findViewById(R.id.tv_device);
        iv_prev = (ImageView) v.findViewById(R.id.iv_prev);
        iv_pp = (ImageView) v.findViewById(R.id.iv_pp);
        iv_next = (ImageView) v.findViewById(R.id.iv_next);
        iv_stp = (ImageView) v.findViewById(R.id.iv_stp);
        btn_eq = v.findViewById(R.id.btn_eq);

        iv_prev.setOnClickListener(this);
        iv_pp.setOnClickListener(this);
        iv_next.setOnClickListener(this);
        iv_stp.setOnClickListener(this);
        btn_eq.setOnClickListener(this);
    }

    @Override
    public void onClick(View view){
        switch(view.getId()){
            case R.id.iv_prev:{
                mPresenter.prevMusic();
                break;
            }
            case R.id.iv_pp:{
                mPresenter.playPauseMusic();
                break;
            }
            case R.id.iv_next:{
                mPresenter.nextMusic();
                break;
            }
            case R.id.iv_stp:{
                mPresenter.prevMusic();
                mPresenter.nextMusic();
                mPresenter.playPauseMusic();
                break;
            }
            case R.id.btn_eq:{
                startAct( "com.rayan.qucikeq" , "EQActivity" , true);
                break;
            }
        }
    }

    @Override
    public void onResume(){
        super.onResume();

        setSongArtistText();

        BroadcastUtils.sendMediaStateBroadcast(mContext,true);
    }


    @Override
    public void onHiddenChanged(boolean hidden){
        super.onHiddenChanged(hidden);
        LogUtil.d(TAG,"onHiddenChanged: " + hidden);
        if(!hidden && commonData.mSource != CommonData.BT_MUSIC_SOURCE){
            mPresenter.requestSource();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser){
        super.setUserVisibleHint(isVisibleToUser);
        LogUtil.d(TAG,"setUserVisibleHint:" + isVisibleToUser);
        if(isVisibleToUser && commonData.mSource != CommonData.BT_MUSIC_SOURCE){
            mPresenter.requestSource();
        }
    }

    @Override
    public void initData(){
    }

    @Override
    public void handlerID3Info(String song, String artist, String album){
        super.handlerID3Info(song,artist,album);
        tv_song.setText(TextUtils.isEmpty(song) ? getString(R.string.unknown) : song);
        tv_artist.setText(TextUtils.isEmpty(artist) ? getString(R.string.unknown) : artist);
//        tv_album.setText(TextUtils.isEmpty(album) ? getString(R.string.unknown) : album);
        tv_album.setText(TextUtils.isEmpty(artist) ? getString(R.string.unknown) : artist);
    }

    @Override
    public void btMusicPlayState(boolean isPlaying){
        super.btMusicPlayState(isPlaying);
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_song.setText("");
            tv_artist.setText("");
            tv_album.setText("");
        }
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        super.onDeviceHFPInfo(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            tv_song.setText("");
            tv_artist.setText("");
            tv_album.setText("");
        }
    }

    public void setSongArtistText(){
        if(!TextUtils.isEmpty(commonData.musicTitle)){
            tv_song.setText(commonData.musicTitle);
        }else{
            tv_artist.setText(R.string.unknown);
        }
        if(!TextUtils.isEmpty(commonData.musicArtist)){
            tv_artist.setText(commonData.musicArtist);
        }else{
            tv_artist.setText(R.string.unknown);
        }
       if(!TextUtils.isEmpty(commonData.musicAlbum)){
//            tv_album.setText(commonData.musicAlbum);
            tv_album.setText(commonData.musicArtist);
        }else{
           tv_album.setText(R.string.unknown);
        }
       if(!TextUtils.isEmpty(commonData.mCurrentName)){
            tv_device.setText(commonData.mCurrentName);
        }else{
//           tv_album.setText(R.string.unknown);
        }
    }

    private void startAct(String  packageName, String actName , boolean mode) {
        try {
            Intent mIntent = new Intent();
            if (mIntent != null) {
                mIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                mIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                mIntent.putExtra("eq", mode);
                mIntent.setComponent(new ComponentName(packageName, packageName + "." + actName));
                startActivity(mIntent);
            } else {
//				Toast.makeText(requireContext(), R.string.error, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.i("hhhhhhhhh",e.getMessage());
//			Toast.makeText(requireContext(), R.string.error, Toast.LENGTH_LONG).show();
        }
    }


    public static final int REQUEST_SOURCE2 = 0xff10;
    public static final int REQUEST_SOURCE = 0xff10;
    public static final int REQUEST_BRAKE = 0x0205;




}
