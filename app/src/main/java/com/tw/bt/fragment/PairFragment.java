package com.tw.bt.fragment;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.R;
import com.tw.bt.adapter.DeviceAdapter;
import com.tw.bt.widget.DividerItem;

import java.util.ArrayList;
import java.util.List;

public class PairFragment extends BaseBTFragment implements OnClickListener, DeviceAdapter.OnItemClickListener,
        DeviceAdapter.OnItemLongClickListener{

    public static final String TAG = "PairFragment";

    /*设备列表类型*/
    private static final int LIST_TYPE_PAIR = 0;
    private static final int LIST_TYPE_SEARCH = 1;

    private View v;

    private List<TWDevice> searchList = new ArrayList<>();

    private RecyclerView rv_device;
    private DeviceAdapter deviceAdapter;

    private ImageView iv_pair_list;
    private ImageView iv_search_list;
    private ImageView iv_disconnect;
    private ImageView iv_delete_device;

    private ProgressBar pb_search;

    private int deviceListType = LIST_TYPE_PAIR;//0:配对列表，1：搜索列表

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        v = inflater.inflate(R.layout.fragment_pair,container,false);
        return v;
    }

    @Override
    public void onResume(){
        super.onResume();
        if(!commonData.mSearchState){
            pb_search.setVisibility(View.GONE);
        }
        deviceAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPause(){
        super.onPause();
        pb_search.setVisibility(View.GONE);
        mPresenter.cancelSearchDevice();
        commonData.mSearchState = false;
    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        iv_pair_list = (ImageView) v.findViewById(R.id.iv_pair_list);
        iv_search_list = (ImageView) v.findViewById(R.id.iv_search_list);
        iv_disconnect = (ImageView) v.findViewById(R.id.iv_disconnect);
        iv_delete_device = (ImageView) v.findViewById(R.id.iv_delete_device);

        iv_pair_list.setOnClickListener(this);
        iv_search_list.setOnClickListener(this);
        iv_disconnect.setOnClickListener(this);
        iv_delete_device.setOnClickListener(this);

        rv_device = (RecyclerView) v.findViewById(R.id.rv_device);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        rv_device.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        deviceAdapter = new DeviceAdapter(getActivity(),commonData.pairList);
        rv_device.setAdapter(deviceAdapter);
        rv_device.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider, DividerItem.VERTICAL_LIST));
        rv_device.setItemAnimator(new DefaultItemAnimator());
        rv_device.setFocusable(false);
        deviceAdapter.setOnItemClickListener(this);
        deviceAdapter.setOnItemLongClickListener(this);

        pb_search = (ProgressBar) v.findViewById(R.id.pb_search);

        updateLeftButtonState(0);
        deviceAdapter.setCurrentMac(commonData.mCurrentMac);
    }

    @Override
    public void initData(){
        mPresenter.getPairList();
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
                    pb_search.setVisibility(View.GONE);
                    mPresenter.cancelSearchDevice();
                    commonData.mSearchState = false;
                }else{
                    pb_search.setVisibility(View.VISIBLE);
                    searchList.clear();
                    mPresenter.startSearchDevice();
                    commonData.mSearchState = true;
                }
                deviceAdapter.setDataList(searchList);
                deviceAdapter.notifyDataSetChanged();
                break;
            }
            case R.id.iv_disconnect:{
                mPresenter.disconnectDevice();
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

    @Override
    public void onItemClick(int position){
        switch(deviceListType){
            case LIST_TYPE_PAIR:
                mPresenter.connectToDevice(commonData.pairList.get(position).getDeviceMac());
                break;
            case LIST_TYPE_SEARCH:
                mPresenter.pairDevice(position + 1);
                break;
        }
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
            pb_search.setVisibility(View.GONE);
            commonData.mSearchState = false;
        }else{
            if(searchState == CommonData.SEARCH_TYPE_START){
                searchList.clear();
            }
            searchList.add(new TWDevice(deviceName,deviceMac));
            deviceAdapter.setCurrentMac(commonData.mCurrentMac);
            deviceAdapter.setDataList(searchList);
            deviceAdapter.notifyDataSetChanged();
        }
    }

    private void updateLeftButtonState(int position){
        clearLeftButtonState();
        switch(position){
            case LIST_TYPE_PAIR:{
                iv_pair_list.getBackground().setLevel(1);
                break;
            }
            case LIST_TYPE_SEARCH:{
                iv_search_list.getBackground().setLevel(1);
                break;
            }
        }

    }

    private void clearLeftButtonState(){
        iv_pair_list.getBackground().setLevel(0);
        iv_search_list.getBackground().setLevel(0);
        iv_disconnect.getBackground().setLevel(0);
        iv_delete_device.getBackground().setLevel(0);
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
}
