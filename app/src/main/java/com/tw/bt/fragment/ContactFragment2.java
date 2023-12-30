package com.tw.bt.fragment;

import static android.content.Context.INPUT_METHOD_SERVICE;

import android.app.AlertDialog;
import android.content.Context;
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

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eckom.xtlibrary.twproject.bt.bean.TWContact;
import com.eckom.xtlibrary.twproject.bt.bean.TWRecorder;
import com.eckom.xtlibrary.twproject.bt.broadcast.BroadcastManager;
import com.eckom.xtlibrary.twproject.bt.btUtils.CommonData;
import com.eckom.xtlibrary.twproject.bt.btUtils.PinyinConv;
import com.eckom.xtlibrary.twproject.fragment.BaseBTFragment;
import com.tw.bt.ATBluetoothActivity;
import com.tw.bt.R;
import com.tw.bt.adapter.CallRecordAdapter2;
import com.tw.bt.adapter.ContactAdapter2;
import com.tw.bt.adapter.ContactAdapter2.OnCollectClickListener;
import com.tw.bt.adapter.ContactAdapter2.OnItemLongClickListener;
import com.tw.bt.utils.BroadcastUtils;
import com.tw.bt.widget.IndexLetter;
import com.tw.bt.widget.IndexLetter.LetterListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ContactFragment2 extends BaseBTFragment implements OnClickListener,
        OnItemLongClickListener, OnCollectClickListener {

    public static final String TAG = "ContactFragment";

    /*通信录类型*/
    private static final int CONTACT_TYPE_PHONE = 0;
    private static final int CONTACT_TYPE_SIM = 1;
    private static final int CONTACT_TYPE_ALL = 2;
    private static final int CONTACT_TYPE_COLLECTION = 3;

    private View v;

    //    private ImageView iv_contact_list;
//    private ImageView iv_collect_list;
    private ImageView iv_download;
    private ImageView iv_delete_contact;
    //    private ImageView iv_back_delete;
    private ImageView iv_back_pb;
    private ImageView iv_delete_contact_one;
    private ImageView iv_search_pb;
    private ImageView iv_done_searchmode;
    private RelativeLayout container_call_record;
    private RelativeLayout container_phone_book;
    private ImageView iv_call_pb;
    private EditText edit_query;
    private ProgressBar pb_load;

    private RecyclerView rv_contact;
    private IndexLetter view_letter_index;
    private ContactAdapter2 contactAdapter;

    private ContactFilter contactFilter = null;
    private CallRecordFilter callRecordFilter = null;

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
    private ArrayList<TWRecorder> queryRecordList = new ArrayList<>();

    private int leftSelectPos = -1;
    private int contactType = 0;//当前通讯录类型

    private boolean showFavorite = false;//是否显示收藏列表，如果显示收藏列表，则不显示SIM卡联系人
    private boolean showFastScrollView = false;//是否列表显示快速滑动条
    private OnClickListener onClickListener;

    final int TAB1 = 1;
    final int TAB2 = 2;

    int selectedTab = TAB1;


    //========================================callRecordData=======================================
    private ArrayList<TWRecorder> callRecordList = new ArrayList<>();
    private CallRecordAdapter2 callRecordAdapter;
    /*通话记录类型*/
    private static final int RECORD_TYPE_IN = 0;
    private static final int RECORD_TYPE_OUT = 1;
    private static final int RECORD_TYPE_MISS = 2;


    public interface OnClickListener {
        void onClick_contactFragment(int id);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.onClickListener = onClickListener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
//        v = inflater.inflate(R.layout.fragment_phone_book,container,false);
        v = inflater.inflate(R.layout.fragment_phone_book2, container, false);
        Log.i(TAG, "onCreateView: " + callRecordList.size());
        return v;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Log.i(TAG, "onAttach: " + callRecordList.size());
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.i(TAG, "onViewCreated: " + callRecordList.size());
    }


    @Override
    public void onStart() {
        super.onStart();
        Log.i(TAG, "onStart: " + callRecordList.size());
        BroadcastUtils.sendStatusBarBroadcast(getActivity(), "title_bt_phonebook", -1);

    }

    @Override
    public void onStop() {
        super.onStop();
        Log.i(TAG, "onStop: " + callRecordList.size());
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.i(TAG, "onPause: " + callRecordList.size());
//        callRecordList.clear();
        if (commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START) {
            mPresenter.cancelDownloadContact();
            commonData.mDownLoadState = CommonData.DOWNLOAD_TYPE_IDLE;
        }
        mPresenter.saveCollectContact(collectDataList);
    }

    @Override
    public String initFragmentTag() {

        return TAG;
    }

    @Override
    public void initView(View v) {

//        iv_contact_list = (ImageView) v.findViewById(R.id.iv_contact_list);
//        iv_collect_list = (ImageView) v.findViewById(R.id.iv_collect_list);
        iv_download = (ImageView) v.findViewById(R.id.iv_download);
        iv_delete_contact = (ImageView) v.findViewById(R.id.iv_delete_contact);
        iv_delete_contact_one = (ImageView) v.findViewById(R.id.iv_delete_contact_one);
//        iv_back_delete = (ImageView) v.findViewById(R.id.iv_back_delete);
        iv_back_pb = (ImageView) v.findViewById(R.id.iv_back_pb);
        iv_search_pb = (ImageView) v.findViewById(R.id.iv_search_pb);
        iv_done_searchmode = (ImageView) v.findViewById(R.id.iv_done_searchmode);
        container_call_record = (RelativeLayout) v.findViewById(R.id.container_call_record);
        container_phone_book = (RelativeLayout) v.findViewById(R.id.container_phone_book1);
        iv_call_pb = (ImageView) v.findViewById(R.id.iv_call_pb);
        edit_query = (EditText) v.findViewById(R.id.edit_query);
        rv_contact = (RecyclerView) v.findViewById(R.id.rv_contact);
        view_letter_index = (IndexLetter) v.findViewById(R.id.view_letter_index);
        pb_load = (ProgressBar) v.findViewById(R.id.pb_load);
        rl_search = (RelativeLayout) v.findViewById(R.id.rl_search);

//        layoutManager = new LinearLayoutManager(getActivity());
        layoutManager = new GridLayoutManager(getActivity(), 1);
//        layoutManager.setAutoMeasureEnabled(false);
//        layoutManager.onMeasure();
//        Log.i(TAG, "initView" + layoutManager.isAutoMeasureEnabled());
        rv_contact.setLayoutManager(layoutManager);
        layoutManager.setOrientation(RecyclerView.VERTICAL);


        contactAdapter = new ContactAdapter2(phoneBookList, getActivity());
        //========================================callRecordData=======================================
        callRecordAdapter = new CallRecordAdapter2(getActivity(), callRecordList);
        //=============================================================================================

        rv_contact.setAdapter(contactAdapter);
//        rv_contact.addItemDecoration(new DividerItem(getActivity(),R.drawable.t_list_divider, DividerItem.VERTICAL_LIST));
        rv_contact.setItemAnimator(new DefaultItemAnimator());
        contactAdapter.setOnItemLongClickListener(this);
        contactAdapter.setOnCollectClickListener(this);
        rv_contact.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == 2) {
                    switch (selectedTab) {
                        case TAB1:
                            contactAdapter.resetSelection();
                            break;
                        case TAB2:
                            callRecordAdapter.resetSelection();
                            break;
                    }
                }
                try {
                    if (layoutManager != null) {
                        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
                        String pin = contactAdapter.getDataList().get(position).getContactPin();
                        if (TextUtils.isEmpty(pin) || pin.length() < 1) {
                            return;
                        }
                        view_letter_index.setLetterIndex(pin.substring(0, 1));
                    }
                } catch (Exception e) {
                    Log.e(TAG, "onScrollStateChanged: " + e.getMessage());
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });

//        iv_contact_list.setOnClickListener(this);
//        iv_collect_list.setOnClickListener(this);
        iv_download.setOnClickListener(this);
        iv_delete_contact.setOnClickListener(this);
        iv_delete_contact_one.setOnClickListener(this);
//        iv_back_delete.setOnClickListener(this);
        iv_back_pb.setOnClickListener(this);
        iv_search_pb.setOnClickListener(this);
        iv_done_searchmode.setOnClickListener(this);
        container_call_record.setOnClickListener(this);
        container_phone_book.setOnClickListener(this);
        iv_call_pb.setOnClickListener(this);

        edit_query.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                switch (selectedTab) {
                    case TAB1:
                        if ((contactFilter != null) && (contactFilter.getStatus() != AsyncTask.Status.FINISHED)) {
                            contactFilter.cancel(true);
                        }

                        edit_query.setSelection(s.length());// 将光标移至文字末尾
                        if (!TextUtils.isEmpty(s)) {
//                    iv_back_delete.setVisibility(View.VISIBLE);
                            contactFilter = (ContactFilter) new ContactFilter().execute(s);
                        }
                        break;
                    case TAB2:
                        if ((callRecordFilter != null) && (callRecordFilter.getStatus() != AsyncTask.Status.FINISHED)) {
                            callRecordFilter.cancel(true);
                        }

                        edit_query.setSelection(s.length());// 将光标移至文字末尾
                        if (!TextUtils.isEmpty(s)) {
//                    iv_back_delete.setVisibility(View.VISIBLE);
                            callRecordFilter = (CallRecordFilter) new CallRecordFilter().execute(s);
                        }
                        break;
                }

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (TextUtils.isEmpty(s)) {
//                    iv_back_delete.setVisibility(View.GONE);
                    switch (selectedTab) {
                        case TAB1: {
                            contactAdapter.setDataList(phoneBookList);
                            contactAdapter.notifyDataSetChanged();
                            break;
                        }
                        case TAB2: {
                            callRecordAdapter.setRecordList(callRecordList);
                            callRecordAdapter.notifyDataSetChanged();
                            break;
                        }

                    }

                }
            }
        });

        view_letter_index.setLetterListener(new LetterListener() {
            @Override
            public void setIndexPressWord(String letter) {
                scrollToLetterIndex(letter);
            }
        });

//        updateLeftButtonState(0);


    }

    @Override
    public void initData() {
        showFavorite = getResources().getBoolean(R.bool.show_favorite_list);
        showFastScrollView = getResources().getBoolean(R.bool.show_fast_scroll_view);
//        contactAdapter.setShowFavorite(showFavorite);
//        iv_collect_list.setImageResource(showFavorite ? R.drawable.pb_favorite : R.drawable.pb_sim);
        view_letter_index.setVisibility(showFastScrollView ? View.VISIBLE : View.GONE);

        if (commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT) {
            if (commonData.allDataList.isEmpty()) {
                mPresenter.getContact();
                mPresenter.getCollectContact();
            } else {
                phoneBookList = commonData.phoneBookList;
                simDataList = commonData.simDataList;
                allDataList = commonData.allDataList;
                collectDataList.clear();
                if (showFavorite) {
                    collectDataList.addAll(commonData.collectDataList);
                } else {
                    collectDataList.addAll(commonData.simDataList);
                }
                contactAdapter.setDataList(allDataList);
                contactAdapter.notifyDataSetChanged();
            }
        }


        //========================================callRecordData=======================================
        if (commonData.inCallRecordList.isEmpty() &&commonData.outCallRecordList.isEmpty() &&commonData.missCallRecordList.isEmpty()) {
            mPresenter.getCallRecord();
        }else {
            callRecordList.clear();
            callRecordList.addAll(commonData.inCallRecordList);
            callRecordList.addAll(commonData.outCallRecordList);
            callRecordList.addAll(commonData.missCallRecordList);
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_search_pb: {
                contactType = CONTACT_TYPE_PHONE;
//                if(leftSelectPos == 0){
                showTrEdit();
//                }else{
//                    hideTrEdit();
//                }
//                contactAdapter.setDataList(phoneBookList);
                break;
            }
            case R.id.iv_done_searchmode: {
                showInputMethod(false);
                break;
            }
            case R.id.iv_collect_list: {
                if (!showFavorite) {
                    contactType = CONTACT_TYPE_SIM;
                } else {
                    contactType = CONTACT_TYPE_COLLECTION;
                }
                if (leftSelectPos == 1) {
                    showTrEdit();
                } else {
                    hideTrEdit();
                }
                contactAdapter.setDataList(showFavorite ? collectDataList : simDataList);
//                updateLeftButtonState(1);
                break;
            }
            case R.id.iv_download: {
                String dialogMessage = getString(R.string.download_pb_phone);
                String dialogTitle = getString(R.string.download_pb_phone_title);
                switch (contactType) {

                    case CONTACT_TYPE_PHONE:

                        ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_pb_phone, dialogTitle, dialogMessage
                                , "", 2);
                        break;
                    case CONTACT_TYPE_SIM:
                        ((ATBluetoothActivity) getActivity()).showDialog(R.drawable.ic_dialog_pb_sim, dialogTitle,
                                dialogMessage, "", 3);
                        break;
                }
                break;
            }
            case R.id.iv_delete_contact: {

                String dialogTitle = "";
                DialogInterface.OnClickListener onClick = null;
                switch (selectedTab) {
                    case TAB1:
                        dialogTitle = getString(R.string.remove_pb_phone);
                        onClick = new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                collectDataList.clear();
                                mPresenter.saveCollectContact(collectDataList);
                                phoneBookList.clear();
                                mPresenter.deleteContact();
                                contactAdapter.setDataList(phoneBookList);
                                contactAdapter.notifyDataSetChanged();
                            }
                        };
                        break;
                    case TAB2:
                        dialogTitle = getString(R.string.remove_call_records);
                        onClick = new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
//                                collectDataList.clear();
//                                mPresenter.saveCollectContact(collectDataList);
                                callRecordList.clear();
                                mPresenter.deleteCallRecord();
                                callRecordAdapter.setRecordList(callRecordList);
                                callRecordAdapter.notifyDataSetChanged();
                            }
                        };
                        break;
                }

                if (onClick != null) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.AlertDialogCustom);
                    builder.setIcon(R.drawable.ic_dialog_remove);
                    builder.setTitle(dialogTitle);
                    builder.setPositiveButton(R.string.alert_dialog_ok, onClick);
                    builder.setNegativeButton(R.string.alert_dialog_cancel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                        }
                    });
                    builder.show();
                }
                break;
            }
//            case R.id.iv_back_delete:{
//                String str = edit_query.getText().toString();
//                if(str.length() > 0){
//                    edit_query.setText(str.substring(0,str.length() - 1));
//                    queryStr = edit_query.getText().toString();
//                }
//                break;
//            }
            case R.id.iv_back_pb: {
                onClickListener.onClick_contactFragment(R.id.iv_back_pb);
                break;
            }
            case R.id.iv_delete_contact_one: {
                int selectedItem = -1;
                switch (selectedTab) {
                    case TAB1:
                        selectedItem = contactAdapter.getSelectedDevice();
                        if (selectedItem >= 0) {
//                            collectDataList.remove(selectedItem);
//                            mPresenter.saveCollectContact(collectDataList);
                            phoneBookList.remove(selectedItem);
                            contactAdapter.setDataList(phoneBookList);
                            contactAdapter.notifyDataSetChanged();
                        }

                        break;
                    case TAB2:
                        selectedItem = callRecordAdapter.getSelectedDevice();
                        if (selectedItem >= 0) {
                            callRecordList.remove(selectedItem);
                            callRecordAdapter.setRecordList(callRecordList);
                            callRecordAdapter.notifyDataSetChanged();
                        }
                        break;
                }
                break;
            }
            case R.id.container_call_record: {
//                onClickListener.onClick_contactFragment(R.id.container_call_record);

                changeTab(TAB2);
                break;
            }
            case R.id.container_phone_book1: {
//                onClickListener.onClick_contactFragment(R.id.container_call_record);

                changeTab(TAB1);
                break;
            }
            case R.id.iv_call_pb: {
                int selectedDevice = -1;
                String contactNumber = null;

                switch (selectedTab) {
                    case TAB1:
                        selectedDevice = contactAdapter.getSelectedDevice();
                        if (selectedDevice >= 0) {
                            TWContact twContact = contactAdapter.getDataList().get(contactAdapter.getSelectedDevice());
                            contactNumber = twContact.getContactNumber();
                        }
                        break;
                    case TAB2:

                        selectedDevice = callRecordAdapter.getSelectedDevice();
                        if (selectedDevice >= 0) {
                            TWRecorder twRecorder = callRecordAdapter.getDataList().get(callRecordAdapter.getSelectedDevice());
                            contactNumber = twRecorder.getRecorderNumber();
                        }

                        break;
                }


                if (selectedDevice >= 0 && contactNumber != null) {

                    ((ATBluetoothActivity) getActivity()).callOut(contactNumber);
                }


                break;
            }
        }
    }

    private void changeTab(int tab) {
        switch (tab) {
            case TAB1:
                selectedTab = TAB1;
                rv_contact.setAdapter(contactAdapter);
                container_phone_book.setBackgroundResource(R.drawable.phonebook_tab_pressed);
                container_call_record.setBackgroundResource(R.drawable.selector_phonebook_tab);

//                layoutManager = new GridLayoutManager(getActivity(), 1);
                rv_contact.setLayoutManager(new GridLayoutManager(getActivity(), 1));
                break;
            case TAB2:
                selectedTab = TAB2;
                rv_contact.setAdapter(callRecordAdapter);
                container_phone_book.setBackgroundResource(R.drawable.selector_phonebook_tab);
                container_call_record.setBackgroundResource(R.drawable.phonebook_tab_pressed);

                rv_contact.setLayoutManager(new GridLayoutManager(getActivity(), 2));

                break;
        }
    }

    @Override
    public void onPhoneBookData(String contactName, String contactNumber) {
        super.onPhoneBookData(contactName, contactNumber);
        TWContact book = new TWContact(contactName, contactNumber, PinyinConv.cn2py(contactName));

        if (commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START) {

            if (getActivity() != null) {
                ((ATBluetoothActivity) getActivity()).showTip(phoneBookList.size() + " " + getString(R.string.record));
            }
        }

        if (!phoneBookList.contains(book)) {
            phoneBookList.add(book);
        }

        if (contactType == CONTACT_TYPE_PHONE) {
            contactAdapter.setDataList(phoneBookList);
            contactAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onSIMData(String contactName, String contactNumber) {
        super.onSIMData(contactName, contactNumber);

        TWContact book = new TWContact(contactName, contactNumber, PinyinConv.cn2py(contactName));

        if (commonData.mDownLoadState == CommonData.DOWNLOAD_TYPE_START) {
            if (!simDataList.contains(book)) {
                simDataList.add(book);
            }
            if (getActivity() != null) {
                ((ATBluetoothActivity) getActivity()).showTip(simDataList.size() + " " + getString(R.string.record));
            }
        }
        if (contactType == CONTACT_TYPE_SIM) {
            contactAdapter.setDataList(simDataList);
            contactAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onContactDownLoadState(int state) {
        super.onContactDownLoadState(state);
        if (commonData.mDownLoadState != CommonData.DOWNLOAD_TYPE_START) {
            switch (contactType) {
                case CONTACT_TYPE_PHONE:
                    if (getActivity() != null) {
                        ((ATBluetoothActivity) getActivity()).showTip(getString(R.string.total) + " " + phoneBookList.size() + " " + getString(R.string.record));
                        ((ATBluetoothActivity) getActivity()).hideTipDelay(2000);
                    }
                    if ((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)) {
                        mSort.cancel(true);
                    }
                    mSort = (SortContact) new SortContact().execute();
                    break;
                case CONTACT_TYPE_SIM:
                    if (getActivity() != null) {
                        ((ATBluetoothActivity) getActivity()).showTip(getString(R.string.total) + " " + simDataList.size() + " " + getString(R.string.record));
                        ((ATBluetoothActivity) getActivity()).hideTipDelay(2000);
                    }
                    if ((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)) {
                        mSort.cancel(true);
                    }
                    mSort = (SortContact) new SortContact().execute();
                    break;
            }
        }
    }

    @Override
    public void onBtContactData(ArrayList<TWContact> twContactList) {
        super.onBtContactData(twContactList);
        phoneBookList.clear();
        phoneBookList.addAll(twContactList);
        contactAdapter.setDataList(twContactList);
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onFavoriteContactData(ArrayList<TWContact> twContactList) {
        super.onFavoriteContactData(twContactList);
        collectDataList.clear();
        collectDataList.addAll(twContactList);

        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onCheckFavoriteStateCompleted() {
        super.onCheckFavoriteStateCompleted();
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void clearSimData() {
        super.clearSimData();
        simDataList.clear();
    }

    @Override
    public void onDeviceHFP(int connectState) {
        super.onDeviceHFP(connectState);
        if (commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT) {
            if (commonData.mCurrentMac != null) {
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
    public void onDeviceHFPInfo(int connectState) {
        super.onDeviceHFPInfo(connectState);
        if (commonData.mCurrentHFP != CommonData.CONNECT_STATE_CONNECT) {
            phoneBookList.clear();
            simDataList.clear();
            allDataList.clear();
            contactAdapter.notifyDataSetChanged();
        }

    }

//    private void updateLeftButtonState(int position){
//        clearLeftButtonState();
//        leftSelectPos = position;
//        switch(position){
//            case 0:{
////                iv_contact_list.getBackground().setLevel(1);
//                break;
//            }
//            case 1:{
////                iv_collect_list.getBackground().setLevel(1);
//                break;
//            }
//        }
//
//    }
//
//    private void clearLeftButtonState(){
////        iv_collect_list.getBackground().setLevel(0);
////        iv_contact_list.getBackground().setLevel(0);
//        iv_download.getBackground().setLevel(0);
//        iv_delete_contact.getBackground().setLevel(0);
//    }


    @Override
    public void onLongClick(int position) {

    }

    @Override
    public void onCollectClick(int position) {
        TWContact twContact = contactAdapter.getDataList().get(position);
        int index = phoneBookList.indexOf(twContact);
        boolean favorite = twContact.isFavorite();
        twContact.setFavorite(!favorite);
        mPresenter.updateContact(twContact);

        // 同步更新列表
        if (twContact.isFavorite()) {
            collectDataList.add(twContact);
        } else {
            collectDataList.remove(twContact);
            if (index > -1 && index < phoneBookList.size()) {
                phoneBookList.get(index).setFavorite(false);
            }
        }
        //每次点击收藏就保存
        mPresenter.saveCollectContact(collectDataList);
        contactAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        callRecordList.clear();
        if ((mSort != null) && (mSort.getStatus() != AsyncTask.Status.FINISHED)) {
            mSort.cancel(true);
            mSort = null;
        }
        if ((contactFilter != null) && (contactFilter.getStatus() != AsyncTask.Status.FINISHED)) {
            contactFilter.cancel(true);
            contactFilter = null;
        }
        if ((callRecordFilter != null) && (callRecordFilter.getStatus() != AsyncTask.Status.FINISHED)) {
            callRecordFilter.cancel(true);
            callRecordFilter = null;
        }
    }

    private class SortContact extends AsyncTask<Void, Void, ArrayList<TWContact>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected ArrayList<TWContact> doInBackground(Void... params) {
            if (isCancelled()) {
                return null;
            }
            ArrayList<TWContact> list = new ArrayList<>();
            switch (contactType) {
                case CONTACT_TYPE_PHONE:
                    list = phoneBookList;
                    break;
                case CONTACT_TYPE_SIM:
                    list = simDataList;
                    break;
            }
            Collections.sort(list, new Comparator<TWContact>() {
                @Override
                public int compare(TWContact twContact, TWContact t1) {
                    return (twContact).getContactPin().compareTo((t1).getContactPin());
                }
            });
            return list;
        }

        @Override
        protected void onPostExecute(ArrayList<TWContact> result) {
            if (result == null) {
                return;
            }

            mPresenter.saveContact(result);
            if ((commonData.mCurrentHFP == CommonData.CONNECT_STATE_CONNECT) && (commonData.mCurrentMac != null)) {
                getActivity().sendBroadcast(new Intent(BroadcastManager.YZS_SYNC_CONTACTS).putExtra("mac",
                        commonData.mCurrentMac));
            }
            contactAdapter.notifyDataSetChanged();

        }
    }

    private class ContactFilter extends AsyncTask<CharSequence, Void, ArrayList<TWContact>> {
        @Override
        protected ArrayList<TWContact> doInBackground(CharSequence... params) {
            if (isCancelled())
                return null;
            ArrayList<TWContact> twContacts = new ArrayList<TWContact>();
            CharSequence prefix = params[0];
            if ((prefix != null) && (prefix.length() > 0)) {
                String prefixString = prefix.toString().toUpperCase();

                ArrayList<TWContact> contactList = null;
                switch (contactType) {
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
                for (int i = 0; i < count; i++) {
                    TWContact twContact = contactList.get(i);
                    if ((twContact.getContactNumber() != null) && twContact.getContactNumber().contains(prefixString)) {
                        twContacts.add(twContact);
                    } else if ((twContact.getContactName() != null) && (twContact.getContactName().contains(prefixString) || twContact.getContactName().toUpperCase().contains(prefixString))) {
                        twContacts.add(twContact);
                    } else if ((twContact.getContactPin() != null) && twContact.getContactPin().contains(prefixString)) {
                        twContacts.add(twContact);
                    }
                }
            }
            return twContacts;
        }

        @Override
        protected void onPostExecute(ArrayList<TWContact> result) {
            if (result == null)
                return;

            if (queryDataList != null) {
                queryDataList.clear();
            }
            queryDataList = result;
            contactAdapter.setDataList(queryDataList);
            contactAdapter.notifyDataSetChanged();

        }
    }

    private class CallRecordFilter extends AsyncTask<CharSequence, Void, ArrayList<TWRecorder>> {
        @Override
        protected ArrayList<TWRecorder> doInBackground(CharSequence... params) {
            if (isCancelled())
                return null;
            ArrayList<TWRecorder> twRecords = new ArrayList<TWRecorder>();
            CharSequence prefix = params[0];
            if ((prefix != null) && (prefix.length() > 0)) {
                String prefixString = prefix.toString().toUpperCase();

                ArrayList<TWRecorder> recordList = null;

                recordList = callRecordList;

                int count = recordList.size();
                for (int i = 0; i < count; i++) {
                    TWRecorder twRecorder = recordList.get(i);
                    if ((twRecorder.getRecorderNumber() != null) && twRecorder.getRecorderNumber().contains(prefixString)) {
                        twRecords.add(twRecorder);
                    } else if ((twRecorder.getRecorderName() != null) && (twRecorder.getRecorderName().contains(prefixString) || twRecorder.getRecorderName().toUpperCase().contains(prefixString))) {
                        twRecords.add(twRecorder);
                    }
                }
            }
            return twRecords;
        }

        @Override
        protected void onPostExecute(ArrayList<TWRecorder> result) {
            if (result == null)
                return;

            if (queryRecordList != null) {
                queryRecordList.clear();
            }
            queryRecordList = result;
            callRecordAdapter.setRecordList(queryRecordList);
            callRecordAdapter.notifyDataSetChanged();

        }
    }


    private void scrollToLetterIndex(String letter) {
        for (int i = 0; i < contactAdapter.getDataList().size(); i++) {
            TWContact twContact = contactAdapter.getDataList().get(i);

            String contactPin = contactAdapter.getDataList().get(i).getContactPin();
            if (TextUtils.isEmpty(contactPin)) {
                return;
            }
            String substring = contactAdapter.getDataList().get(i).getContactPin().substring(0, 1);
            if (substring.equals(letter) && contactAdapter.getDataList().size() >= i) {

                int firstItem = layoutManager.findFirstVisibleItemPosition();
                int lastItem = layoutManager.findLastVisibleItemPosition();
                if (i <= firstItem) {
                    rv_contact.scrollToPosition(i);
                } else if (i <= lastItem) {
                    int top = rv_contact.getChildAt(i - firstItem).getTop();
                    rv_contact.scrollBy(0, top);
                } else {
                    rv_contact.scrollToPosition(i);
                }
                break;
            }
        }
    }

    private void showTrEdit() {
        if (rl_search.getVisibility() == View.VISIBLE) {
            hideTrEdit();
            iv_search_pb.setImageResource(R.drawable.ic_search);
        } else {
            rl_search.setVisibility(View.VISIBLE);
            edit_query.requestFocus();
            showInputMethod(true);
            iv_search_pb.setImageResource(R.drawable.contact);
        }
    }

    private void hideTrEdit() {
        showInputMethod(false);
        edit_query.setText("");
        rl_search.setVisibility(View.GONE);
    }

    private void showInputMethod(boolean s) {
        if (s) {
            ((InputMethodManager) mContext.getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(edit_query, 0);
        } else {
            if (getActivity().getCurrentFocus() != null) {
                ((InputMethodManager) mContext.getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.i(TAG, "onResume: " + callRecordList.size());
    }


    //========================================callRecordData=======================================
    @Override
    public void onInCallRecord(String callName, String callNumber) {
        super.onInCallRecord(callName, callNumber);

//        callRecordList.add(0, new TWRecorder(callName, callNumber, RECORD_TYPE_IN));
//        callRecordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onOutCallRecord(String callName, String callNumber) {
        super.onOutCallRecord(callName, callNumber);
//        callRecordList.add(0, new TWRecorder(callName, callNumber, RECORD_TYPE_OUT));
//        callRecordAdapter.notifyDataSetChanged();
    }

    @Override
    public void onMissCallRecord(String callName, String callNumber) {
        super.onMissCallRecord(callName, callNumber);
//        callRecordList.add(0, new TWRecorder(callName, callNumber, RECORD_TYPE_MISS));
//        callRecordAdapter.notifyDataSetChanged();
    }

    public void resetState() {
//        changeTab(TAB1);
        if (rl_search != null) {
            if (rl_search.getVisibility() == View.VISIBLE) {
                hideTrEdit();
                iv_search_pb.setImageResource(R.drawable.ic_search);
            }
        }
    }
}
