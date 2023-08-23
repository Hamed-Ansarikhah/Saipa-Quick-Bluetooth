package com.tw.bt.widget;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Handler;

import com.eckom.xtlibrary.twproject.bt.presenter.BTPresenter;
import com.tw.bt.utils.LogUtil;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;

import com.tw.bt.R;

/**
 * 通话悬浮框
 */
public class CallingView {

    private static final String TAG = "CallingView";

    private Context mContext;

    private WindowManager mWindowManager;
    private LayoutParams mLayoutParams;

    private View mView;
    public boolean isShow = false;

    private float startX = 0, startY = 0;
    private float startRawX = 0, startRawY = 0;

    private double stateHeight;

    private SharedPreferences mSharedPreferences;

    public CallingView(Context context, final BTPresenter presenter) {
        this.mContext = context;
        mSharedPreferences = mContext.getSharedPreferences(TAG, Context.MODE_PRIVATE);
        mWindowManager = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        int viewW = mContext.getResources().getDimensionPixelSize(R.dimen.calling_view_width);
        int viewH = mContext.getResources().getDimensionPixelSize(R.dimen.calling_view_height);
        int ly[] = new int[]{viewW, viewH};
        mLayoutParams = new LayoutParams(ly[0], ly[1], 0, 0, LayoutParams.TYPE_PHONE,
                LayoutParams.FLAG_NOT_TOUCH_MODAL | LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.RGBA_8888);
        mLayoutParams.gravity = Gravity.TOP | Gravity.LEFT;
        stateHeight = Math.ceil(25 * mContext.getResources().getDisplayMetrics().density);
        mView = ((LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.calling,
                null);
        mView.findViewById(R.id.calling_voice).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.switchVoice();
            }
        });
        mView.findViewById(R.id.calling_hung).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.hungUp();
            }
        });
        mView.findViewById(R.id.calling_dial).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.showBTUI();
            }
        });
        // 来电时：挂断第三方来电，通话中时：挂断正在通话中的一方
        mView.findViewById(R.id.iv_off3).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View arg0) {
                presenter.hungUp2();
                mView.findViewById(R.id.ll_incalling2).setVisibility(View.GONE);
                mView.findViewById(R.id.ll_incalling1).setVisibility(View.VISIBLE);
            }
        });

        // 来电时：保持当前通话并接听等待来电， 通话中时：切换第三方通话
        mView.findViewById(R.id.iv_on_in_change3).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View arg0) {
                presenter.answer2OrSwitchCall();
                // mView.findViewById(R.id.iv_on_in_change3).getBackground().setLevel(1);
                lockCallOffButton();
            }
        });
        initLayoutParamsXY(ly);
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
        LogUtil.d(TAG, "CallingView");
    }

    private void updateIconViewPosition(float x, float y) {
        mLayoutParams.x = (int) x;
        mLayoutParams.y = (int) y;
        mSharedPreferences.edit().putInt("CallingViewX", (int) x).apply();
        mSharedPreferences.edit().putInt("CallingViewY", (int) y).apply();
        mWindowManager.updateViewLayout(mView, mLayoutParams);
    }

    private void initLayoutParamsXY(int ly[]) {
        int x = mSharedPreferences.getInt("CallingViewX", -1);
        int y = mSharedPreferences.getInt("CallingViewY", -1);
        if (x != -1) {
            mLayoutParams.x = x;
        } else {
            mLayoutParams.x = (mWindowManager.getDefaultDisplay().getWidth() - ly[0]) / 2;
        }

        if (y != -1) {
            mLayoutParams.y = y;
        }
    }

    public void show() {
        if (mView.getParent() == null) {
            isShow = true;
            mWindowManager.addView(mView, mLayoutParams);
        }
    }

    public void hide() {
        if (isShow) {
            mWindowManager.removeView(mView);
            isShow = false;
        }
    }

    public View getView() {
        return mView;
    }

    private void lockCallOffButton() {
        if (mView == null) {
            return;
        }
        mView.findViewById(R.id.iv_off3).setEnabled(false);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mView.findViewById(R.id.iv_off3).setEnabled(true);
            }
        }, 500);
    }
}
