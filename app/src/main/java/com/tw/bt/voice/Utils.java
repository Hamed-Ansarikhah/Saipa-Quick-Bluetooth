package com.tw.bt.voice;

import android.content.Context;
import android.util.Log;

import com.tw.bt.ContactCoordinateHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Utils{

    public static final boolean DEBUG = false;

    public static void e(String message) {
        if (DEBUG) {
            StackTraceElement[] traceElements = Thread.currentThread().getStackTrace();
                String tag = null;
            if (traceElements != null && traceElements.length > 4) {
                StackTraceElement traceElement = traceElements[4];
                tag = traceElement.getFileName();
            } else {
                tag = "default_tag";
            }
            Log.e(tag, generateLogcatText(message, 4, message));
        }
    }

    public static void e(String tag, String message) {
        if (DEBUG) {
            Log.e(tag, generateLogcatText(message, 4, message));
        }
    }

    public static void e(String tag, String message, Exception e) {
        if (DEBUG) {
            Log.e(tag, message, e);
        }
    }

    public static void getStackTraceString(Throwable tr) {
        if (DEBUG) {
            Log.getStackTraceString(tr);
        }
    }

    private static String generateLogcatText(String msg, int place, String message) {
        return generateLogcatText(Thread.currentThread().getStackTrace(), msg, place, message);
    }

    private static String generateLogcatText(StackTraceElement[] traceElements, String msg, int place, String message) {
        try {
            StringBuilder taskName = new StringBuilder();
            if (traceElements != null && traceElements.length > place) {
                StackTraceElement traceElement = traceElements[place];
                taskName.append("(").append(traceElement.getFileName()).append(":").append(traceElement.getLineNumber()).append(") -> ");
                taskName.append(traceElement.getMethodName()).append("() : ").append(message);
            }
            return taskName.toString();
        } catch (Throwable throwable) {
            return msg;
        }
    }

    public static String getVerName(Context context) {
        String verName = "";
        try {
            verName = context.getPackageManager().getPackageInfo(getAppPackageName(context), 0).versionName;
        } catch (Exception e) {
            e.printStackTrace();
            // Log.e("error", "获取版本失败");
        }
        return verName;
    }

    public static String getAppPackageName(Context context) {
        if (context != null) {
            return context.getPackageName();
        }
        return "";
    }


    // 压缩String
    public static String compressString(String str) throws IOException{
        if (str == null || str.length() == 0) {
            return str;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GZIPOutputStream gzip = new GZIPOutputStream(out);
        gzip.write(str.getBytes());
        gzip.close();
        return out.toString("ISO-8859-1");
    }

    // 解压缩String
    public static String uncompressString(String str) throws IOException {
        if (str == null || str.length() == 0) {
            return str;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(str.getBytes("ISO-8859-1"));
        GZIPInputStream gunzip = new GZIPInputStream(in);
        byte[] buffer = new byte[256];
        int n;
        while ((n = gunzip.read(buffer)) >= 0) {
            out.write(buffer, 0, n);
        }
        // toString()使用平台默认编码，也可以显式的指定如toString("GBK")
        return out.toString();
    }

    /**
     * 联系人列表转json Json
     * @param list      联系人列表
     * @return          Json string
     */
    public static String contactListToJson(List<ContactCoordinateHelper> list){
        if (list == null || list.size() == 0)
            return "";
        try {
            JSONArray jsonArray = new JSONArray();
            for (int i = 0; i < list.size(); i++){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("number",list.get(i).mNumber);
                jsonObject.put("name",list.get(i).mName);
                jsonArray.put(jsonObject);
            }
            return jsonArray.toString();

        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }
}
