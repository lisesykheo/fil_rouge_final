package edu.polytech.filrouge_tp3;

import android.os.Parcel;
import android.os.Parcelable;
import org.osmdroid.util.GeoPoint;

public class ArbreIssue extends Issue{

    public ArbreIssue(String title, String desc, int img, float prio, boolean existance,GeoPoint geolocalisation) { super(title, desc, img, prio, existance,geolocalisation); }
    protected ArbreIssue(Parcel in) { super(in); }

    @Override
    public int getImageResource() {
        return R.drawable.arbre;
    }

    @Override
    public String getSafetyProtocol() {
        return "Attention aux chutes de branches. Balisez un périmètre de 5m.";
    }

    public static final Creator<ArbreIssue> CREATOR = new Creator<ArbreIssue>() {
        @Override public ArbreIssue createFromParcel(Parcel in) { return new ArbreIssue(in); }
        @Override public ArbreIssue[] newArray(int size) { return new ArbreIssue[size]; }
    };
}
