package com.tw.bt.fragment;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.bt.db.ContactDBManager;
import com.eckom.xtlibrary.twproject.bt.model.BTModel;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.adapter.DeviceAdapter2;

import java.util.ArrayList;
import java.util.List;

public class PairFragment2 extends BaseBTFragment implements OnClickListener, DeviceAdapter2.OnItemClickListener,
        DeviceAdapter2.OnItemLongClickListener {

    public static final String TAG = "PairFragment2";

    /*设备列表类型*/
    private static final int LIST_TYPE_PAIR = 0;
    private static final int LIST_TYPE_SEARCH = 1;

    private View v;

    private List<TWDevice> searchList = new ArrayList<>();

    private RecyclerView rv_device;
    private DeviceAdapter2 deviceAdapter;

    private ImageView iv_pair_list;
    private ImageView iv_closebt;
    private ImageView iv_search_list;
    private Button iv_disconnect;
    private Button iv_connect;
    private Button btn_autoconnect_state;
    private TextView txt_status;
    private TextView txt_devicepass;
    private TextView txt_deviceuser;
    private ImageView iv_delete_device;

//    private ProgressBar pb_search;
    private AlertDialog dialog_search ;
    private OnClickListener onClickListener ;
    private int deviceListType = LIST_TYPE_PAIR;//0:配对列表，1：搜索列表

    public interface OnClickListener{
        void onClick_pairFragment(int id);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
//        v = inflater.inflate(R.layout.fragment_pair,container,false);
        v = inflater.inflate(R.layout.fragment_pair2,container,false);
        return v;
    }

    @Override
    public void onResume(){
        super.onResume();
        if(!commonData.mSearchState){
//            pb_search.setVisibility(View.GONE);

        }
        deviceAdapter.notifyDataSetChanged();
        setAutoConnectState();

        onClickListener.onClick_pairFragment(0);
    }

    @Override
    public void onPause(){
        super.onPause();
//        pb_search.setVisibility(View.GONE);
        mPresenter.cancelSearchDevice();
        commonData.mSearchState = false;
    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
//        iv_pair_list = (ImageView) v.findViewById(R.id.iv_pair_list);
        iv_search_list = (ImageView) v.findViewById(R.id.iv_search_list);
        iv_disconnect = (Button) v.findViewById(R.id.iv_disconnect);
        iv_connect = (Button) v.findViewById(R.id.iv_connect);
        iv_closebt = v.findViewById(R.id.iv_closebt);
        btn_autoconnect_state = (Button) v.findViewById(R.id.btn_autoconnect_state);
        txt_status = (TextView) v.findViewById(R.id.txt_status);
        txt_devicepass = (TextView) v.findViewById(R.id.txt_devicepass);
        txt_deviceuser = (TextView) v.findViewById(R.id.txt_deviceuser);
//        iv_delete_device = (ImageView) v.findViewById(R.id.iv_delete_device);

//        iv_pair_list.setOnClickListener(this);
        iv_search_list.setOnClickListener(this);
        iv_disconnect.setOnClickListener(this);
        iv_connect.setOnClickListener(this);
        iv_closebt.setOnClickListener(this);
        btn_autoconnect_state.setOnClickListener(this);
//        iv_delete_device.setOnClickListener(this);

        rv_device = (RecyclerView) v.findViewById(R.id.rv_device);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        rv_device.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        deviceAdapter = new DeviceAdapter2(getActivity(),commonData.pairList);//edit
        rv_device.setAdapter(deviceAdapter);
//        rv_device.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider, DividerItem.VERTICAL_LIST));
        rv_device.setItemAnimator(new DefaultItemAnimator());
        rv_device.setFocusable(false);
        deviceAdapter.setOnItemClickListener(this);
        deviceAdapter.setOnItemLongClickListener(this);

//        pb_search = (ProgressBar) v.findViewById(R.id.pb_search);

        updateLeftButtonState(0);//edit
        deviceAdapter.setCurrentMac(commonData.mCurrentMac);



    }

    @Override
    public void initData(){
        mPresenter.getPairList();
//        txt_devicepass.setText(R.string.device_name+" "+commonData.mDeviceName);
//        txt_deviceuser.setText(R.string.pin+" "+commonData.mDevicePin);
//        String dev_name = commonData.mDeviceName ;
        String dev_pin = getString(R.string.pin)+" "+commonData.mDevicePin ;
        if(txt_devicepass!=null) txt_devicepass.setText(dev_pin);

        String dev_name = getString(R.string.device_name)+" "+commonData.mDeviceName ;
        if(txt_deviceuser!=null) txt_deviceuser.setText(dev_name);
    }

    @Override
    public void onBtNameInfo(String btName){
        super.onBtNameInfo(btName);
        String dev_name = getString(R.string.device_name)+" "+btName ;
        if(txt_deviceuser!=null) txt_deviceuser.setText(dev_name);

    }

    @Override
    public void onBtPinInfo(String btPin){
        super.onBtPinInfo(btPin);
        String dev_pin = getString(R.string.pin)+" "+btPin ;
        if(txt_devicepass!=null) txt_devicepass.setText(dev_pin);
    }


    @Override
    public void onClick(View view){
        switch(view.getId()){
            case R.id.iv_pair_list:{
                deviceListType = LIST_TYPE_PAIR;
                updateLeftButtonState(deviceListType);
                deviceAdapter.setDataList(commonData.pairList);
                deviceAdapter.notifyDataSetChanged();
                break;
            }
            case R.id.iv_search_list:{
                deviceListType = LIST_TYPE_SEARCH;
                updateLeftButtonState(deviceListType);
                if(commonData.mSearchState){
                    if(dialog_search!=null) dialog_search.dismiss();
//                    pb_search.setVisibility(View.GONE);
                    mPresenter.cancelSearchDevice();
                    commonData.mSearchState = false;
                }else{
//                    pb_search.setVisibility(View.VISIBLE);
                    showProgressDialog();
                    searchList.clear();
                    mPresenter.startSearchDevice();
                    commonData.mSearchState = true;
                }
//                deviceAdapter.setDataList(searchList);
                deviceAdapter.appendSearchList(searchList);
                deviceAdapter.notifyDataSetChanged();
                break;
            }
            case R.id.iv_disconnect:{
                mPresenter.disconnectDevice();
                deviceAdapter.setSelectedDevice(-1);
                deviceAdapter.notifyDataSetChanged();
                break;
            } case R.id.iv_connect:{
                int selectedPos = deviceAdapter.getSelectedDevice();
                if(selectedPos>-1){
                    if(selectedPos>commonData.pairList.size()-1){
                        mPresenter.pairDevice(selectedPos + 1);
                    }else{
                        //                    mPresenter.disconnectDevice();
                        mPresenter.connectToDevice(commonData.pairList.get(selectedPos).getDeviceMac());
                        deviceAdapter.setSelectedDevice(-1);
//                        deviceAdapter.notifyDataSetChanged();
                    }

                }

                break;
            } case R.id.btn_autoconnect_state:{
                ATBluetoothActivity.AUTOCONNECT = !ATBluetoothActivity.AUTOCONNECT;
                setAutoConnectState();
                break;
            }
             case R.id.iv_closebt:{
//                 Toast.makeText(mContext, "Exit", Toast.LENGTH_SHORT).show();
//                 ATBluetoothActivity.rbDial.callOnClick();
                 onClickListener.onClick_pairFragment(R.id.iv_closebt);
                break;
            }
            case R.id.iv_delete_device:{
                switch(deviceListType){
                    case LIST_TYPE_PAIR:{
                        String dialogTitle = getString(R.string.remove_pair);

                        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
                        builder.setIcon(R.drawable.ic_dialog_remove);
                        builder.setTitle(dialogTitle);
                        builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
                            public void onClick(DialogInterface dialog,int whichButton){
                                ArrayList<TWDevice> pairDevices = new ArrayList<>(commonData.pairList);//
                                // 删除设备的时候需要异步删除数据库，所以需要临时保存一下配对列表，用于删除数据库


                                mPresenter.deletePairDevice(pairDevices);
                                commonData.pairList.clear();
                                deviceAdapter.notifyDataSetChanged();
                            }
                        });
                        builder.setNegativeButton(R.string.alert_dialog_cancel,new DialogInterface.OnClickListener(){
                            @Override
                            public void onClick(DialogInterface dialogInterface,int i){
                            }
                        });
                        builder.show();
                        break;
                    }
                    case LIST_TYPE_SEARCH:
                        searchList.clear();
                        deviceAdapter.notifyDataSetChanged();
                        break;
                }
                break;
            }
        }
    }

    private void setAutoConnectState() {

        if(ATBluetoothActivity.AUTOCONNECT){
            btn_autoconnect_state.setBackgroundResource(R.drawable.btn_checkbox_selected2);
            btn_autoconnect_state.setText(R.string.state_on);
        }else{
            btn_autoconnect_state.setBackgroundResource(R.drawable.btn_checkbox_unselected2);
            btn_autoconnect_state.setText(R.string.state_off);

        }
    }

    @Override
    public void onItemClick(int position){
        Log.v("Hamed","Call Click:fragment ");

//        switch(deviceListType){
//            case LIST_TYPE_PAIR:
//                mPresenter.connectToDevice(commonData.pairList.get(position).getDeviceMac());//edit
//                break;
//            case LIST_TYPE_SEARCH:
//                mPresenter.pairDevice(position + 1);
//                break;
//        }
    }

    @Override
    public void onDeleteClick(int position) {

        ArrayList<TWDevice> pairDevices = new ArrayList<>();//
        // 删除设备的时候需要异步删除数据库，所以需要临时保存一下配对列表，用于删除数据库
        pairDevices.add(deviceAdapter.getDataList().get(position));

        try {
            deletePairDevice(pairDevices);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            commonData.pairList.remove(position);
        } catch (Exception e) {
            e.printStackTrace();
        }
        deviceAdapter.notifyDataSetChanged();
    }

    @Override
    public void onLongClick(int position){
        final TWDevice pairDevice;
        switch(deviceListType){
            case LIST_TYPE_PAIR:
                pairDevice = commonData.pairList.get(position);
                break;
            case LIST_TYPE_SEARCH:
                pairDevice = searchList.get(position);
                break;
            default:
                pairDevice = null;
                break;
        }
        if(pairDevice != null){
            TWDevice twDevice = deviceAdapter.getDataList().get(position);
            String dialogTitle = TextUtils.isEmpty(twDevice.getDeviceName()) ? twDevice.getDeviceMac() :
                    twDevice.getDeviceName();
            showOnlyPairDialog(dialogTitle,twDevice.getDeviceMac());
        }
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        deviceAdapter.setCurrentMac(commonData.mCurrentMac);
        deviceAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPairInfo(int pairState,String pairName,String pairMac){
        super.onPairInfo(pairState,pairName,pairMac);
        if(pairState != 0){
            if(pairState == 1){
                // pairList.clear();
            }
            // pairList.add(new TWDevice(pairName, pairMac));
            deviceAdapter.setCurrentMac(commonData.mCurrentMac);
            deviceAdapter.setDataList(commonData.pairList);
            deviceAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDeviceSearch(int searchState,String deviceName,String deviceMac){
        if(searchState == CommonData.SEARCH_TYPE_IDLE){
//            pb_search.setVisibility(View.GONE);
            if(dialog_search!=null) dialog_search.dismiss();
            commonData.mSearchState = false;
        }else{
            if(searchState == CommonData.SEARCH_TYPE_START){
                searchList.clear();
            }
            searchList.add(new TWDevice(deviceName,deviceMac));
            deviceAdapter.setCurrentMac(commonData.mCurrentMac);
//            deviceAdapter.setDataList(searchList);
            deviceAdapter.appendSearchList(searchList);
            deviceAdapter.notifyDataSetChanged();
        }
    }

    private void updateLeftButtonState(int position){
//        clearLeftButtonState();
//        switch(position){
//            case LIST_TYPE_PAIR:{
//                iv_pair_list.getBackground().setLevel(1);
//                break;
//            }
//            case LIST_TYPE_SEARCH:{
//                iv_search_list.getBackground().setLevel(1);
//                break;
//            }
//        }

    }



    private void showOnlyPairDialog(String deviceName,final String deviceMac){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
        builder.setIcon(R.drawable.ic_dialog_pair);
        builder.setTitle(deviceName);
        builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface dialog,int whichButton){

                mPresenter.connectDeviceSPP1(deviceMac);
            }
        });

        builder.setNeutralButton(deviceName,new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface dialog,int whichButton){
                mPresenter.connectDeviceSPP2(deviceMac);
            }
        });
        builder.setNegativeButton(R.string.alert_dialog_cancel,null);
        builder.show();
    }


    public void onStateChange(boolean connected) {
        if(txt_status!=null)
        if(connected){
            txt_status.setText(R.string.status_connected);
        }else{
            txt_status.setText(R.string.status_disconnected);
        }
    }


    public void showProgressDialog() {

        int llPadding = 30;
        LinearLayout ll = new LinearLayout(mContext);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setPadding(llPadding, llPadding, llPadding, llPadding);
        ll.setGravity(Gravity.CENTER);
        ll.setBackgroundColor(Color.argb(0,25,25,25));
        LinearLayout.LayoutParams llParam = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        llParam.gravity = Gravity.CENTER;
        ll.setLayoutParams(llParam);

        ProgressBar progressBar = new ProgressBar(mContext);
        progressBar.setIndeterminate(true);
        progressBar.setPadding(0, 0, llPadding, 0);
        progressBar.setLayoutParams(llParam);

        llParam = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        llParam.gravity = Gravity.CENTER;
        TextView tvText = new TextView(mContext);
        tvText.setText(R.string.searching_btdevice);
        tvText.setTextColor(Color.parseColor("#ffffff"));
        tvText.setTextSize(28);
        tvText.setLayoutParams(llParam);

        ll.addView(progressBar);
        ll.addView(tvText);

        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setCancelable(true);
        builder.setView(ll);

        dialog_search = builder.create();
        dialog_search.show();
        Window window = dialog_search.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(dialog_search.getWindow().getAttributes());
            layoutParams.width = LinearLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.height = LinearLayout.LayoutParams.WRAP_CONTENT;

            dialog_search.getWindow().setAttributes(layoutParams);
        }
    }


    public void deletePairDevice(List<TWDevice> twDeviceList) {
//        if (this.commonData.usbDatabase) {
            for(int i = 0; i < twDeviceList.size(); ++i) {
                String mac = ((TWDevice)twDeviceList.get(i)).getDeviceMac();
                (new DeleteContactTask()).execute(new String[]{mac});
            }
//        }

    }

    private class DeleteContactTask extends AsyncTask<String, Void, Void> {
        private DeleteContactTask() {
        }

        protected void onPreExecute() {
            super.onPreExecute();
        }

        protected Void doInBackground(String... strings) {
            ContactDBManager.getInstance(mContext, commonData.mCurrentMac).deleteTable(strings[0]);
            return null;
        }

        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
        }
    }
}
