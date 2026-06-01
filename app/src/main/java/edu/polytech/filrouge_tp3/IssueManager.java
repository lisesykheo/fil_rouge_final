package edu.polytech.filrouge_tp3;

import java.util.Observable;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class IssueManager extends Observable implements IssueObservable {
    private List<Issue> issues = new ArrayList<>();
    private List<IssueObserver> observers = new ArrayList<>();

    public void setLocation(Issue issue, GeoPoint newPos) {
        issue.setGeolocation(newPos);
        notifyObservers();
    }

    public void addIssue(Issue issue) {
        issues.add(issue);
        notifyObservers();
    }

    public List<Issue> getIssues() { return issues; }

    @Override public void addObserver(IssueObserver o) { observers.add(o); }
    @Override public void removeObserver(IssueObserver o) { observers.remove(o); }
    @Override public void notifyObservers() {
        for (IssueObserver o : observers) o.onStatusChanged(null); // ou passer l'objet modifié
    }
}
