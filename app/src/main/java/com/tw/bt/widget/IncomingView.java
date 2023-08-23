package com.tw.bt.widget;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;

import com.eckom.xtlibrary.twproject.bt.presenter.BTPresenter;
import com.tw.bt.utils.LogUtil;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.TextView;

import com.tw.bt.R;

/**
 * 来电悬浮框
 */
public class IncomingView {

    private static final String TAG = "IncomingView";

    private Context mContext;

    private WindowManager mWindowManager;
    private LayoutParams mLayoutParams;

    private View mView;
    private TextView mIncomingText;

    private boolean isShow = false;

    private float startX = 0, startY = 0;
    private float startRawX = 0, startRawY = 0;

    private double stateHeight;

    private SharedPreferences mSharedPreferences;

    public IncomingView(Context context, final BTPresenter presenter) {
        this.mContext = context;

        mSharedPreferences = mContext.getSharedPreferences(TAG, Context.MODE_PRIVATE);

        mView = ((LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.incoming,
                null);
        mWindowManager = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        int viewW = mContext.getResources().getDimensionPixelSize(R.dimen.incoming_view_width);
        int viewH = mContext.getResources().getDimensionPixelSize(R.dimen.incoming_view_height);
        int ly[] = new int[]{viewW, viewH};
        mLayoutParams = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, LayoutParams.TYPE_PHONE,
                LayoutParams.FLAG_NOT_TOUCH_MODAL | LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.RGBA_8888);
        initLayoutParamsXY(ly);
        mLayoutParams.gravity = Gravity.TOP | Gravity.LEFT;
        stateHeight = Math.ceil(25 * mContext.getResources().getDisplayMetrics().density);
        mIncomingText = (TextView) mView.findViewById(R.id.incoming);
        mIncomingText = (TextView) mView.findViewById(R.id.incoming);
        mView.findViewById(R.id.answering).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.answer();
                hide();
            }
        });
        mView.findViewById(R.id.reject).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.reject();
                hide();
            }
        });
        mView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                float rawX = event.getRawX();
                float rawY = (float) (event.getRawY() - stateHeight);
                int sumX = (int) (rawX - startRawX);
                int sumY = (int) (event.getRawY() - startRawY);
                switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX = event.getX();
                    startY = event.getY();
                    mWindowManager.updateViewLayout(mView, mLayoutParams);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (sumX < -10 || sumX > 10 || sumY < -10 || sumY > 10) {
                        updateIconViewPosition(rawX - startX, rawY - startY);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    break;

                default:
                    break;
                }

                return true;
            }
        });
    }

    private void updateIconViewPosition(float x, float y) {
        mLayoutParams.x = (int) x;
        mLayoutParams.y = (int) y;
        mSharedPreferences.edit().putInt("IncomingViewX", (int) x).apply();
        mSharedPreferences.edit().putInt("IncomingViewY", (int) y).apply();
        mWindowManager.updateViewLayout(mView, mLayoutParams);
    }

    private void initLayoutParamsXY(int ly[]) {
        int x = mSharedPreferences.getInt("IncomingViewX", -1);
        int y = mSharedPreferences.getInt("IncomingViewY", -1);
        LogUtil.v(TAG, x + "");
        LogUtil.v(TAG, y + "");
        if (x != -1) {
            mLayoutParams.x = x;
        } else {
            mLayoutParams.x = (mWindowManager.getDefaultDisplay().getWidth() - ly[0]) / 2;
        }

        if (y != -1) {
            mLayoutParams.y = y;
        }

    }

    public void show(boolean visible, String mCallName, String mCallNumber) {
        if (!isShow) {
            isShow = true;
            if (visible) {
                mIncomingText.setVisibility(View.VISIBLE);
                if ((mCallName != null) && (mCallName.length() != 0)) {
                    mIncomingText.setText(mCallName);
                } else {
                    mIncomingText.setText(mCallNumber);
                }
            } else {
                mIncomingText.setVisibility(View.INVISIBLE);
            }
            mWindowManager.addView(mView, mLayoutParams);
        }
    }

    public void hide() {
        if (isShow) {
            mWindowManager.removeView(mView);
            isShow = false;
        }
    }
}
