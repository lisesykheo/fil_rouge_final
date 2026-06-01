package edu.polytech.filrouge_tp3;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;

public class IssueController {
    private IssueManager model;

    public IssueController(IssueManager model) {
        this.model = model;
    }

    public void controlMarker(Issue issue, Marker marker) {
        marker.setDraggable(true);
        marker.setOnMarkerDragListener(new Marker.OnMarkerDragListener() {
            @Override public void onMarkerDragEnd(Marker marker) {
                model.setLocation(issue, (GeoPoint) marker.getPosition());
            }
            @Override public void onMarkerDrag(Marker marker) {}
            @Override public void onMarkerDragStart(Marker marker) {}
        });
    }
}