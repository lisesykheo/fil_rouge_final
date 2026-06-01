package edu.polytech.filrouge_tp3;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class IssueRepository {

    private static volatile IssueRepository instance;
    private final List<Issue> issues = new ArrayList<>();

    private IssueRepository() {
        issues.add(new AutreIssue("Bouchon massif", "Ralentissement de 5km...", R.drawable.arbre, 1.0f, false, new GeoPoint(43.610, 7.070)));
        issues.add(new ChantierIssue("Travaux de nuit", "Peinture au sol en cours...", R.drawable.arbre, 4.0f, false, new GeoPoint(43.611, 7.071)));
        issues.add(new AutreIssue("Panne de signalisation", "Feux tricolores HS...", R.drawable.arbre, 0.0f, false, new GeoPoint(43.612, 7.072)));
        issues.add(new AutreIssue("Brouillard givrant", "Visibilité inférieure...", R.drawable.arbre, 2.0f, false, new GeoPoint(43.613, 7.073)));
        issues.add(new AutreIssue("Inondation chaussée", "Forte pluie...", R.drawable.arbre, 1.0f, false, new GeoPoint(43.614, 7.074)));
        issues.add(new AutreIssue("Présence de verglas", "Pont suspendu glissant...", R.drawable.arbre, 3.0f, false, new GeoPoint(43.615, 7.075)));
        issues.add(new DechetIssue("Véhicule en panne", "Voiture sur la bande...", R.drawable.arbre, 0.0f, false, new GeoPoint(43.616, 7.076)));
    }

    public static IssueRepository getInstance() {
        if (instance == null) {
            synchronized (IssueRepository.class) {
                if (instance == null) {
                    instance = new IssueRepository();
                }
            }
        }
        return instance;
    }

    public List<Issue> getIssues() { return issues; }

    public void addIssue(Issue issue) { issues.add(issue); }

    public void removeIssue(Issue issue) { issues.remove(issue); }
}