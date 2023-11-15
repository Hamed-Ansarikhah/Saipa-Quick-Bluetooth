package com.tw.bt.fragment;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager.LayoutParams;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.DeviceSetting;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.eckom.xtlibrary.twproject.utils.DeviceUtils;
import com.eckom.xtlibrary.twproject.utils.SPUtils;
import com.tw.bt.R;
import com.tw.bt.adapter.SettingAdapter;
import com.tw.bt.widget.DividerItem;
import com.tw.bt.widget.UpgradeProgressView;
import java.util.ArrayList;
import java.util.List;

public class SettingFragment extends BaseBTFragment implements OnClickListener, SettingAdapter.OnItemClickListener,
        SettingAdapter.OnItemLongClickListener{

    public static final String TAG = "SettingFragment";

    private static final int ITEM_TYPE_DEFAULT = 0;     //默认类型
    private static final int ITEM_TYPE_BT_DATA = 1;     //蓝牙数据服务
    private static final int ITEM_TYPE_UPGRADE = 2;     //蓝牙升级
    private static final int ITEM_TYPE_MIC_GAIN = 3;    //麦克风增益
    private static final int ITEM_TYPE_SPK_GAIN = 4;    //音量增益

    private View v;
    private View v2;

    private RecyclerView rv_settings;
    private SettingAdapter settingAdapter;

    private String[] btMicGainEntries;
    private String[] btSpkGainEntries;

    private int[] btMicGainValues;
    private int[] btSpkGainValues;

    private int btSpkGainIndex;
    private int btMicGainIndex;

    private List<DeviceSetting> deviceSettingList = new ArrayList<>();

    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        v = inflater.inflate(R.layout.fragment_setting,container,false);
//        v2 = inflater.inflate(R.layout.fragment_pair2,container,false);
        return v;
    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        rv_settings = (RecyclerView) v.findViewById(R.id.rv_settings);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        rv_settings.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        settingAdapter = new SettingAdapter(getActivity(),deviceSettingList);
        rv_settings.setAdapter(settingAdapter);
        rv_settings.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider,DividerItem.VERTICAL_LIST));
        rv_settings.setItemAnimator(new DefaultItemAnimator());
        rv_settings.setFocusable(false);
        settingAdapter.setOnItemClickListener(this);
        settingAdapter.setOnItemLongClickListener(this);

        btMicGainEntries = getResources().getStringArray(R.array.bt_mic_gain_entries);
        btSpkGainEntries = getResources().getStringArray(R.array.bt_spk_gain_entries);

        btMicGainValues = getResources().getIntArray(R.array.bt_mic_gain_values);
        btSpkGainValues = getResources().getIntArray(R.array.bt_spk_gain_values);

        btSpkGainIndex = SPUtils.getIntPref(mContext,TAG,"Current_Bt_Spk_Gain",1);
        btMicGainIndex = SPUtils.getIntPref(mContext,TAG,"Current_Bt_Mic_Gain",1);
    }
    @Override
    public void initData(){
        deviceSettingList.clear();

        deviceSettingList.add(new DeviceSetting(getString(R.string.device_name),commonData.mDeviceName,ITEM_TYPE_DEFAULT));
        deviceSettingList.add(new DeviceSetting(getString(R.string.pin),commonData.mDevicePin,ITEM_TYPE_DEFAULT));

        boolean showMicGain = getResources().getBoolean(R.bool.show_mic_gain);
        boolean showSpkGain = getResources().getBoolean(R.bool.show_spk_gain);
        if (DeviceUtils.getSystemVersion().startsWith("T5Q")){ //T5 Has been REMOVE
            showMicGain = false;
            showSpkGain = false;
        }
        if(showMicGain){
            deviceSettingList.add(new DeviceSetting(getString(R.string.bt_mic_gain),btMicGainEntries[btMicGainIndex],ITEM_TYPE_MIC_GAIN));
        }

        if(showSpkGain){
            deviceSettingList.add(new DeviceSetting(getString(R.string.bt_spk_gain),btSpkGainEntries[btSpkGainIndex],ITEM_TYPE_SPK_GAIN));
        }

        if(commonData.showBTDataService){
            deviceSettingList.add(new DeviceSetting(getString(R.string.bluetooth_data_service),"",ITEM_TYPE_BT_DATA));
        }

        if (DeviceUtils.getSystemVersion().contains("GT")){
            deviceSettingList.add(new DeviceSetting(getString(R.string.bt_update),"",ITEM_TYPE_UPGRADE));
        }

        settingAdapter.notifyDataSetChanged();

        mPresenter.getDeviceInfo();
    }

    @Override
    public void onClick(View view){

    }

    @Override
    public void onItemClick(int position){
        int itemType = deviceSettingList.get(position).getItemType();
        switch(itemType){
            case ITEM_TYPE_DEFAULT:{
                showInputDialog(position);
                break;
            }
            case ITEM_TYPE_BT_DATA:{
                showBluetoothInfoDialog();
                break;
            }
            case ITEM_TYPE_UPGRADE:{
                mPresenter.loadBTUpgradeFile();
                break;
            }
            case ITEM_TYPE_MIC_GAIN:{
                showMicGainDialog();
                break;
            }
            case ITEM_TYPE_SPK_GAIN:{
                showSpkGainDialog();
                break;
            }
        }
    }

    @Override
    public void onLongClick(int position){

    }

    @Override
    public void onVersionInfo(String version){
        super.onVersionInfo(version);
        showBTVersionDialog(version);
    }

    @Override
    public void onBtNameInfo(String btName){
        super.onBtNameInfo(btName);
        deviceSettingList.get(0).setValue(btName);
        settingAdapter.notifyDataSetChanged();
    }

    @Override
    public void onBtPinInfo(String btPin){
        super.onBtPinInfo(btPin);
        commonData.mDevicePin = btPin;
        deviceSettingList.get(1).setValue(commonData.mDevicePin);
        settingAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPairInfo(int pairState,String pairName,String pairMac){
        super.onPairInfo(pairState,pairName,pairMac);
        deviceSettingList.get(1).setValue(commonData.mDevicePin);
        settingAdapter.notifyDataSetChanged();
    }

    private void showInputDialog(final int listPos){

        final View textContent = LayoutInflater.from(getActivity()).inflate(R.layout.layout_input_dialog,null);
        final EditText et_content = (EditText) textContent.findViewById(R.id.edit);
        et_content.setText(deviceSettingList.get(listPos).getValue());

        final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        builder.setIcon(R.drawable.ic_dialog_setting);
        builder.setTitle(deviceSettingList.get(listPos).getTitle());
        builder.setView(textContent);
        builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface dialog,int whichButton){
                String value = ((TextView) textContent.findViewById(R.id.edit)).getText().toString();
                switch(listPos){
                    case 0:{
                        if("Topway".equals(value)){
                            mPresenter.getBtVersion();
                            return;
                        }else if("TopwayUp".equals(value)){
                            mPresenter.updatePSKey();
                            return;
                        }else if(value.startsWith("TM")){
                            mPresenter.enterTestMode();
                            return;
                        }
                        mPresenter.setDeviceName(value);
                        break;
                    }
                    case 1:
                        et_content.setInputType(EditorInfo.TYPE_CLASS_NUMBER | EditorInfo.TYPE_NUMBER_FLAG_DECIMAL);
                        mPresenter.setDevicePin(value);
                        break;
                }

                settingAdapter.notifyDataSetChanged();
                hideSoftKeyboard(getActivity(),null);
            }
        });
        builder.setNegativeButton(R.string.alert_dialog_cancel,new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialogInterface,int i){
                hideSoftKeyboard(getActivity(),null);
            }
        });
        builder.setOnDismissListener(new DialogInterface.OnDismissListener(){
            @Override
            public void onDismiss(DialogInterface dialogInterface){
                hideSoftKeyboard(getActivity(),null);
            }
        });
        builder.show();
    }

    private void showBluetoothInfoDialog(){
        View view = LayoutInflater.from(getActivity()).inflate(R.layout.dialog_bt_data_info,null,false);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        final AlertDialog dialog = builder.create();
        view.findViewById(R.id.info_go).setOnClickListener(new OnClickListener(){

            @Override
            public void onClick(View arg0){
                try{
                    Intent intent = new Intent();
                    intent.setClassName("com.android.settings","com.android.settings" +
                            ".Settings$ConnectedDeviceDashboardActivity");
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                }catch(Exception e){
                    e.printStackTrace();
                }
            }
        });
        dialog.show();
        dialog.setContentView(view);
        Window window = dialog.getWindow();
        window.setBackgroundDrawableResource(R.color.color_black);
        window.setLayout(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
        window.setGravity(Gravity.TOP);
        window.clearFlags(LayoutParams.FLAG_ALT_FOCUSABLE_IM);

    }

    public static void hideSoftKeyboard(Context context,List<View> viewList){
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if(imm.isActive()){
            imm.toggleSoftInput(0,InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    private void showBTVersionDialog(String version){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        builder.setIcon(R.drawable.ic_dialog_setting);
        builder.setTitle(version);
        builder.setNegativeButton(R.string.alert_dialog_cancel,null);
        builder.show();
    }
	
    /*------------------------蓝牙升级------------------------*/

    private UpgradeProgressView mUpgradeProgressView;

    @Override
    public void onBTUpgradeFileLoad(String filePath, boolean loadSuccess) {
        super.onBTUpgradeFileLoad(filePath, loadSuccess);
        if (loadSuccess){
            showUpdateConfirmDialog(filePath);
        }else {
            showFileNotFindDialog();
        }
    }

    private void showUpdateConfirmDialog(final String filePath) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom)
                .setIcon(R.drawable.ic_launcher)
                .setMessage(mContext.getString(R.string.whether_to_upgrade))
                .setPositiveButton(mContext.getString(R.string.confirm), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                        mPresenter.startUpgrade(filePath);
                    }
                }).setNegativeButton(mContext.getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                });
        builder .create().show();
    }

    private void showFileNotFindDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom)
                .setIcon(R.drawable.ic_launcher).setTitle(R.string.Bluetooth_upgrade)
                .setMessage(R.string.bt_update_no_file);
        builder.create().show();
    }

    @Override
    public void onBtUpgradeResult(int progress, boolean isComplete) {
        super.onBtUpgradeResult(progress, isComplete);
        if(!isComplete){//show upgrade progress
            showUpgradeProgress();
            mUpgradeProgressView.setProgress(progress);
        }else if(progress > 100){//upgrade fail, show error code
            dismissUpgradeProgress();
            Toast.makeText(getActivity(),getString(R.string.up_f) + progress,Toast.LENGTH_SHORT).show();
        }else {//upgrade success
            dismissUpgradeProgress();
            Toast.makeText(getActivity(),R.string.up_s,Toast.LENGTH_SHORT).show();
        }
    }

    public void showUpgradeProgress() {
        if(mUpgradeProgressView == null){
            mUpgradeProgressView = UpgradeProgressView.create(getActivity());
            mUpgradeProgressView.show();
        }
    }

    private void dismissUpgradeProgress() {
        if(mUpgradeProgressView !=null){
            mUpgradeProgressView.dismiss();
            mUpgradeProgressView = null;
        }
    }

    /*------------------------蓝牙增益------------------------*/

    private void showMicGainDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        builder.setTitle(getResources().getString(R.string.bt_mic_gain));
        builder.setItems(btMicGainEntries,new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialogInterface,int index){
                dialogInterface.dismiss();
                mPresenter.setMicGain(btMicGainValues[index]);
                SPUtils.setIntPref(mContext,TAG,"Current_Bt_Mic_Gain",index);
                DeviceSetting  deviceSetting = getItemByType(ITEM_TYPE_MIC_GAIN);
                if (deviceSetting!=null){
                    deviceSetting.setValue(btMicGainEntries[index]);
                }
                settingAdapter.notifyDataSetChanged();
            }
        });
        builder.create().show();
    }

    private void showSpkGainDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        builder.setTitle(getResources().getString(R.string.bt_spk_gain));
        builder.setItems(btSpkGainEntries,new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialogInterface,int index){
                dialogInterface.dismiss();
                mPresenter.setSpkGain(btSpkGainValues[index]);
                SPUtils.setIntPref(mContext,TAG,"Current_Bt_Spk_Gain",index);
                DeviceSetting  deviceSetting = getItemByType(ITEM_TYPE_SPK_GAIN);
                if (deviceSetting!=null){
                    deviceSetting.setValue(btSpkGainEntries[index]);
                }
                settingAdapter.notifyDataSetChanged();
            }
        });
        builder.create().show();
    }

    private DeviceSetting getItemByType(int type){
        for (int i = 0; i < deviceSettingList.size(); i++) {
            if (deviceSettingList.get(i).getItemType() == type){
                return deviceSettingList.get(i);
            }
        }
        return null;
    }

}
