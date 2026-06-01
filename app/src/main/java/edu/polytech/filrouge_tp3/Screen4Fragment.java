package edu.polytech.filrouge_tp3;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;


import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;

public class Screen4Fragment extends Fragment implements IssueObserver, ClickableIssue<Issue> {
    public final static int FRAGMENT_ID = 3;
    private MapView map;
    private ListView listView;
    private Notifiable notifiable;
    private IssueManager model;
    private IssueController controller;

    private List<Issue> listeComplete = new ArrayList<>();


    private List<Issue> filtrerIncidents(int niveauDangerMinimum, String natureFiltre) {
        List<Issue> listeFiltree = new ArrayList<>();

        // Si le model MVC est null (après un changement de page par exemple),
        // on récupère les données via le Repository global de manière sécurisée.
        List<Issue> incidents = (model != null && !model.getIssues().isEmpty())
                ? model.getIssues()
                : IssueRepository.getInstance().getIssues();

        for (Issue incident : incidents) {
            boolean correspondDanger = incident.getPriority() >= niveauDangerMinimum;
            boolean correspondNature = true;

            if (!natureFiltre.equals("Tous")) {
                // Utilisation du nom de la classe pour éviter les erreurs d'instances
                String className = incident.getClass().getSimpleName();

                if (natureFiltre.equals("Arbre") && !className.contains("Arbre")) {
                    correspondNature = false;
                } else if (natureFiltre.equals("Chantier") && !className.contains("Chantier")) {
                    correspondNature = false;
                } else if (natureFiltre.equals("Autre") && !className.contains("Autre")) {
                    correspondNature = false;
                } else if (natureFiltre.equals("Dechet") && !className.contains("Dechet")) {
                    correspondNature = false;
                }
            }

            if (correspondDanger && correspondNature) {
                listeFiltree.add(incident);
            }
        }

        return listeFiltree;
    }

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    if (map != null) map.invalidate();
                } else {
                    Toast.makeText(getContext(), "Accès au stockage refusé.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) notifiable = (Notifiable) context;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) notifiable.onFragmentDisplayed(FRAGMENT_ID);

    }



    public void setMVC(IssueManager model, IssueController controller) {
        this.model = model;
        this.controller = controller;

        for (Issue issue : model.getIssues()) {
            issue.addObserver(this);
        }

        if (map != null) {
            displayMarkers();
        }
    }

    @Override
    public void onStatusChanged(Issue issue) {
        if (issue != null && issue.isResolved()) {
            issue.removeObserver(this);
        }
        displayMarkers();
    }

    @Override
    public void onPriorityChanged(Issue issue) {
        displayMarkers();
    }


    public void onClickItem(List<Issue> items, int itemIndex) {
        if (items != null && itemIndex >= 0 && itemIndex < items.size()) {
            Issue incidentSelectionne = items.get(itemIndex);

            if (incidentSelectionne != null && incidentSelectionne.getGeolocation() != null && map != null) {
                GeoPoint positionIncident = incidentSelectionne.getGeolocation();

                map.getController().animateTo(positionIncident);
                map.getController().setZoom(18.0);
            }
        }
    }

    @Override
    public void onRatingBarChange(int itemIndex, float value, IssueAdapter adapter, List<Issue> items) {
        // Optionnel : mettre à jour la priorité via la RatingBar
        items.get(itemIndex).setPriority(value);
        adapter.notifyDataSetChanged();
    }

    private void displayMarkers() {
        if (model == null || map == null) return;

        List<Issue> items = new ArrayList<>();
        for (Issue issue : model.getIssues()) {
            if (!issue.isResolved()) items.add(issue);
        }

        IssueAdapter adapter = new IssueAdapter(requireContext(), R.layout.item_issue, items, this);
        listView.setAdapter(adapter);

        map.getOverlays().clear();
        for (Issue item : items) {
            Marker marker = new Marker(map);
            marker.setPosition(item.getGeolocation());
            marker.setTitle(item.getTitle());
            map.getOverlays().add(marker);
            if (controller != null) controller.controlMarker(item, marker);
        }
        map.invalidate();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (map != null) {
            map.getController().setCenter(new GeoPoint(43.61, 7.07));
        }
        displayMarkers();
    }

    @Override
    public void onResume() { super.onResume(); if (map != null) map.onResume(); }

    @Override
    public void onPause() { super.onPause(); if (map != null) map.onPause(); }

    private void mettreAJourCarte(List<Issue> incidentsAAfficher) {
        if (listView != null) {
            IssueAdapter adapter = new IssueAdapter(requireContext(), R.layout.item_issue, incidentsAAfficher, this);
            listView.setAdapter(adapter);
        }

        if (map != null) {
            for (int i = map.getOverlays().size() - 1; i >= 0; i--) {
                if (map.getOverlays().get(i) instanceof org.osmdroid.views.overlay.Marker) {
                    map.getOverlays().remove(i);
                }
            }

            for (Issue incident : incidentsAAfficher) {
                if (incident.getGeolocation() != null) {
                    org.osmdroid.views.overlay.Marker marker = new org.osmdroid.views.overlay.Marker(map);
                    marker.setPosition(incident.getGeolocation());
                    marker.setTitle(incident.getTitle());

                    map.getOverlays().add(marker);

                    if (controller != null) {
                        controller.controlMarker(incident, marker);
                    }
                }
            }


            map.invalidate();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_screen4, container, false);

        map = view.findViewById(R.id.map);
        listView = view.findViewById(R.id.listView_mvc);

        if (map != null) {
            map.setTileSource(TileSourceFactory.MAPNIK);
            map.setMultiTouchControls(true);
            map.getController().setZoom(15.0);
        }

        ImageButton btnFilter = view.findViewById(R.id.btn_filter_map);

        btnFilter.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(requireContext(), v);

            popup.getMenu().add("Tous les incidents");
            popup.getMenu().add("Urgences (Danger >= 7)");
            popup.getMenu().add("Arbres uniquement");
            popup.getMenu().add("Chantiers uniquement");
            popup.getMenu().add("Autres uniquement");
            popup.getMenu().add("Déchets uniquement");

            popup.setOnMenuItemClickListener(item -> {
                List<Issue> incidentsFiltres;

                switch (item.getTitle().toString()) {
                    case "Urgences (Danger >= 7)":
                        incidentsFiltres = filtrerIncidents(7, "Tous");
                        break;
                    case "Arbres uniquement":
                        incidentsFiltres = filtrerIncidents(0, "Arbre");
                        break;
                    case "Chantiers uniquement":
                        incidentsFiltres = filtrerIncidents(0, "Chantier");
                        break;
                    case "Autres uniquement":
                        incidentsFiltres = filtrerIncidents(0, "Autre");
                        break;
                    case "Déchets uniquement":
                        incidentsFiltres = filtrerIncidents(0, "Dechet");
                        break;
                    default:
                        incidentsFiltres = filtrerIncidents(0, "Tous");
                        break;
                }

                mettreAJourCarte(incidentsFiltres);
                return true;
            });

            popup.show();
        });


        return view;
    }


}