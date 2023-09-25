package com.tw.bt.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class IndexLetter extends View {

    private static final String TAG = "IndexLetter";

    private String[] letters = { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q",
            "R", "S", "T", "U", "V", "W", "X", "Y", "Z" };

    private TextPaint textPaint;// 文本画笔
    private int everyWidth;// 每一个字母单元格的宽度
    private int length;// words长度，
    private int everyHeight;// 每一个字母单元格的高度
    private Rect rect;// 矩形
    private int index = -1;// 用于touchEvent中记录点击的是哪个字幕

    public IndexLetter(Context context) {
        this(context, null);
    }

    public IndexLetter(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IndexLetter(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaint();
    }

    private void initPaint() {// 初始化文本画笔
        textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(14);
        rect = new Rect();

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
        case MotionEvent.ACTION_DOWN | MotionEvent.ACTION_MOVE:
            index = (int) (event.getY() / everyHeight);
            if (letterListener != null && index >= 0 && index < letters.length) {
                letterListener.setIndexPressWord(letters[index]);
            }
            invalidate();
            break;
        case MotionEvent.ACTION_UP:
            // index = -1;
            invalidate();
            break;
        default:
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        initHeight();
        for (int i = 0; i < length; i++) {
            String word = letters[i];
            textPaint.getTextBounds(word, 0, 1, rect);
            int width = rect.width();
            int height = rect.height();
            if (index == i) {
                textPaint.setColor(Color.argb(0xff, 0x2d, 0x69, 0xed));
            } else {
                textPaint.setColor(Color.WHITE);
            }
            canvas.drawText(word, everyWidth / 2 - width / 2, everyHeight * i + (everyHeight / 2 + height / 2),
                    textPaint);
        }

    }

    private void initHeight() {
        everyWidth = getWidth();
        length = letters.length;
        everyHeight = getHeight() / length;
    }

    public interface LetterListener {
        void setIndexPressWord(String letter);
    }

    private LetterListener letterListener;

    public void setLetterListener(LetterListener letterListener) {
        this.letterListener = letterListener;
    }

    public void setLetterIndex(String letter) {

        for (int i = 0; i < letters.length; i++) {
            if (TextUtils.equals(letters[i], letter)) {
                index = i;
                break;
            } else {
                index = -1;
            }
        }
        invalidate();
    }
}
