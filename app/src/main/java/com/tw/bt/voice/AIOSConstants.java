package com.tw.bt.voice;

public class AIOSConstants {

    public static class ReceiveAction{
        public static final String AIOS_BT_STATUS_REQ = "action.adapter.status.request";
        public static final String AIOS_INCOMING_ACCEPT = "action.intent.AIOS_ACCEPT";
        public static final String AIOS_INCOMING_REJECT = "action.intent.AIOS_REJECT";
        public static final String AIOS_OUTGOING_DIAL = "action.intent.AIOS_DIAL";
        public static final String AIOS_SWITCH_VOICE = "action.intent.AIOS_SWITCH_VOICE";
        public static final String AIOS_MUTE_VOICE = "action.intent.AIOS_MUTE_VOICE";
    }

    public static class SendAction{
        public static final String AIOS_INCOMING_RINGING = "action.bt.AIOS_INCOMING_RINGING";
        public static final String AIOS_INCOMING_OFFHOOK = "action.bt.AIOS_INCOMING_OFFHOOK";
        public static final String AIOS_INCOMING_IDLE = "action.bt.AIOS_INCOMING_IDLE";
        public static final String AIOS_OUTGOING_RINGING = "action.bt.AIOS_OUTGOING_RINGING";
        public static final String AIOS_OUTGOING_OFFHOOK = "action.bt.AIOS_OUTGOING_OFFHOOK";
        public static final String AIOS_OUTGOING_IDLE = "action.bt.AIOS_OUTGOING_IDLE";
        public static final String AIOS_BTSTATE_CONNECTED = "com.android.bt.connected";
        public static final String AIOS_BTSTATE_DISCONNECTED = "com.android.bt.disconnected";
        public static final String AIOS_BT_CONTACTS_SYNC_SUCCESS = "com.aispeech.action.CONTACTS_SYNC_SUCCESS";
        public static final String AIOS_BT_CONTACTS_SYNC_FAILED = "com.aispeech.action.CONTACTS_SYNC_FAILED";
    }
}
