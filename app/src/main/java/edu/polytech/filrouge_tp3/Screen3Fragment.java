package edu.polytech.filrouge_tp3;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputLayout;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.Locale;

public class Screen3Fragment extends Fragment {
    public final static int FRAGMENT_ID = 2;
    private final String TAG = "frallo " + getClass().getSimpleName();
    private Notifiable notifiable;

    private EditText currentTargetEditText;
    private int dangerScore = 1;
    private String natureSelectionnee = "Arbre";

    // Variables pour sauvegarder le texte quand on change de Fragment
    private String savedTitle = "";
    private String savedDesc = "";
    private String savedTel = "";
    private String savedLat = "";
    private String savedLon = "";

    private final ActivityResultLauncher<Intent> voiceLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty() && currentTargetEditText != null) {
                        currentTargetEditText.setText(matches.get(0));
                    }
                }
            }
    );
    private ImageView imagePreview;
    private Bitmap capturedBitmap; // Permet de garder le bitmap en mémoire RAM

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");

                    if (imageBitmap != null) {
                        this.capturedBitmap = imageBitmap;
                        // On affiche l'aperçu directement dans le formulaire
                        if (imagePreview != null) {
                            imagePreview.setImageBitmap(imageBitmap);
                        }
                    }
                }
            }
    );

    public Screen3Fragment() {
        Log.d(TAG, "screenFragment type 3 created");
    }

    @Override
    public void onStart() {
        super.onStart();
        if (notifiable != null) {
            notifiable.onFragmentDisplayed(FRAGMENT_ID);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (requireActivity() instanceof Notifiable) {
            notifiable = (Notifiable) requireActivity();
        } else {
            throw new AssertionError("Classe " + requireActivity().getClass().getName() + " ne met pas en œuvre Notifiable.");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_screen3, container, false);

        getParentFragmentManager().setFragmentResultListener("requestKey", getViewLifecycleOwner(), (requestKey, bundle) -> {
            this.dangerScore = bundle.getInt("SCORE_CHOISI");
        });
        getParentFragmentManager().setFragmentResultListener("camera_request", getViewLifecycleOwner(), (requestKey, bundle) -> {
            Bitmap photoCapturee = bundle.getParcelable("captured_photo");
            if (photoCapturee != null) {
                this.capturedBitmap = photoCapturee; // Enregistre le bitmap global du formulaire
                if (imagePreview != null) {
                    imagePreview.setImageBitmap(photoCapturee); // Met à jour l'aperçu du formulaire
                }
            }
        });

        // 1. Récupération des champs
        EditText issueTitle = view.findViewById(R.id.issueTitle);
        EditText issueDescription = view.findViewById(R.id.issueDescription);
        EditText issueTelephone = view.findViewById(R.id.issueTelephone);
        EditText inputLat = view.findViewById(R.id.inputLatitude);
        EditText inputLon = view.findViewById(R.id.inputLongitude);
        imagePreview = view.findViewById(R.id.picture_preview);
        if (capturedBitmap != null) {
            imagePreview.setImageBitmap(capturedBitmap); // Restaure l'image si on navigue entre les fragments
        }

        TextInputLayout tileTitle = view.findViewById(R.id.tileTitle);
        TextInputLayout tileDescription = view.findViewById(R.id.tileDescription);

        // 2. Restauration des textes (si l'utilisateur revient d'un autre fragment)
        issueTitle.setText(savedTitle);
        issueDescription.setText(savedDesc);
        issueTelephone.setText(savedTel);
        inputLat.setText(savedLat);
        inputLon.setText(savedLon);

        tileTitle.setEndIconOnClickListener(v -> startVoiceRecognition(issueTitle));
        tileDescription.setEndIconOnClickListener(v -> startVoiceRecognition(issueDescription));

        // 3. Boutons de navigation (On sauvegarde avant de partir !)
        view.findViewById(R.id.btn_description).setOnClickListener(v -> {
            sauvegarderSaisies(issueTitle, issueDescription, issueTelephone, inputLat, inputLon);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_main, new DescriptionObjectFragment())
                    .addToBackStack("RetourFormulaire")
                    .commit();
        });

        view.findViewById(R.id.btn_dangerosite).setOnClickListener(v -> {
            sauvegarderSaisies(issueTitle, issueDescription, issueTelephone, inputLat, inputLon);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_main, new DangerositeFragment())
                    .addToBackStack("RetourFormulaire")
                    .commit();
        });

        view.findViewById(R.id.btn_take_photo).setOnClickListener(v -> {
            // Plus de transaction vers CameraFragment ! On ouvre l'appareil photo natif directement.
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(takePictureIntent);
        });

        // 4. Bouton final d'envoi
        view.findViewById(R.id.btn_envoyer_signalement).setOnClickListener(v -> {
            String title = issueTitle.getText().toString();
            String desc = issueDescription.getText().toString();
            String tel = issueTelephone.getText().toString();

            // Gestion de la localisation avec sécurité
            double lat = 43.6152; // Coordonnées par défaut (Polytech)
            double lon = 7.0719;
            try {
                if (!inputLat.getText().toString().isEmpty()) {
                    lat = Double.parseDouble(inputLat.getText().toString());
                }
                if (!inputLon.getText().toString().isEmpty()) {
                    lon = Double.parseDouble(inputLon.getText().toString());
                }
            } catch (NumberFormatException e) {
                Log.e(TAG, "Format GPS invalide, utilisation des coordonnées par défaut");
            }
            GeoPoint positionIncident = new GeoPoint(lat, lon);

            AccidentFactory currentFactory = (dangerScore >= 7) ? new EmergencyFactory() : new StandardFactory();
            Issue nouvelIncident;

            switch (natureSelectionnee) {
                case "Arbre":
                    nouvelIncident = currentFactory.createArbre(title, desc, positionIncident, dangerScore);
                    break;
                case "Débris":
                    nouvelIncident = currentFactory.createDebris(title, desc, positionIncident, dangerScore);
                    break;
                case "Chantier":
                    nouvelIncident = currentFactory.createChantier(title, desc, positionIncident, dangerScore);
                    break;
                case "Déchet":
                    nouvelIncident = currentFactory.createDechet(title, desc, positionIncident, dangerScore);
                    break;
                default:
                    nouvelIncident = currentFactory.createAutre(title, desc, positionIncident, dangerScore);
            }

            if (!tel.isEmpty()) {
                nouvelIncident.setReporterNumber(tel);
            }

            if (requireActivity() instanceof ControlActivity) {
                String photoPath = ((ControlActivity) requireActivity()).getCurrentPhotoPath();
                if (photoPath != null) {
                    nouvelIncident.setPicturePath(photoPath);
                    nouvelIncident.setPictureName(photoPath);
                }
            }

            if (this.capturedBitmap != null) {
                nouvelIncident.setCustomBitmap(this.capturedBitmap);
            }

            if (notifiable != null) {
                notifiable.onDataChange(FRAGMENT_ID, nouvelIncident, 0, nouvelIncident.getSafetyProtocol());

                // On réinitialise le bitmap après envoi réussi
                this.capturedBitmap = null;
                if (imagePreview != null) imagePreview.setImageResource(android.R.drawable.ic_menu_camera);
                sauvegarderSaisies(null, null, null, null, null);
            }
        });

        return view;
    }

    // Méthode utilitaire pour enregistrer temporairement le texte tapé
    private void sauvegarderSaisies(EditText title, EditText desc, EditText tel, EditText lat, EditText lon) {
        if (title == null) {
            savedTitle = ""; savedDesc = ""; savedTel = ""; savedLat = ""; savedLon = "";
        } else {
            savedTitle = title.getText().toString();
            savedDesc = desc.getText().toString();
            savedTel = tel.getText().toString();
            savedLat = lat.getText().toString();
            savedLon = lon.getText().toString();
        }
    }

    private void startVoiceRecognition(EditText target) {
        currentTargetEditText = target;
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Parlez pour remplir le champ...");

        try {
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            Log.e("Screen3", "Reconnaissance vocale non supportée.");
        }
    }
}