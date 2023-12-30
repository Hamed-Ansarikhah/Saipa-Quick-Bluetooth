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
import android.widget.RelativeLayout;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWRecorder;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.adapter.CallRecordAdapter;
import com.tw.bt.utils.BroadcastUtils;
import com.tw.bt.widget.DividerItem;

import java.util.ArrayList;

public class CallRecordFragment2 extends BaseBTFragment implements OnClickListener,
        CallRecordAdapter.OnItemClickListener, CallRecordAdapter.OnItemLongClickListener{

    public static final String TAG = "CallRecordFragment";

    /*通话记录类型*/
    private static final int RECORD_TYPE_IN = 0;
    private static final int RECORD_TYPE_OUT = 1;
    private static final int RECORD_TYPE_MISS = 2;

    private View v;

    /*通话记录列表*/
    private ArrayList<TWRecorder> inCallRecordList = new ArrayList<>();
    private ArrayList<TWRecorder> outCallRecordList = new ArrayList<>();
    private ArrayList<TWRecorder> missCallRecordList = new ArrayList<>();

    private ImageView iv_in_list;
    private ImageView iv_out_list;
    private ImageView iv_miss_list;
    private ImageView iv_delete_recorder;
    private RelativeLayout container_phone_book;

    /*当前选中的通话记录类型*/
    private int recordType;

    private RecyclerView rv_recorder;
    private CallRecordAdapter callRecordAdapter;

    private OnClickListener onClickListener ;

    public interface OnClickListener{
        void onClick_callrecordFragment(int id);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
//        v = inflater.inflate(R.layout.fragment_call_records,container,false);
        v = inflater.inflate(R.layout.fragment_call_records2,container,false);
        return v;
    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        iv_in_list = (ImageView) v.findViewById(R.id.iv_in_list);
        iv_out_list = (ImageView) v.findViewById(R.id.iv_out_list);
        iv_miss_list = (ImageView) v.findViewById(R.id.iv_miss_list);
        iv_delete_recorder = (ImageView) v.findViewById(R.id.iv_delete_recorder);
        rv_recorder = (RecyclerView) v.findViewById(R.id.rv_recorder);
//        container_phone_book = (RelativeLayout) v.findViewById(R.id.container_phone_book);

//        iv_in_list.setOnClickListener(this);
//        iv_out_list.setOnClickListener(this);
//        iv_miss_list.setOnClickListener(this);
        iv_delete_recorder.setOnClickListener(this);
        container_phone_book.setOnClickListener(this);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        rv_recorder.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        callRecordAdapter = new CallRecordAdapter(getActivity(),inCallRecordList);
        rv_recorder.setAdapter(callRecordAdapter);
        rv_recorder.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider, DividerItem.VERTICAL_LIST));
        rv_recorder.setItemAnimator(new DefaultItemAnimator());
        callRecordAdapter.setOnItemClickListener(this);
        callRecordAdapter.setOnItemLongClickListener(this);
        rv_recorder.setFocusable(false);

//        updateLeftButtonState(RECORD_TYPE_IN);
    }

    @Override
    public void initData(){
        mPresenter.getCallRecord();
    }

    @Override
    public void onClick(View view){
        switch(view.getId()){
            case R.id.iv_in_list:{
                recordType = RECORD_TYPE_IN;
                callRecordAdapter.setRecordList(inCallRecordList);
//                updateLeftButtonState(recordType);
                break;
            }
            case R.id.iv_out_list:{
                recordType = RECORD_TYPE_OUT;
                callRecordAdapter.setRecordList(outCallRecordList);
//                updateLeftButtonState(recordType);
                break;
            }
            case R.id.iv_miss_list:{
                recordType = RECORD_TYPE_MISS;
                callRecordAdapter.setRecordList(missCallRecordList);
//                updateLeftButtonState(recordType);
                break;
            }
           case R.id.container_phone_book1:{
                onClickListener.onClick_callrecordFragment(R.id.container_phone_book1);
                break;
            }
            case R.id.iv_delete_recorder:{
                String dialogTitle = getString(R.string.remove_calllog);

                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
                builder.setIcon(R.drawable.ic_dialog_remove);
                builder.setTitle(dialogTitle);
                builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog,int whichButton){
                        inCallRecordList.clear();
                        outCallRecordList.clear();
                        missCallRecordList.clear();
                        mPresenter.deleteCallRecord();
                        callRecordAdapter.notifyDataSetChanged();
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
        }
    }

    @Override
    public void onItemClick(int position){
        TWRecorder twRecorder;
        switch(recordType){
            case RECORD_TYPE_IN:{
                twRecorder = inCallRecordList.get(position);
                break;
            }
            case RECORD_TYPE_OUT:{
                twRecorder = outCallRecordList.get(position);
                break;
            }
            case RECORD_TYPE_MISS:{
                twRecorder = missCallRecordList.get(position);
                break;
            }
            default:{
                twRecorder = null;
                break;
            }
        }

        if(twRecorder != null){
            String dialogTitle = TextUtils.isEmpty(twRecorder.getRecorderName()) ? twRecorder.getRecorderNumber() :
                    twRecorder.getRecorderNumber();
            ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_call,dialogTitle,"",
                    twRecorder.getRecorderNumber(),0);
        }
    }

    @Override
    public void onLongClick(int position){

    }

    @Override
    public void onClearCallRecord(){
        super.onClearCallRecord();
        inCallRecordList.clear();
        outCallRecordList.clear();
        missCallRecordList.clear();
    }

    @Override
    public void onInCallRecord(String callName,String callNumber){
        super.onInCallRecord(callName,callNumber);
        inCallRecordList.add(0,new TWRecorder(callName,callNumber,RECORD_TYPE_IN));
        callRecordAdapter.notifyDataSetChanged();
    }



    @Override
    public void onOutCallRecord(String callName,String callNumber){
        super.onOutCallRecord(callName,callNumber);
        outCallRecordList.add(0,new TWRecorder(callName,callNumber,RECORD_TYPE_OUT));
        callRecordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onMissCallRecord(String callName,String callNumber){
        super.onMissCallRecord(callName,callNumber);
        missCallRecordList.add(0,new TWRecorder(callName,callNumber,RECORD_TYPE_MISS));
        callRecordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            inCallRecordList.clear();
            outCallRecordList.clear();
            missCallRecordList.clear();
            callRecordAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        super.onDeviceHFPInfo(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            inCallRecordList.clear();
            outCallRecordList.clear();
            missCallRecordList.clear();
            callRecordAdapter.notifyDataSetChanged();
            
        }
    }

//    private void updateLeftButtonState(int position){
//        clearLeftButtonState();
//        switch(position){
//            case RECORD_TYPE_IN:{
//                iv_in_list.getBackground().setLevel(1);
//                break;
//            }
//            case RECORD_TYPE_OUT:{


//                iv_out_list.getBackground().setLevel(1);
//                break;
//            }
//            case RECORD_TYPE_MISS:{
//                iv_miss_list.getBackground().setLevel(1);
//                break;
//            }
//        }
//
//    }

//    private void clearLeftButtonState(){
//        iv_in_list.getBackground().setLevel(0);
//        iv_out_list.getBackground().setLevel(0);
//        iv_miss_list.getBackground().setLevel(0);
//        iv_delete_recorder.getBackground().setLevel(0);
//    }

}
