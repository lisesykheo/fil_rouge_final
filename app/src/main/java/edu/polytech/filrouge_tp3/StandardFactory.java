package edu.polytech.filrouge_tp3;

import org.osmdroid.util.GeoPoint;

public class StandardFactory implements AccidentFactory {
    @Override public Issue createArbre(String t, String d, GeoPoint pos, float priority) { return new ArbreIssue(t, d, R.drawable.arbre, priority, false, pos); }
    @Override public Issue createDebris(String t, String d,GeoPoint pos, float priority) { return new DechetIssue(t, d, R.drawable.arbre, priority, false,pos); }
    @Override public Issue createChantier(String t, String d,GeoPoint pos, float priority) { return new ChantierIssue(t, d, R.drawable.arbre, priority, false,pos); }
    @Override public Issue createDechet(String t, String d,GeoPoint pos, float priority) { return new DechetIssue(t, d, R.drawable.arbre, priority, false,pos); }
    @Override public Issue createAutre(String t, String d,GeoPoint pos, float priority) { return new AutreIssue(t, d, R.drawable.arbre, priority, false,pos); }
}
