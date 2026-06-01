package edu.polytech.filrouge_tp3;

import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import org.osmdroid.util.GeoPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

public abstract class Issue implements Parcelable,IssueObservable {
        private String title;
        private boolean resolved = false;
        private transient android.graphics.Bitmap customBitmap;
        private final List<IssueObserver> observers = new ArrayList<>();

        private String pictureName;
        private String description;
        private int imageResource;
        private float priority;
        private boolean existance = false;
        private GeoPoint geolocation;
        private String reporterNumber = "Non renseigné";




    public String getReporterNumber() { return reporterNumber; }
    public android.graphics.Bitmap getCustomBitmap() {
        return this.customBitmap;
    }

    public void setCustomBitmap(android.graphics.Bitmap customBitmap) {
        this.customBitmap = customBitmap;
    }
    public void setReporterNumber(String reporterNumber) { this.reporterNumber = reporterNumber; }
    public void setPriority(float priority) {
        this.priority = priority;
        for (IssueObserver observer : new ArrayList<>(observers)) {
            observer.onPriorityChanged(this);
        }
    }
    protected Issue(String title, String description, int imageResource, float priority, boolean existance, GeoPoint geolocalisation) {
            this.title = title;
            this.description = description;
            this.imageResource = imageResource;
            this.priority = priority;
            this.existance = existance;
            this.geolocation = geolocalisation;

        }

        protected Issue(Parcel in) {
            title = in.readString();
            description = in.readString();
            imageResource = in.readInt();
            priority = in.readFloat();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                existance = in.readBoolean();
            }
            double lat = in.readDouble();
            double lon = in.readDouble();
            geolocation = new GeoPoint(lat, lon);
            reporterNumber = in.readString();
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(title);
            dest.writeString(description);
            dest.writeInt(imageResource);
            dest.writeFloat(priority);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                dest.writeBoolean(existance);
            }
            dest.writeDouble(geolocation.getLatitude());
            dest.writeDouble(geolocation.getLongitude());
            dest.writeString(reporterNumber);
        }

        public String getPicturePath() {
        return pictureName;
        }

        public void setPicturePath(String picturePath) {
        this.pictureName = picturePath;
        }
        public GeoPoint getGeolocation() { return geolocation; }
        public void setGeolocation(GeoPoint geolocation) { this.geolocation = geolocation; }

        @Override
        public int describeContents() { return 0; }

        public abstract String getSafetyProtocol();

        public abstract int getImageResource();
        public String getPictureName() {
        return pictureName;
        }

        public void setPictureName(String pictureName) {
        this.pictureName = pictureName;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public float getPriority() { return priority; }

        public boolean getExistance() {return existance;}
    @Override
    public void addObserver(IssueObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(IssueObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IssueObserver observer : new ArrayList<>(observers)) {
            observer.onStatusChanged(this);
        }
    }


    public boolean isResolved() {
        return resolved;
    }

    public void markAsResolved() {
        this.resolved = true;
        notifyObservers();
    }
    }
