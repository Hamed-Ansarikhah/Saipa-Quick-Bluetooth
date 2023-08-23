package com.tw.bt.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWRecorder;
import com.tw.bt.R;

import java.util.ArrayList;
import java.util.List;

public class CallRecordAdapter extends RecyclerView.Adapter<CallRecordAdapter.CallRecordersViewHolder>{

    private Context mContext;
    private List<TWRecorder> dataList = new ArrayList<>();

    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    public CallRecordAdapter(Context context,List<TWRecorder> twRecorderList){
        this.mContext = context;
        dataList = twRecorderList;
    }

    @Override
    public CallRecordersViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new CallRecordersViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_call_records,parent,
                false));
    }

    @Override
    public void onBindViewHolder(CallRecordersViewHolder holder,final int position){
        holder.tv_record_name.setText(dataList.get(position).getRecorderName());
        holder.tv_record_number.setText(dataList.get(position).getRecorderNumber());

        TWRecorder twRecorder = dataList.get(position);
        if(twRecorder != null){
            if(!TextUtils.isEmpty(twRecorder.getRecorderName())){
                holder.tv_record_name.setText(twRecorder.getRecorderName());
                holder.tv_record_number.setText(twRecorder.getRecorderNumber());
                holder.tv_record_number.setVisibility(View.VISIBLE);
            }else{
                holder.tv_record_name.setText(twRecorder.getRecorderNumber());
                holder.tv_record_number.setVisibility(View.INVISIBLE);
            }
            // TODO: 2019/6/10 区分已结来电未接来电的icon
        }

        holder.itemView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                if(onItemClickListener != null){
                    onItemClickListener.onItemClick(position);
                }
            }
        });

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener(){
            @Override
            public boolean onLongClick(View view){
                if(onItemLongClickListener != null){
                    onItemLongClickListener.onLongClick(position);
                }
                return true;
            }
        });
    }

    @Override
    public int getItemCount(){
        return dataList.size();
    }

    class CallRecordersViewHolder extends RecyclerView.ViewHolder{
        private ImageView iv_record_type;
        private TextView tv_record_name;
        private TextView tv_record_number;

        public CallRecordersViewHolder(View view){
            super(view);
            iv_record_type = (ImageView) view.findViewById(R.id.iv_record_type);
            tv_record_name = (TextView) view.findViewById(R.id.tv_record_name);
            tv_record_number = (TextView) view.findViewById(R.id.tv_record_number);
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

    public void setRecordList(List<TWRecorder> deviceList){
        this.dataList = deviceList;
        notifyDataSetChanged();
    }
}
