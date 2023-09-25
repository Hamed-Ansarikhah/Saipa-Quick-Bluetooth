package com.tw.bt;

import android.os.Parcel;
import android.os.Parcelable;

public class ContactCoordinateHelper implements Parcelable, Cloneable {

    public String mName;
    public String mNumber;

    public ContactCoordinateHelper(String name,String number) {
        mName = name;
        mNumber = number;
    }

    protected ContactCoordinateHelper(Parcel in) {
        mName = in.readString();
        mNumber = in.readString();
    }

    public static final Creator<ContactCoordinateHelper> CREATOR = new Creator<ContactCoordinateHelper>() {
        @Override
        public ContactCoordinateHelper createFromParcel(Parcel in) {
            return new ContactCoordinateHelper(in);
        }

        @Override
        public ContactCoordinateHelper[] newArray(int size) {
            return new ContactCoordinateHelper[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mName);
        dest.writeString(mNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof ContactCoordinateHelper) {
            return mNumber.equals(((ContactCoordinateHelper) o).mNumber);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return mNumber.hashCode();
    }

    @Override
    public String toString(){
        return "mName:"+mName+" mNumber:"+mNumber;
//        return super.toString();
    }
}
