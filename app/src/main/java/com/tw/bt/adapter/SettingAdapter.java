package com.tw.bt.adapter;

import java.util.ArrayList;
import java.util.List;

import com.eckom.xtlibrary.twproject.bt.bean.DeviceSetting;
import com.tw.bt.R;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class SettingAdapter extends RecyclerView.Adapter<SettingAdapter.SettingViewHolder>{

    private Context mContext;
    private List<DeviceSetting> dataList = new ArrayList<>();

    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    public SettingAdapter(Context context,List<DeviceSetting> deviceSettingList){
        this.mContext = context;
        dataList = deviceSettingList;
    }

    @Override
    public SettingViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new SettingViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_setting,parent,false));
    }

    @Override
    public void onBindViewHolder(SettingViewHolder holder,final int position){
        holder.tv_title.setText(dataList.get(position).getTitle());
        holder.tv_Value.setText(dataList.get(position).getValue());

        switch(dataList.get(position).getItemType()){
            case 0:{
                holder.iv_more.setImageResource(R.drawable.more);
                break;
            }
            case 1:{
                holder.iv_more.setImageResource(R.drawable.ic_bt_info);
                break;
            }
        }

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
    }

    @Override
    public int getItemCount(){
        return dataList.size();
    }

    class SettingViewHolder extends RecyclerView.ViewHolder{
        private TextView tv_title;
        private TextView tv_Value;
        private ImageView iv_more;

        SettingViewHolder(View view){
            super(view);
            tv_title = (TextView) view.findViewById(R.id.tv_title);
            tv_Value = (TextView) view.findViewById(R.id.tv_value);
            iv_more = (ImageView) view.findViewById(R.id.iv_more);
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

    public List<DeviceSetting> getDataList(){
        return dataList;
    }
}
