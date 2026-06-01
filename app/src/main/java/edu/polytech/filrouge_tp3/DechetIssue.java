package edu.polytech.filrouge_tp3;

import android.os.Parcel;
import android.os.Parcelable;

import org.osmdroid.util.GeoPoint;

public class DechetIssue extends Issue {
    public DechetIssue(String title, String desc, int img, float prio, boolean existance, GeoPoint geolocalisation) {
        super(title, desc, img, prio, existance,geolocalisation);
    }

    protected DechetIssue(Parcel in) {
        super(in);
    }

    @Override
    public int getImageResource() {
        return R.drawable.ic_dechet;
    }

    @Override
    public String getSafetyProtocol() {
        return "Dépôt sauvage. Ne pas manipuler les produits potentiellement toxiques.";
    }

    public static final Parcelable.Creator<DechetIssue> CREATOR = new Parcelable.Creator<DechetIssue>() {
        @Override
        public DechetIssue createFromParcel(Parcel in) {
            return new DechetIssue(in);
        }

        @Override
        public DechetIssue[] newArray(int size) {
            return new DechetIssue[size];
        }
    };
}