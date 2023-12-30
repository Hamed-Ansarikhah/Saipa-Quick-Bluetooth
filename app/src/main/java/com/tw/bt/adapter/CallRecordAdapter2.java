package com.tw.bt.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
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

public class CallRecordAdapter2 extends RecyclerView.Adapter<CallRecordAdapter2.CallRecordersViewHolder>{

    private Context mContext;
    private List<TWRecorder> dataList = new ArrayList<>();

//    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;

    private final int RECORD_TYPE_IN = 0;
    private final int RECORD_TYPE_OUT = 1;
    private final int RECORD_TYPE_MISS = 2;

    private int selectedDevice = -1 ;
    List<View>itemViewList = new ArrayList<>();

    public List<TWRecorder> getDataList() {
        return dataList;
    }

    public void resetSelection() {
        selectedDevice = -1;

        for(View v:itemViewList){
            //All card color is set to colorDefault
            v.setBackgroundResource(R.drawable.selector_btn3);

            //The selected card is set to colorSelected

        }
    }

    public int getSelectedDevice() {
        return selectedDevice;
    }

    public void setSelectedDevice(int selectedDevice) {
        this.selectedDevice = selectedDevice;
    }

    public CallRecordAdapter2(Context context, List<TWRecorder> twRecorderList){
        this.mContext = context;
        dataList = twRecorderList;
    }

    @Override
    public CallRecordersViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new CallRecordersViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_call_records2, parent,
                false));
    }

    @Override
    public void onBindViewHolder(CallRecordersViewHolder holder,final int position){
        holder.tv_record_name.setText(dataList.get(position).getRecorderName());

        int pos = position ;
        TWRecorder twRecorder = dataList.get(position);

        if (!itemViewList.contains(holder.itemView)) {
            itemViewList.add(holder.itemView);
        }

        if(twRecorder != null){
            if(!TextUtils.isEmpty(twRecorder.getRecorderName())){
                holder.tv_record_name.setText(twRecorder.getRecorderName());
//                holder.tv_record_number.setText(twRecorder.getRecorderNumber());
//                holder.tv_record_number.setVisibility(View.VISIBLE);
            }else{
                holder.tv_record_name.setText(twRecorder.getRecorderNumber());
//                holder.tv_record_number.setVisibility(View.INVISIBLE);
            }
            // TODO: 2019/6/10 区分已结来电未接来电的icon
        }

        switch (twRecorder.getRecorderType()){

            case RECORD_TYPE_IN:
                holder.iv_record_type.setImageResource(R.drawable.incoming);
                break;
            case RECORD_TYPE_MISS:
                holder.iv_record_type.setImageResource(R.drawable.misscall);
                break;
            case RECORD_TYPE_OUT:
                holder.iv_record_type.setImageResource(R.drawable.calling);
                break;

        }

        holder.itemView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
//                if(onItemClickListener != null){
//                    onItemClickListener.onItemClick(position);
//                }

//                if(onItemClickListener != null){

                    setSelectedDevice(pos);

                    for(View v:itemViewList){
                        //All card color is set to colorDefault
                        v.setBackgroundResource(R.drawable.selector_btn3);

                        //The selected card is set to colorSelected

                    }
                    holder.itemView.setBackgroundResource(R.drawable.btn_2);

//                }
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

    static class CallRecordersViewHolder extends RecyclerView.ViewHolder{
        private ImageView iv_record_type;
        private TextView tv_record_name;
//        private TextView tv_record_date;
//        private TextView tv_record_time;
//        private TextView tv_record_number;

        public CallRecordersViewHolder(View view){
            super(view);
            iv_record_type = (ImageView) view.findViewById(R.id.iv_record_type);
            tv_record_name = (TextView) view.findViewById(R.id.tv_record_name);
//            tv_record_date = (TextView) view.findViewById(R.id.tv_record_date);
//            tv_record_time = (TextView) view.findViewById(R.id.tv_record_time);
//            tv_record_number = (TextView) view.findViewById(R.id.tv_record_number);
        }
    }

    public interface OnItemClickListener{
        void onItemClick(int position);
    }

    public interface OnItemLongClickListener{
        void onLongClick(int position);
    }

//    public void setOnItemClickListener(OnItemClickListener onItemClickListener){
//        this.onItemClickListener = onItemClickListener;
//    }

    public void setOnItemLongClickListener(OnItemLongClickListener onItemLongClickListener){
        this.onItemLongClickListener = onItemLongClickListener;
    }

    public void setRecordList(List<TWRecorder> deviceList){
        this.dataList = deviceList;
        notifyDataSetChanged();
    }
}
