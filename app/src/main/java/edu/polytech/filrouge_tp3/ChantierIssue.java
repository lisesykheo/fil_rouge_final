package edu.polytech.filrouge_tp3;

import android.os.Parcel;
import android.os.Parcelable;

import org.osmdroid.util.GeoPoint;

public class ChantierIssue extends Issue {
    public ChantierIssue(String title, String desc, int img, float prio, boolean existance, GeoPoint geolocalisation) {
        super(title, desc, img, prio, existance,geolocalisation);
    }

    protected ChantierIssue(Parcel in) {
        super(in);
    }

    @Override
    public int getImageResource() {
        return R.drawable.ic_chantier;
    }

    @Override
    public String getSafetyProtocol() {
        return "Zone de travaux. Restez vigilant aux engins et aux trous non signalés.";
    }

    public static final Parcelable.Creator<ChantierIssue> CREATOR = new Parcelable.Creator<ChantierIssue>() {
        @Override
        public ChantierIssue createFromParcel(Parcel in) {
            return new ChantierIssue(in);
        }

        @Override
        public ChantierIssue[] newArray(int size) {
            return new ChantierIssue[size];
        }
    };
}