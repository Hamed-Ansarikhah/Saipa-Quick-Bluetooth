package com.tw.bt.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

import java.util.Locale;

public class FontTextView extends androidx.appcompat.widget.AppCompatTextView {

    String path ;
    public FontTextView(Context context) {
        super(context);
        if(Locale.getDefault().getLanguage().equalsIgnoreCase("fa")) {
            Typeface face = Typeface.createFromAsset(context.getAssets(), "vazir2.ttf");
            this.setTypeface(face);
        }
    }

    public FontTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        if(Locale.getDefault().getLanguage().equalsIgnoreCase("fa")) {
            Typeface face = Typeface.createFromAsset(context.getAssets(), "vazir2.ttf");
            this.setTypeface(face);
        }
    }

    public FontTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        if(Locale.getDefault().getLanguage().equalsIgnoreCase("fa")) {
            Typeface face = Typeface.createFromAsset(context.getAssets(), "vazir2.ttf");
            this.setTypeface(face);
        }
    }

    protected void onDraw (Canvas canvas) {
        super.onDraw(canvas);


    }

}