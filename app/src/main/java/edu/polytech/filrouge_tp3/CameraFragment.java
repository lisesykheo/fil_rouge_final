package edu.polytech.filrouge_tp3;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.IOException;

public class CameraFragment extends Fragment {
    private static final String PICTURE_TAKEN = "isPictureTaken";
    private static final String FIRST_LAUNCH = "isFirstLaunchChecked";
    private static final String PHOTOFILE_PATH = "photoFilePath";
    private final String TAG = "fred "+getClass().getSimpleName();
    private ImageView picture;
    private boolean isPictureTaken = false;
    private boolean isFirstLaunchChecked = false;

    // Variables pour stocker le fichier de la photo et son URI de partage
    private File photoFile;
    private String pictureName;
    private Picturable picturable;

    public CameraFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            isPictureTaken = savedInstanceState.getBoolean("isPictureTaken", false);
            isFirstLaunchChecked = savedInstanceState.getBoolean("isFirstLaunchChecked", false);

            // On récupère le chemin du fichier sauvegardé s'il existe
            String filePath = savedInstanceState.getString("photoFilePath");
            if (filePath != null) { photoFile = new File(filePath); }
        }


        //        // ENVOI SUR LE CANAL "picture_channel"
        //        if (getArguments() != null) {
        //            Issue issue = getArguments().getParcelable(getString(R.string.issue));
        //            if (issue != null && issue.getPictureName() != null) {
        //                Bundle args = new Bundle();
        //                args.putString(getString(R.string.PICTURE_PRAM_NAME), issue.getPictureName());
        //                getChildFragmentManager().setFragmentResult(getString(R.string.picture_channel), args);
        //            }
        //        }

        // RECEPTION SUR LE CANAL "picture_channel"
        getParentFragmentManager().setFragmentResultListener(getString(R.string.picture_channel), this, (requestKey, result) -> {
            pictureName = result.getString(getString(R.string.PICTURE_PRAM_NAME));
            Log.d(TAG, "pictureName reçu via FragmentResult API : " + pictureName);

            if (pictureName != null && !pictureName.isEmpty() && picture != null) {
                File file = new File(pictureName);
                if (file.exists()) {
                    // On force Picasso à lire le fichier local
                    Picasso.get().load(file).into(picture);
                    isPictureTaken = true; // Empêche l'appareil photo de s'ouvrir par dessus
                }
            }
        });
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (requireActivity() instanceof Picturable) {
            picturable = (Picturable) requireActivity();
        } else {
            throw new AssertionError("Classe " + requireActivity().getClass().getName() + " ne met pas en œuvre Notifiable.");
        }
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View layout = inflater.inflate(R.layout.fragment_screen3, container, false);
        picture = layout.findViewById(R.id.picture);

        //en cas de rotation écran
        if (savedInstanceState != null && isPictureTaken && photoFile != null && photoFile.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
            picture.setImageBitmap(bitmap);
        }

        // on reprend une photo
        layout.findViewById(R.id.btn_take_photo).setOnClickListener( click -> {
            isFirstLaunchChecked = false;
            isPictureTaken = false;
            tryToTakePicture();
        } );
        return layout;
    }


    /**
     * utilisé pour ne pas boucler
     * on appelle une app pour prendre une photo si elle n'a pas déjà été prise et si
     * from a previous saved state as given here.
     */

    @Override
    public void onStart() {
        super.onStart();
        tryToTakePicture();
    }

    //****************************************************************
    //*********** PHOTO **********************************************
    //****************************************************************

    /**
     * on prend une photo ssi on n'a pas déjà essayé d'appeler tryToTakePicture()
     * et ssi on n'a pas déjà accepté la photo dans l'application par défaut
     * ==> lance takePicture() si nécessaire
     */
    private void tryToTakePicture(){
        if (!isFirstLaunchChecked && !isPictureTaken) {
            isFirstLaunchChecked = true;

            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                takePicture();
            } else {
                Log.d(TAG,"On demande la permission");
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        }
    }


    /**
     * prend une photo (appelle l'application par défaut du téléphone)
     *    la photo prise transite via une URI privé (voir manifest)
     *    résultat success ou pas :/ dans takePictureLauncher
     */
    private void takePicture() {
        Log.d(TAG, "smile ! ");
        try {
            // fichier temporaire vide dans le cache de l'application
            photoFile = File.createTempFile("IMG_", ".jpg", requireContext().getCacheDir());
            // URI sécurisé pour que l'appareil photo puisse écrire dans notre fichier
            Uri photoUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    photoFile
            );
            // lancer l'appareil photo en lui donnant l'URI où enregistrer l'image
            takePictureLauncher.launch(photoUri);  //plus moderne et plus sécurisé que Intent
        } catch (IOException e) {
            Log.e(TAG, "Erreur lors de la création du fichier photo", e);
        }
    }


    /**
     * action à réaliser lorqu'on a fini de prendre la photo
     * appelée par takePicture()
     * La photo est enregistrée dans un URI privé
     */
    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), success -> {
                if (success && photoFile != null && photoFile.exists()) {
                    Log.d(TAG, "Photo enregistrée avec succès !");
                    isPictureTaken = true;

                    // On lit le fichier de la photo pour l'afficher en taille réelle dans l'ImageView
                    Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                    picture.setImageBitmap(bitmap);

                    // on envoie l'image prise à L'activité qui porte le fragment
                    picturable.onPictureTaken(photoFile.getAbsolutePath());
                } else {
                    Log.d(TAG, "L'utilisateur a annulé ou la photo a échoué.");
                }
            });

    /**
     * élément à sauvegarder
     * Lorsqu'on va faire une photo, cette activité (et ce fragment) est détruit
     * avant d'être re-créée lorsqu'on revient de l'application photo par défaut
     * ==> il faut mémoriser certains éléments
     * @param outState Bundle in which to place your saved state.
     */
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(PICTURE_TAKEN, isPictureTaken);
        outState.putBoolean(FIRST_LAUNCH, isFirstLaunchChecked);

        // Au lieu de sauvegarder un lourd Bitmap, on sauvegarde juste le texte du chemin du fichier
        if (photoFile != null) {
            outState.putString(PHOTOFILE_PATH, photoFile.getAbsolutePath());
        }
    }


    // ===================================================================
    // gestion dee permissions
    // ===================================================================


    /**
     * explique pourquoi on a besoin de cette permission
     *      appelée en cas de permission refusée
     *      demande à l'utilisateur d'y réfléchir à deux fois... ;-)
     */
    private void explainPermission(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Permissions");
        builder.setMessage("You don't have granted permission... " +
                "It's your choice! Note that is necessary to load and save pictures into your device.\n" +
                "So, please reconsider issues :)");
        builder.setPositiveButton("OK, I accept", (dialog, which) -> {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        });
        builder.setNegativeButton("I said NO!", (dialog, which) -> {
            showFinalNoDialog();
        });
        builder.setCancelable(false);
        builder.show();
    }


    /**
     * explique que si vraiment l'utilisateur refuse,
     * il ne pourra pas utiliser toutes les fonctionnalités de l'app
     */
    private void showFinalNoDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Notice");
        builder.setMessage("Completely understand, your privacy comes first! " +
                "Just keep in mind that without this permission, the camera features will be disabled. " +
                "If you ever change your mind, you can always enable it later in your device settings. " +
                "Enjoy the rest of the app! 😊");
        builder.setNeutralButton("OK", null);
        builder.setCancelable(false);
        builder.show();
    }


    /**
     * action à réaliser pour demander les permissions
     * appelée par tryToTakePicture() et explainPermission()
     */
    private ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    takePicture();
                } else {
                    Log.d(TAG,"Permission refusée");
                    explainPermission();
                }
            });
}
