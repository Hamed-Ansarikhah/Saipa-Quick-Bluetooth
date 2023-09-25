package com.tw.bt.utils;

import android.util.Log;

import java.util.Arrays;
import java.util.List;

public class LogUtil {

    private static boolean debug = true;

    private static List<String> tagList = Arrays.asList("BasePresenter","SettingFragment","ServicePresenter");

    public static void v(String tag, String msg) {
        if (debugOpen(tag)) {
            Log.v(tag, msg);
        }
    }

    public static void d(String tag, String msg) {
        if (debugOpen(tag)) {
            Log.d(tag, msg);

        }
    }

    public static void i(String tag, String msg) {
        if (debugOpen(tag)) {
            Log.i(tag, msg);
        }
    }

    public static void w(String tag, String msg) {
        if (debugOpen(tag)) {
            Log.w(tag, msg);
        }
    }

    public static void e(String tag, String msg) {
        if (debugOpen(tag)) {
            Log.e(tag, msg);
        }
    }

    private static boolean debugOpen(String tag) {
        if (!debug) {
            return false;
        }
        if (tagList.isEmpty()) {
            return true;
        } else if (tagList.contains(tag)) {
            return true;
        }

        return false;
    }

}
