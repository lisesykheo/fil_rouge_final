package edu.polytech.filrouge_tp3;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.osmdroid.util.GeoPoint;

public class Screen1Fragment extends Fragment implements IssueObserver {
    private TextView tvTitle;
    private TextView tvNature;
    private TextView tvPriority;
    private TextView tvDescription;
    private TextView tvReporter;
    private TextView tvLocation;
    private TextView tvProtocol;
    private Button btnCorriger;
    private Button btnRetour;
    private ImageView image;

    private Issue currentIssue;
    private ActivityResultLauncher<Intent> cameraLauncher;

    public Screen1Fragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_screen1, container, false);
        tvTitle = view.findViewById(R.id.tvTitle);
        tvNature = view.findViewById(R.id.tvNature);
        tvPriority = view.findViewById(R.id.tvPriority);
        tvDescription = view.findViewById(R.id.tvDescription);
        tvProtocol = view.findViewById(R.id.tvProtocol);
        tvReporter = view.findViewById(R.id.tvReporter);
        tvLocation = view.findViewById(R.id.tvLocation);

        btnCorriger = view.findViewById(R.id.btn_corriger);
        btnRetour = view.findViewById(R.id.button);
        btnRetour.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack(); // Ferme le fragment actuel
            }
        });

        btnCorriger.setOnClickListener(v -> {
            if (currentIssue != null && !currentIssue.isResolved()) {
                // Marque l'incident comme résolu → déclenche notifyObservers()
                // → onStatusChanged() sera appelé sur TOUS les observers enregistrés
                currentIssue.markAsResolved();
            }
        });

        if (currentIssue != null) {
            afficherIssue(currentIssue);
        }

        return view;
    }


    public void setIssue(Issue issue) {
        if (this.currentIssue != null) {
            this.currentIssue.removeObserver(this);
        }
        this.currentIssue = issue;
        if (issue != null) {
            issue.addObserver(this);
        }
        if (tvTitle != null) {
            afficherIssue(issue);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        image = view.findViewById(R.id.picture);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        Bitmap imageBitmap = (Bitmap) extras.get("data");

                        if (imageBitmap != null) {
                            // 1. Force l'affichage direct sur l'ImageView de l'en-tête
                            if (image != null) {
                                image.setImageBitmap(imageBitmap);
                            }

                            // 2. Enregistre dans l'objet actuel
                            if (currentIssue != null) {
                                currentIssue.setCustomBitmap(imageBitmap);
                            }

                            // 3. Envoie au Fragment 3 si nécessaire pour l'enregistrement global
                            Bundle resultBundle = new Bundle();
                            resultBundle.putParcelable("captured_photo", imageBitmap);
                            getParentFragmentManager().setFragmentResult("camera_request", resultBundle);

                            // CLÉ DU PROBLÈME : Supprime ou commente la ligne ci-dessous !
                            // getParentFragmentManager().popBackStack();
                        }
                    }
                }
        );

        // Ton bouton pour prendre la photo (sécurisé si null)
        Button btnTakePhoto = view.findViewById(R.id.btn_take_photo);
        if (btnTakePhoto != null) {
            btnTakePhoto.setOnClickListener(v -> {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(takePictureIntent);
            });
        }
    }
    private void afficherIssue(Issue issue) {
        if (issue == null) return;
        String nature = issue.getClass().getSimpleName().replace("Issue", "");

        tvTitle.setText(issue.getTitle());
        tvNature.setText("Nature : " + nature);
        tvPriority.setText("Dangerosité : " + issue.getPriority() + " / 10");
        tvDescription.setText(issue.getDescription());
        tvProtocol.setText(issue.getSafetyProtocol());
        if (tvReporter != null) {
            tvReporter.setText(issue.getReporterNumber());
        }

        if (tvLocation != null) {
            GeoPoint pos = issue.getGeolocation();
            if (pos != null) {
                String coordonnees = "Lat: " + String.format("%.4f", pos.getLatitude()) +
                        " / Lng: " + String.format("%.4f", pos.getLongitude());
                tvLocation.setText(coordonnees);
            } else {
                tvLocation.setText("Localisation inconnue");
            }
        }
        if (image != null) {
            if (issue.getCustomBitmap() != null) {
                // Si le processus n'a pas sauté, le bitmap est toujours en RAM
                image.setImageBitmap(issue.getCustomBitmap());
            }
            else if (issue.getPicturePath() != null && !issue.getPicturePath().isEmpty()) {
                // Si le processus a redémarré, la RAM est vide, mais on recharge le FICHIER physique sauvegardé !
                java.io.File file = new java.io.File(issue.getPicturePath());
                if (file.exists()) {
                    Bitmap savedBitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    image.setImageBitmap(savedBitmap);
                } else {
                    image.setImageResource(issue.getImageResource());
                }
            }
            else {
                image.setImageResource(issue.getImageResource());
            }
        }

        if (btnCorriger != null) {
            boolean resolved = issue.isResolved();
            btnCorriger.setEnabled(!resolved);
            btnCorriger.setAlpha(resolved ? 0.4f : 1.0f);
            btnCorriger.setText(resolved ? "Résolu" : "Marqué comme résolu");
        }
    }

    @Override
    public void onStatusChanged(Issue issue) {
        if (issue == null || !issue.isResolved()) return;

        // Griser et désactiver le bouton "Marqué comme résolu"
        if (btnCorriger != null) {
            btnCorriger.setEnabled(false);
            btnCorriger.setAlpha(0.4f);
            btnCorriger.setText("Résolu ✓");
        }

        // Retirer l'incident du repository et du manager
        IssueRepository.getInstance().removeIssue(issue);
    }

    @Override
    public void onPriorityChanged(Issue issue) {
        // Mise à jour de l'affichage si la priorité change depuis ailleurs
        if (tvPriority != null && issue != null) {
            tvPriority.setText("Dangerosité : " + issue.getPriority() + " / 10");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentIssue != null) {
            currentIssue.removeObserver(this);
        }
    }
}