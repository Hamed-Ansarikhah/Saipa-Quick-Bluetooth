package com.tw.bt.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWContact;
import com.tw.bt.R;

import java.util.ArrayList;
import java.util.List;

public class ContactAdapter2 extends RecyclerView.Adapter{

    private ArrayList<TWContact> dataSet;
    Context mContext;

//    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;
    private OnCollectClickListener onCollectClickListener;

    private int selectedDevice = -1 ;

    List<View>itemViewList = new ArrayList<>();

    public void resetSelection() {
        selectedDevice = -1;

        for(View v:itemViewList){
            //All card color is set to colorDefault
            v.setBackgroundResource(R.drawable.selector_btn3);

            //The selected card is set to colorSelected

        }
    }

    public static class ContactTypeViewHolder extends RecyclerView.ViewHolder {

        private TextView tv_contact_name;
        private TextView tv_contact_number;

        public ContactTypeViewHolder(View itemView) {
            super(itemView);

            tv_contact_name = (TextView) itemView.findViewById(R.id.tv_contact_name);
            tv_contact_number = (TextView) itemView.findViewById(R.id.tv_contact_number);
        }
    }



    public int getSelectedDevice() {
        return selectedDevice;
    }

    public void setSelectedDevice(int selectedDevice) {
        this.selectedDevice = selectedDevice;
    }


    public ContactAdapter2(ArrayList<TWContact>data, Context context) {
        this.dataSet = data;
        this.mContext = context;
    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact2, parent, false);
        return new ContactTypeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int listPosition) {
        int pos = listPosition ;

        ((ContactTypeViewHolder)holder).tv_contact_name.setText(dataSet.get(listPosition).getContactName());
        ((ContactTypeViewHolder)holder).tv_contact_number.setText(dataSet.get(listPosition).getContactNumber());
        TWContact twContact = dataSet.get(listPosition);

        if (!itemViewList.contains(((ContactTypeViewHolder)holder).itemView)) {
            itemViewList.add(((ContactTypeViewHolder) holder).itemView);
        }

        if(twContact != null){

//            if(listPosition==selectedDevice){
//                ((ContactTypeViewHolder)holder).itemView.setBackgroundResource(R.drawable.btn_2);
//            }else{
//                ((ContactTypeViewHolder)holder).itemView.setBackgroundResource(R.drawable.selector_btn3);
//            }
            if(!TextUtils.isEmpty(twContact.getContactName())){
                ((ContactTypeViewHolder)holder).tv_contact_name.setText(twContact.getContactName());
                ((ContactTypeViewHolder)holder).tv_contact_number.setText(twContact.getContactNumber());
                ((ContactTypeViewHolder)holder).tv_contact_number.setVisibility(View.VISIBLE);
            }else{
                ((ContactTypeViewHolder)holder).tv_contact_name.setText(twContact.getContactNumber());
                ((ContactTypeViewHolder)holder).tv_contact_number.setVisibility(View.INVISIBLE);
            }

        }


        ((ContactTypeViewHolder)holder).itemView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
//                if(onItemClickListener != null){

                    setSelectedDevice(pos);

                    for(View v:itemViewList){
                        //All card color is set to colorDefault
                        v.setBackgroundResource(R.drawable.selector_btn3);

                        //The selected card is set to colorSelected

                    }
                    ((ContactTypeViewHolder) holder).itemView.setBackgroundResource(R.drawable.btn_2);

//                }
            }

        });

        ((ContactTypeViewHolder)holder).itemView.setOnLongClickListener(new View.OnLongClickListener(){
            @Override
            public boolean onLongClick(View view){
//                if(onItemLongClickListener != null){
//                    onItemLongClickListener.onLongClick(listPosition);
//                }
                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataSet.size();
    }

//    public interface OnItemClickListener{
//        void onItemClick(int position);
//    }

    public interface OnItemLongClickListener{
        void onLongClick(int position);
    }

    public interface OnCollectClickListener{
        void onCollectClick(int position);
    }

//    public void setOnItemClickListener(ContactAdapter2.OnItemClickListener onItemClickListener){
//        this.onItemClickListener = onItemClickListener;
//    }

    public void setOnItemLongClickListener(OnItemLongClickListener onItemLongClickListener){
        this.onItemLongClickListener = onItemLongClickListener;
    }

    public void setOnCollectClickListener(OnCollectClickListener onCollectClickListener){
        this.onCollectClickListener = onCollectClickListener;
    }

    public void setDataList(ArrayList<TWContact> dataList){
        this.dataSet = dataList;
        notifyDataSetChanged();
    }

    public ArrayList<TWContact> getDataList(){
        return dataSet;
    }
}
