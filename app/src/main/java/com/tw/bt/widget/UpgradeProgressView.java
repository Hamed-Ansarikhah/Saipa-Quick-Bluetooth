package com.tw.bt.widget;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.tw.bt.R;

public class UpgradeProgressView {

    private static final String TAG = "UpgradeProgressView";

    private ProgressDialog mProgressDialog;
    private float mDimAmount;
    private boolean mCancellable;
    private Context mContext;

    public UpgradeProgressView(Context context) {
        mContext = context;
        mProgressDialog = new ProgressDialog(context);
    }

    public static UpgradeProgressView create(Context context) {
        return new UpgradeProgressView(context);
    }

    public UpgradeProgressView show() {
        if (mProgressDialog != null && !mProgressDialog.isShowing()) {
            mProgressDialog.show();
        }
        return this;
    }
    public void setProgress(int progress) {
    	pb_view.setProgress(progress);
    }

    public int getProgress() {
    	return pb_view.getProgress();
    }
    
    public void dismiss() {
        if (mProgressDialog != null && mProgressDialog.isShowing()) {
            mProgressDialog.dismiss();
            mProgressDialog = null;
            mContext = null;
        }
    }
    private View mView;
    private ProgressBarView pb_view;

    private class ProgressDialog extends Dialog {
        public ProgressDialog(Context context) {
            super(context);
            setOnShowListener(new OnShowListener() {
                @Override
                public void onShow(DialogInterface dialog) {
                    if (((Dialog) dialog).getWindow() != null) {
                        ((Dialog) dialog).getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    }
                }
            });
        }

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            setContentView(R.layout.layout_upgrade_progress);

            Window window = getWindow();
            if (window != null){
//                window.setBackgroundDrawable(new ColorDrawable(0));
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams layoutParams = window.getAttributes();
//                layoutParams.dimAmount = mDimAmount;
                window.setAttributes(layoutParams);
                if (!(mContext instanceof Activity)) {
                    window.setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
                }
            }
            setCanceledOnTouchOutside(false);
            setCancelable(mCancellable);
            initViews();
        }

        private void initViews() {
        	pb_view = (ProgressBarView) findViewById(R.id.pb_view);
        }
    }
}
