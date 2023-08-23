package com.tw.bt.fragment;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import com.eckom.xtlibrary.twproject.bt.bean.TWContact;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.bt.btUtils.PinyinConv;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.adapter.ContactAdapter;
import com.tw.bt.adapter.ContactAdapter.OnCollectClickListener;
import com.tw.bt.adapter.ContactAdapter.OnItemClickListener;
import com.tw.bt.adapter.ContactAdapter.OnItemLongClickListener;
import com.eckom.xtlibrary.twproject.bt.broadcast.BroadcastManager;
import com.tw.bt.widget.DividerItem;
import com.tw.bt.widget.IndexLetter;
import com.tw.bt.widget.IndexLetter.LetterListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import static android.content.Context.INPUT_METHOD_SERVICE;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ContactFragment extends BaseBTFragment implements OnClickListener, OnItemClickListener,
        OnItemLongClickListener, OnCollectClickListener{

    public static final String TAG = "ContactFragment";

    /*通信录类型*/
    private static final int CONTACT_TYPE_PHONE = 0;
    private static final int CONTACT_TYPE_SIM = 1;
    private static final int CONTACT_TYPE_ALL = 2;
    private static final int CONTACT_TYPE_COLLECTION = 3;

    private View v;

    private ImageView iv_contact_list;
    private ImageView iv_collect_list;
    private ImageView iv_download;
    private ImageView iv_delete_contact;
    private ImageView iv_back_delete;
    private EditText edit_query;
    private ProgressBar pb_load;

    private RecyclerView rv_contact;
    private IndexLetter view_letter_index;
    private ContactAdapter contactAdapter;

    private ContactFilter contactFilter = null;

    private String queryStr = "";
    private SortContact mSort = null;

    private LinearLayoutManager layoutManager;

    private RelativeLayout rl_search;

    /*通话记录列表*/
    private ArrayList<TWContact> phoneBookList = new ArrayList<>();
    private ArrayList<TWContact> simDataList = new ArrayList<>();
    private ArrayList<TWContact> allDataList = new ArrayList<>();
    private ArrayList<TWContact> collectDataList = new ArrayList<>();
    private ArrayList<TWContact> queryDataList = new ArrayList<>();

    private int leftSelectPos = -1;
    private int contactType = 0;//当前通讯录类型

    private boolean showFavorite = false;//是否显示收藏列表，如果显示收藏列表，则不显示SIM卡联系人
    private boolean showFastScrollView = false;//是否列表显示快速滑动条

    @Override
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle savedInstanceState){
        super.onCreateView(inflater,container,savedInstanceState);
        v = inflater.inflate(R.layout.fragment_phone_book,container,false);
        return v;
    }

    @Override
    public void onPause(){
        super.onPause();
        if(commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START){
            mPresenter.cancelDownloadContact();
            commonData.mDownLoadState = CommonData.DOWNLOAD_TYPE_IDLE;
        }
        mPresenter.saveCollectContact(collectDataList);
    }

    @Override
    public String initFragmentTag(){
        return TAG;
    }

    @Override
    public void initView(View v){
        iv_contact_list = (ImageView) v.findViewById(R.id.iv_contact_list);
        iv_collect_list = (ImageView) v.findViewById(R.id.iv_collect_list);
        iv_download = (ImageView) v.findViewById(R.id.iv_download);
        iv_delete_contact = (ImageView) v.findViewById(R.id.iv_delete_contact);
        iv_back_delete = (ImageView) v.findViewById(R.id.iv_back_delete);
        edit_query = (EditText) v.findViewById(R.id.edit_query);
        rv_contact = (RecyclerView) v.findViewById(R.id.rv_contact);
        view_letter_index = (IndexLetter) v.findViewById(R.id.view_letter_index);
        pb_load = (ProgressBar) v.findViewById(R.id.pb_load);
        rl_search = (RelativeLayout) v.findViewById(R.id.rl_search);

        layoutManager = new LinearLayoutManager(getActivity());
        rv_contact.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);
        contactAdapter = new ContactAdapter(getActivity(),phoneBookList);
        rv_contact.setAdapter(contactAdapter);
        rv_contact.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider, DividerItem.VERTICAL_LIST));
        rv_contact.setItemAnimator(new DefaultItemAnimator());
        contactAdapter.setOnItemClickListener(this);
        contactAdapter.setOnItemLongClickListener(this);
        contactAdapter.setOnCollectClickListener(this);
        rv_contact.setOnScrollListener(new RecyclerView.OnScrollListener(){
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView,int newState){
                super.onScrollStateChanged(recyclerView,newState);
                try{
                    if(layoutManager != null){
                        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
                        String pin = contactAdapter.getDataList().get(position).getContactPin();
                        if(TextUtils.isEmpty(pin) || pin.length() < 1){
                            return;
                        }
                        view_letter_index.setLetterIndex(pin.substring(0,1));
                    }
                }catch(Exception e){
                    Log.e(TAG,"onScrollStateChanged: " + e.getMessage());
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView,int dx,int dy){
                super.onScrolled(recyclerView,dx,dy);
            }
        });

        iv_contact_list.setOnClickListener(this);
        iv_collect_list.setOnClickListener(this);
        iv_download.setOnClickListener(this);
        iv_delete_contact.setOnClickListener(this);
        iv_back_delete.setOnClickListener(this);

        edit_query.addTextChangedListener(new TextWatcher(){
            @Override
            public void onTextChanged(CharSequence s,int start,int before,int count){
                if((contactFilter != null) && (contactFilter.getStatus() != AsyncTask.Status.FINISHED)){
                    contactFilter.cancel(true);
                }

                edit_query.setSelection(s.length());// 将光标移至文字末尾
                if(!TextUtils.isEmpty(s)){
                    iv_back_delete.setVisibility(View.VISIBLE);
                    contactFilter = (ContactFilter) new ContactFilter().execute(s);
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s,int start,int count,int after){
            }

            @Override
            public void afterTextChanged(Editable s){
                if(TextUtils.isEmpty(s)){
                    iv_back_delete.setVisibility(View.GONE);
                    switch(contactType){
                        case CONTACT_TYPE_PHONE:{
                            contactAdapter.setDataList(phoneBookList);
                            break;
                        }
                        case CONTACT_TYPE_SIM:{
                            contactAdapter.setDataList(simDataList);
                            break;
                        }
                        case CONTACT_TYPE_COLLECTION:{
                            contactAdapter.setDataList(collectDataList);
                            break;
                        }
                        case CONTACT_TYPE_ALL:{
                            contactAdapter.setDataList(allDataList);
                            break;
                        }
                    }
                    contactAdapter.notifyDataSetChanged();
                }
            }
        });

        view_letter_index.setLetterListener(new LetterListener(){
            @Override
            public void setIndexPressWord(String letter){
                scrollToLetterIndex(letter);
            }
        });

        updateLeftButtonState(0);
    }

    @Override
    public void initData(){
        showFavorite = getResources().getBoolean(R.bool.show_favorite_list);
        showFastScrollView = getResources().getBoolean(R.bool.show_fast_scroll_view);
        contactAdapter.setShowFavorite(showFavorite);
        iv_collect_list.setImageResource(showFavorite ? R.drawable.pb_favorite : R.drawable.pb_sim);
        view_letter_index.setVisibility(showFastScrollView ? View.VISIBLE : View.GONE);

        if(commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT){
            if(commonData.allDataList.isEmpty()){
                mPresenter.getContact();
                mPresenter.getCollectContact();
            }else{
                phoneBookList = commonData.phoneBookList;
                simDataList = commonData.simDataList;
                allDataList = commonData.allDataList;
                collectDataList.clear();
                if(showFavorite){
                    collectDataList.addAll(commonData.collectDataList);
                }else{
                    collectDataList.addAll(commonData.simDataList);
                }
                contactAdapter.setDataList(allDataList);
                contactAdapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    public void onClick(View view){
        switch(view.getId()){
            case R.id.iv_contact_list:{
                contactType = CONTACT_TYPE_PHONE;
                if(leftSelectPos == 0){
                    showTrEdit();
                }else{
                    hideTrEdit();
                }
                contactAdapter.setDataList(phoneBookList);
                updateLeftButtonState(0);
                break;
            }
            case R.id.iv_collect_list:{
                if(!showFavorite){
                    contactType = CONTACT_TYPE_SIM;
                }else {
                    contactType =CONTACT_TYPE_COLLECTION;
                }
                if(leftSelectPos == 1){
                    showTrEdit();
                }else{
                    hideTrEdit();
                }
                contactAdapter.setDataList(showFavorite ? collectDataList : simDataList);
                updateLeftButtonState(1);
                break;
            }
            case R.id.iv_download:{
                switch(contactType){
                    case CONTACT_TYPE_PHONE:
                        String dialogTitle = getString(R.string.download_pb_phone);
                        ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_pb_phone,dialogTitle,""
                                ,"",2);
                        break;
                    case CONTACT_TYPE_SIM:
                        String dialogSimTitle = getString(R.string.download_pb_sim);
                        ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_pb_sim,dialogSimTitle,
                                "","",3);
                        break;
                }
                break;
            }
            case R.id.iv_delete_contact:{
                String dialogTitle = getString(R.string.remove_pb_phone);

                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(),R.style.AlertDialogCustom);
                builder.setIcon(R.drawable.ic_dialog_remove);
                builder.setTitle(dialogTitle);
                builder.setPositiveButton(R.string.alert_dialog_ok,new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog,int whichButton){
                        collectDataList.clear();
                        mPresenter.saveCollectContact(collectDataList);
                        phoneBookList.clear();
                        mPresenter.deleteContact();
						contactAdapter.setDataList(phoneBookList);
                        contactAdapter.notifyDataSetChanged();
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
            case R.id.iv_back_delete:{
                String str = edit_query.getText().toString();
                if(str.length() > 0){
                    edit_query.setText(str.substring(0,str.length() - 1));
                    queryStr = edit_query.getText().toString();
                }
                break;
            }
        }
    }

    @Override
    public void onPhoneBookData(String contactName,String contactNumber){
        super.onPhoneBookData(contactName,contactNumber);
        TWContact book = new TWContact(contactName,contactNumber,PinyinConv.cn2py(contactName));

        if(commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START){

            if(getActivity() != null){
                ((ATBluetoothActivity) getActivity()).showTip(phoneBookList.size() + " " + getString(R.string.record));
            }
        }

        if(!phoneBookList.contains(book)){
            phoneBookList.add(book);
        }

        if(contactType == CONTACT_TYPE_PHONE){
            contactAdapter.setDataList(phoneBookList);
            contactAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onSIMData(String contactName,String contactNumber){
        super.onSIMData(contactName,contactNumber);

        TWContact book = new TWContact(contactName,contactNumber,PinyinConv.cn2py(contactName));

        if(commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START){
            if(!simDataList.contains(book)){
                simDataList.add(book);
            }
            if(getActivity() != null){
                ((ATBluetoothActivity) getActivity()).showTip(simDataList.size() + " " + getString(R.string.record));
            }
        }
        if(contactType == CONTACT_TYPE_SIM){
            contactAdapter.setDataList(simDataList);
            contactAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onContactDownLoadState(int state){
        super.onContactDownLoadState(state);
        if(commonData.mDownLoadState != CommonData.DOWNLOAD_TYPE_START){
            switch(contactType){
                case CONTACT_TYPE_PHONE:
                    if(getActivity() != null){
                        ((ATBluetoothActivity) getActivity()).showTip(getString(R.string.total) + " " + phoneBookList.size() + " " + getString(R.string.record));
                        ((ATBluetoothActivity) getActivity()).hideTipDelay(2000);
                    }
                    if((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)){
                        mSort.cancel(true);
                    }
                    mSort = (SortContact) new SortContact().execute();
                    break;
                case CONTACT_TYPE_SIM:
                    if(getActivity() != null){
                        ((ATBluetoothActivity) getActivity()).showTip(getString(R.string.total) + " " + simDataList.size() + " " + getString(R.string.record));
                        ((ATBluetoothActivity) getActivity()).hideTipDelay(2000);
                    }
                    if((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)){
                        mSort.cancel(true);
                    }
                    mSort = (SortContact) new SortContact().execute();
                    break;
            }
        }
    }

    @Override
    public void onBtContactData(ArrayList<TWContact> twContactList){
        super.onBtContactData(twContactList);
        phoneBookList.clear();
        phoneBookList.addAll(twContactList);
        contactAdapter.setDataList(twContactList);
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onFavoriteContactData(ArrayList<TWContact> twContactList){
        super.onFavoriteContactData(twContactList);
        collectDataList.clear();
        collectDataList.addAll(twContactList);

        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onCheckFavoriteStateCompleted(){
        super.onCheckFavoriteStateCompleted();
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void clearSimData(){
        super.clearSimData();
        simDataList.clear();
    }

    @Override
    public void onDeviceHFP(int connectState){
        super.onDeviceHFP(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            if(commonData.mCurrentMac != null){
                mPresenter.saveCollectContact(collectDataList);
            }
            phoneBookList.clear();
            simDataList.clear();
            allDataList.clear();
            collectDataList.clear();

            contactAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDeviceHFPInfo(int connectState){
        super.onDeviceHFPInfo(connectState);
        if(commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT){
            phoneBookList.clear();
            simDataList.clear();
            allDataList.clear();
            contactAdapter.notifyDataSetChanged();
        }

    }

    private void updateLeftButtonState(int position){
        clearLeftButtonState();
        leftSelectPos = position;
        switch(position){
            case 0:{
                iv_contact_list.getBackground().setLevel(1);
                break;
            }
            case 1:{
                iv_collect_list.getBackground().setLevel(1);
                break;
            }
        }

    }

    private void clearLeftButtonState(){
        iv_collect_list.getBackground().setLevel(0);
        iv_contact_list.getBackground().setLevel(0);
        iv_download.getBackground().setLevel(0);
        iv_delete_contact.getBackground().setLevel(0);
    }

    @Override
    public void onItemClick(int position){
        TWContact twContact = contactAdapter.getDataList().get(position);
        String dialogTitle = TextUtils.isEmpty(twContact.getContactName()) ? twContact.getContactNumber() :
                twContact.getContactName();
        ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_call,dialogTitle,"",
                twContact.getContactNumber(),1);
    }

    @Override
    public void onLongClick(int position){

    }

    @Override
    public void onCollectClick(int position){
        TWContact twContact = contactAdapter.getDataList().get(position);
        int index = phoneBookList.indexOf(twContact);
        boolean favorite = twContact.isFavorite();
        twContact.setFavorite(!favorite);
        mPresenter.updateContact(twContact);

        // 同步更新列表
        if(twContact.isFavorite()){
            collectDataList.add(twContact);
        }else{
            collectDataList.remove(twContact);
            if(index > -1 && index < phoneBookList.size()){
                phoneBookList.get(index).setFavorite(false);
            }
        }
        //每次点击收藏就保存
        mPresenter.saveCollectContact(collectDataList);
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy(){
        super.onDestroy();
        if((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)){
            mSort.cancel(true);
            mSort = null;
        }
        if((contactFilter != null) && (contactFilter.getStatus() != AsyncTask.Status.FINISHED)){
            contactFilter.cancel(true);
            contactFilter = null;
        }
    }

    private class SortContact extends AsyncTask<Void,Void,ArrayList<TWContact>>{

        @Override
        protected void onPreExecute(){
            super.onPreExecute();
        }

        @Override
        protected ArrayList<TWContact> doInBackground(Void... params){
            if(isCancelled()){
                return null;
            }
            ArrayList<TWContact> list = new ArrayList<>();
            switch(contactType){
                case CONTACT_TYPE_PHONE:
                    list = phoneBookList;
                    break;
                case CONTACT_TYPE_SIM:
                    list = simDataList;
                    break;
            }
            Collections.sort(list,new Comparator<TWContact>(){
                @Override
                public int compare(TWContact twContact,TWContact t1){
                    return (twContact).getContactPin().compareTo((t1).getContactPin());
                }
            });
            return list;
        }

        @Override
        protected void onPostExecute(ArrayList<TWContact> result){
            if(result == null){
                return;
            }

            mPresenter.saveContact(result);
            if((commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT) && (commonData.mCurrentMac != null)){
                getActivity().sendBroadcast(new Intent(BroadcastManager.YZS_SYNC_CONTACTS).putExtra("mac",
                        commonData.mCurrentMac));
            }
            contactAdapter.notifyDataSetChanged();

        }
    }

    private class ContactFilter extends AsyncTask<CharSequence,Void,ArrayList<TWContact>>{
        @Override
        protected ArrayList<TWContact> doInBackground(CharSequence... params){
            if(isCancelled())
                return null;
            ArrayList<TWContact> twContacts = new ArrayList<TWContact>();
            CharSequence prefix = params[0];
            if((prefix != null) && (prefix.length() > 0)){
                String prefixString = prefix.toString().toUpperCase();

                ArrayList<TWContact> contactList = null;
                switch(contactType){
                    case CONTACT_TYPE_PHONE:
                        contactList = phoneBookList;
                        break;
                    case CONTACT_TYPE_SIM:
                        contactList = simDataList;
                        break;
                    case CONTACT_TYPE_COLLECTION:
                        contactList = collectDataList;
                        break;
                }

                int count = contactList.size();
                for(int i = 0;i < count;i++){
                    TWContact twContact = contactList.get(i);
                    if((twContact.getContactNumber() != null) && twContact.getContactNumber().contains(prefixString)){
                        twContacts.add(twContact);
                    }else if((twContact.getContactName() != null) && (twContact.getContactName().contains(prefixString) || twContact.getContactName().toUpperCase().contains(prefixString))){
                        twContacts.add(twContact);
                    }else if((twContact.getContactPin() != null) && twContact.getContactPin().contains(prefixString)){
                        twContacts.add(twContact);
                    }
                }
            }
            return twContacts;
        }

        @Override
        protected void onPostExecute(ArrayList<TWContact> result){
            if(result == null)
                return;

            if(queryDataList != null){
                queryDataList.clear();
            }
            queryDataList = result;
            contactAdapter.setDataList(queryDataList);
            contactAdapter.notifyDataSetChanged();

        }
    }

    private void scrollToLetterIndex(String letter){
        for(int i = 0;i < contactAdapter.getDataList().size();i++){
            TWContact twContact = contactAdapter.getDataList().get(i);

            String contactPin = contactAdapter.getDataList().get(i).getContactPin();
            if(TextUtils.isEmpty(contactPin)){
                return;
            }
            String substring = contactAdapter.getDataList().get(i).getContactPin().substring(0,1);
            if(substring.equals(letter) && contactAdapter.getDataList().size() >= i){

                int firstItem = layoutManager.findFirstVisibleItemPosition();
                int lastItem = layoutManager.findLastVisibleItemPosition();
                if(i <= firstItem){
                    rv_contact.scrollToPosition(i);
                }else if(i <= lastItem){
                    int top = rv_contact.getChildAt(i - firstItem).getTop();
                    rv_contact.scrollBy(0,top);
                }else{
                    rv_contact.scrollToPosition(i);
                }
                break;
            }
        }
    }

    private void showTrEdit(){
        if(rl_search.getVisibility() == View.VISIBLE){
            hideTrEdit();
        }else{
            rl_search.setVisibility(View.VISIBLE);
            edit_query.requestFocus();
            showInputMethod(true);
        }
    }

    private void hideTrEdit(){
        showInputMethod(false);
        edit_query.setText("");
        rl_search.setVisibility(View.GONE);
    }

    private void showInputMethod(boolean s){
        if(s){
            ((InputMethodManager) mContext.getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(edit_query,0);
        }else{
            if(getActivity().getCurrentFocus() != null){
                ((InputMethodManager) mContext.getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(),InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
    }
}
