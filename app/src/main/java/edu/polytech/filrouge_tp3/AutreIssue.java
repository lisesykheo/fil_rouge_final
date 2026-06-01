package edu.polytech.filrouge_tp3;

import android.os.Parcel;
import android.os.Parcelable;

import org.osmdroid.util.GeoPoint;

public class AutreIssue extends Issue {
    public AutreIssue(String title, String desc, int img, float prio, boolean existance, GeoPoint geolocalisation) {
        super(title, desc, img, prio, existance,geolocalisation);
    }

    protected AutreIssue(Parcel in) {
        super(in);
    }


    @Override
    public int getImageResource() {
        return R.drawable.ic_autre;
    }
    @Override
    public String getSafetyProtocol() {
        return "Restez à distance de sécurité en attendant l'évaluation par nos services.";
    }

    public static final Parcelable.Creator<AutreIssue> CREATOR = new Parcelable.Creator<AutreIssue>() {
        @Override
        public AutreIssue createFromParcel(Parcel in) {
            return new AutreIssue(in);
        }

        @Override
        public AutreIssue[] newArray(int size) {
            return new AutreIssue[size];
        }
    };
}
