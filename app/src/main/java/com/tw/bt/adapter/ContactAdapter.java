package com.tw.bt.adapter;

import java.util.ArrayList;
import java.util.List;

import com.eckom.xtlibrary.twproject.bt.bean.TWContact;
import com.tw.bt.R;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder>{

    private Context mContext;
    private List<TWContact> dataList = new ArrayList<>();

    private OnItemClickListener onItemClickListener;
    private OnItemLongClickListener onItemLongClickListener;
    private OnCollectClickListener onCollectClickListener;

    private boolean showFavorite = true;

    public ContactAdapter(Context context,List<TWContact> twContactList){
        this.mContext = context;
        dataList = twContactList;
    }

    @Override
    public ContactViewHolder onCreateViewHolder(ViewGroup parent,int viewType){
        return new ContactViewHolder(LayoutInflater.from(mContext).inflate(R.layout.item_contact,parent,false));
    }

    @Override
    public void onBindViewHolder(ContactViewHolder holder,final int position){
        holder.tv_contact_name.setText(dataList.get(position).getContactName());
        holder.tv_contact_number.setText(dataList.get(position).getContactNumber());
        TWContact twContact = dataList.get(position);
        if(twContact != null){
            if(!TextUtils.isEmpty(twContact.getContactName())){
                holder.tv_contact_name.setText(twContact.getContactName());
                holder.tv_contact_number.setText(twContact.getContactNumber());
                holder.tv_contact_number.setVisibility(View.VISIBLE);
            }else{
                holder.tv_contact_name.setText(twContact.getContactNumber());
                holder.tv_contact_number.setVisibility(View.INVISIBLE);
            }

            if(showFavorite){
                holder.iv_collect.setVisibility(View.VISIBLE);
            }else{
                holder.iv_collect.setVisibility(View.GONE);
            }

            if(twContact.isFavorite()){
                holder.iv_collect.setSelected(true);
            }else{
                holder.iv_collect.setSelected(false);
            }
        }

        holder.itemView.setOnClickListener(new OnClickListener(){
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

        holder.iv_collect.setOnClickListener(new OnClickListener(){
            @Override
            public void onClick(View view){
                if(onCollectClickListener != null){
                    onCollectClickListener.onCollectClick(position);
                }
            }
        });
    }

    @Override
    public int getItemCount(){
        return dataList.size();
    }

    class ContactViewHolder extends RecyclerView.ViewHolder{
        private TextView tv_contact_name;
        private TextView tv_contact_number;
        private ImageView iv_collect;

        ContactViewHolder(View view){
            super(view);
            tv_contact_name = (TextView) view.findViewById(R.id.tv_contact_name);
            tv_contact_number = (TextView) view.findViewById(R.id.tv_contact_number);
            iv_collect = (ImageView) view.findViewById(R.id.iv_collect);
        }
    }

    public interface OnItemClickListener{
        void onItemClick(int position);
    }

    public interface OnItemLongClickListener{
        void onLongClick(int position);
    }

    public interface OnCollectClickListener{
        void onCollectClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener){
        this.onItemClickListener = onItemClickListener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener onItemLongClickListener){
        this.onItemLongClickListener = onItemLongClickListener;
    }

    public void setOnCollectClickListener(OnCollectClickListener onCollectClickListener){
        this.onCollectClickListener = onCollectClickListener;
    }

    public void setDataList(List<TWContact> dataList){
        this.dataList = dataList;
        notifyDataSetChanged();
    }

    public List<TWContact> getDataList(){
        return dataList;
    }

    public void setShowFavorite(boolean showFavorite){
        this.showFavorite = showFavorite;
    }
}
