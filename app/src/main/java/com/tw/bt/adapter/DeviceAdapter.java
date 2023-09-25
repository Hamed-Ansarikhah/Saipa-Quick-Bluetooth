package com.tw.bt.adapter;

import java.util.ArrayList;
import java.util.List;

import com.eckom.xtlibrary.twproject.bt.bean.TWDevice;
import com.tw.bt.R;

import android.content.Context;
import android.text.TextUtils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.CallRecordersViewHolder>{

    private static final String TAG = "DeviceAdapter";

    private Context mContext;
    private List<TWDevice> dataList = new ArrayList<>();

    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    private String mCurrentMac;

    public DeviceAdapter(Context context,List<TWDevice> twDeviceList){
        this.mContext = context;
        dataList = twDeviceList;
    }

    @Override
    public CallRecordersViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new CallRecordersViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_device,parent,false));
    }

    @Override
    public void onBindViewHolder(final CallRecordersViewHolder holder,final int position){
        holder.tv_device_name.setText(dataList.get(position).getDeviceName());
        holder.tv_device_number.setText(dataList.get(position).getDeviceMac());
        holder.tv_connect_state.setVisibility(View.GONE);
        holder.iv_connect_state.setImageResource(R.drawable.bt);
        if(onItemClickListener != null){
            holder.itemView.setOnClickListener(new View.OnClickListener(){
                @Override
                public void onClick(View view){
                    onItemClickListener.onItemClick(position);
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
            if(!TextUtils.isEmpty(pairDevice.getDeviceName())){
                holder.tv_device_name.setText(pairDevice.getDeviceName());
            }else{
                holder.tv_device_name.setText(pairDevice.getDeviceMac());
            }
            holder.tv_device_number.setVisibility(View.INVISIBLE);
            if(TextUtils.equals(pairDevice.getDeviceMac(),mCurrentMac)){
                holder.iv_connect_state.setVisibility(View.VISIBLE);
            }else{
                holder.iv_connect_state.setVisibility(View.INVISIBLE);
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
        private ImageView iv_connect_state;

        CallRecordersViewHolder(View view){
            super(view);
            tv_device_name = (TextView) view.findViewById(R.id.tv_device_name);
            tv_device_number = (TextView) view.findViewById(R.id.tv_device_mac);
            tv_connect_state = (TextView) view.findViewById(R.id.tv_connect_state);
            iv_connect_state = (ImageView) view.findViewById(R.id.iv_connect_state);
        }
    }

    public interface OnItemClickListener{
        void onItemClick(int position);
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

    public List<TWDevice> getDataList(){
        return dataList;
    }
}
