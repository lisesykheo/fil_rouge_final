package edu.polytech.filrouge_tp3;

import org.osmdroid.util.GeoPoint;

public interface AccidentFactory {
    Issue createArbre(String title, String desc, GeoPoint pos, float priority);
    Issue createDebris(String title, String desc, GeoPoint pos, float priority);
    Issue createChantier(String title, String desc, GeoPoint pos, float priority);
    Issue createDechet(String title, String desc, GeoPoint pos, float priority);
    Issue createAutre(String title, String desc, GeoPoint pos, float priority);

}
