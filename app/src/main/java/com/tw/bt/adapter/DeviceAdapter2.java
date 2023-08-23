package com.tw.bt.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.tw.bt.R;

import java.util.ArrayList;
import java.util.List;

public class DeviceAdapter2 extends RecyclerView.Adapter<DeviceAdapter2.CallRecordersViewHolder>{

    private static final String TAG = "DeviceAdapter2";

    public int selectedDevice = -1 ;
    private Context mContext;
    private List<TWDevice> dataList = new ArrayList<>();

    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    private String mCurrentMac;

    public DeviceAdapter2(Context context, List<TWDevice> twDeviceList){
        this.mContext = context;
        dataList = twDeviceList;
    }

    public int getSelectedDevice() {
        return selectedDevice;
    }

    public void setSelectedDevice(int selectedDevice) {
        this.selectedDevice = selectedDevice;
    }

    @Override
    public CallRecordersViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new CallRecordersViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_device2,parent,false));
    }

    @Override
    public void onBindViewHolder(final CallRecordersViewHolder holder,final int position){
        holder.tv_device_name.setText(dataList.get(position).getDeviceName());
        holder.tv_device_number.setText(dataList.get(position).getDeviceMac());
//        holder.tv_connect_state.setVisibility(View.GONE);
//        holder.iv_connect_state.setImageResource(R.drawable.bt);
        if(onItemClickListener != null){
            holder.listitem_back.setOnClickListener(new View.OnClickListener(){
                @Override
                public void onClick(View view){
                    setSelectedDevice(position);
                    onItemClickListener.onItemClick(position);

                    notifyDataSetChanged();
                }
            });

            holder.btn_remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onItemClickListener.onDeleteClick(position);
                }
            });
        }
        if(onItemLongClickListener != null){
            holder.itemView.setOnLongClickListener(new View.OnLongClickListener(){
                @Override
                public boolean onLongClick(View view){
                    onItemLongClickListener.onLongClick(position);
                    return true;
                }
            });
        }

        TWDevice pairDevice = dataList.get(position);

        if(pairDevice != null){

            if(position==selectedDevice){
                holder.listitem_back.setBackgroundResource(R.drawable.btn_2_pressed2);
            }else{
                holder.listitem_back.setBackgroundResource(R.drawable.selector_btn2);
            }

            if(!TextUtils.isEmpty(pairDevice.getDeviceName())){
                holder.tv_device_name.setText(pairDevice.getDeviceName());
            }else{
                holder.tv_device_name.setText(pairDevice.getDeviceMac());
            }
            holder.tv_id.setText(position+1+"");
            holder.tv_device_number.setVisibility(View.INVISIBLE);
            if(TextUtils.equals(pairDevice.getDeviceMac(),mCurrentMac)){
                holder.tv_connect_state.setText(R.string.status_connected);
//                holder.iv_connect_state.setVisibility(View.VISIBLE);
            }else{
                holder.tv_connect_state.setText(R.string.status_disconnected);
//                holder.iv_connect_state.setVisibility(View.INVISIBLE);
            }
        }
    }

    @Override
    public int getItemCount(){
        return dataList.size();
    }

    class CallRecordersViewHolder extends RecyclerView.ViewHolder{
        private TextView tv_device_name;
        private TextView tv_device_number;
        private TextView tv_connect_state;
        private TextView tv_id;
        private Button btn_remove;
        private LinearLayout listitem_back;
//        private ImageView iv_connect_state;

        CallRecordersViewHolder(View view){
            super(view);
            tv_device_name = (TextView) view.findViewById(R.id.tv_device_name);
            tv_device_number = (TextView) view.findViewById(R.id.tv_device_mac);
            tv_connect_state = (TextView) view.findViewById(R.id.tv_connect_state);
            tv_id = (TextView) view.findViewById(R.id.tv_id);
            btn_remove = (Button) view.findViewById(R.id.btn_remove);
            listitem_back = (LinearLayout) view.findViewById(R.id.listitem_back);
//            iv_connect_state = (ImageView) view.findViewById(R.id.iv_connect_state);
        }
    }

    public interface OnItemClickListener{
        void onItemClick(int position);
        void onDeleteClick(int position);
    }

    public interface OnItemLongClickListener{
        void onLongClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener){
        this.onItemClickListener = onItemClickListener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener onItemLongClickListener){
        this.onItemLongClickListener = onItemLongClickListener;
    }

    public void setCurrentMac(String mCurrentMac){
        this.mCurrentMac = mCurrentMac;
        notifyDataSetChanged();
    }

    public void setDataList(List<TWDevice> dataList){
        this.dataList = dataList;
        notifyDataSetChanged();

    }


    public void appendSearchList(List<TWDevice> dataList){
        List<TWDevice> oldList = this.dataList;

        if(oldList.size()==0){
            oldList.addAll(dataList);
        }else{
            boolean Equality = false ;
            for(TWDevice newDevice:dataList) {
                for(TWDevice oldDevice:oldList){
                    if (oldDevice.getDeviceMac().equals(newDevice.getDeviceMac()) ) {
                        Equality = true;
                    }
                }
                if(!Equality){
                    this.dataList.add(newDevice);
                }
            }
        }


        notifyDataSetChanged();
    }

    public List<TWDevice> getDataList(){
        return dataList;
    }
}
