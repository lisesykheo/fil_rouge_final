package edu.polytech.filrouge_tp3;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.config.Configuration;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;


/**
 * ControlActivity acts as the main orchestrator (Controller) of the application.
 * It manages the interaction between two distinct areas:
 * <ul>
 * <li><b>MenuFragment:</b> A static-like fragment (14% surface) providing navigation controls.</li>
 * <li><b>Main Content Area:</b> A dynamic zone (86% surface) displaying various ScreenFragments.</li>
 * </ul>
 *
 * <p>The activity is responsible for:
 * <ul>
 * <li>Handling fragment transactions and maintaining a clean BackStack.</li>
 * <li>Managing state persistence (e.g., current menu index and navigation flags) during configuration changes.</li>
 * <li>Providing a communication bridge between fragments via {@link Menuable} and {@link Notifiable} interfaces.</li>
 * </ul>
 * * <p>Layout distribution:
 * Screen1Fragment (dynamic) - 6/7 of the surface.
 * MenuFragment (static) - 1/7 of the surface.</p>
 *
 * @author F. Rallo
 * @version 1.1 - March 2026
 * @see Menuable
 * @see Notifiable
 */
public class ControlActivity extends AppCompatActivity implements Menuable, Notifiable,Picturable {
    private static final String DATA_IS_STARTING = "sauvegarde";
    private static final String DATA_MENU_NUMBER = "num";
    private final String TAG = "frallo " + getClass().getSimpleName();

    private Fragment mainFragment;
    private MenuFragment menu;
    private boolean isStarting = true;
    private int menuNumber;

    private IssueManager issueManager;
    private IssueController issueController;
    private StandardFactory factory = new StandardFactory();
    private String currentPhotoPath = null;

    private Fragment[] tabFragments = {
            new Screen1Fragment(),
            new Screen2Fragment(),
            new Screen3Fragment(),
            new Screen4Fragment(),
            new Screen5Fragment(),
            new Screen6Fragment(),
            new Screen7Fragment()
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        org.osmdroid.config.Configuration.getInstance().setUserAgentValue(getPackageName());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_control);
        issueManager = new IssueManager();
        issueController = new IssueController(issueManager);


        if (tabFragments[3] instanceof Screen4Fragment) {
            ((Screen4Fragment) tabFragments[3]).setMVC(issueManager, issueController);
        }

        for (Issue incident : IssueRepository.getInstance().getIssues()) {
            issueManager.addIssue(incident);
        }
// Ajoutez 2.0f (ou la note de votre choix sur 10) à la fin des paramètres
        issueManager.addIssue(factory.createArbre("Arbre", "Desc", new GeoPoint(43.61, 7.07), 2.0f));

        if (savedInstanceState == null) {
            menuNumber = 0;
        }

        Intent intent = getIntent();
        if (intent != null) {
            menuNumber = intent.getIntExtra(getString(R.string.index), 0);
        }

        Bundle args = new Bundle();
        args.putInt(getString(R.string.index), menuNumber);

        if (savedInstanceState == null) {
            menu = new MenuFragment();
            menu.setArguments(args);
            mainFragment = tabFragments[menuNumber];

            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_menu, menu);
            transaction.replace(R.id.fragment_main, mainFragment);
            transaction.commit();
        }
    }

    @Override
    public void onMenuChange(int index) {
        menuNumber = index;
        mainFragment = tabFragments[index];
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_main, mainFragment);

        if (!isStarting) {
            transaction.addToBackStack(null);
        } else {
            isStarting = false;
        }
        transaction.commit();
    }

    @Override
    public void onFragmentDisplayed(int fragmentId) {
        if (menuNumber != fragmentId) {
            menuNumber = fragmentId;
            if (menu != null) {
                menu.setCurrentActivatedIndex(menuNumber);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(DATA_IS_STARTING, isStarting);
        outState.putInt(DATA_MENU_NUMBER, menuNumber);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        isStarting = savedInstanceState.getBoolean(DATA_IS_STARTING);
        menuNumber = savedInstanceState.getInt(DATA_MENU_NUMBER);
    }

    @Override
    public void onClick(int numFragment) {
        if (numFragment == 3) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_main, new Screen2Fragment())
                    .commit();
        }
    }

    @Override
    public void onDataChange(int numFragment, Object object, int actionCode, Object argsAction) {

        // 1. GESTION DU RETOUR DE SCREEN3 (Envoi du Formulaire)
        if (numFragment == Screen3Fragment.FRAGMENT_ID && actionCode == 0) {
            // C'est ici qu'on récupère l'incident envoyé par le formulaire !
            Issue nouvelIncident = (Issue) object;

            // On l'ajoute aux différents répertoires et managers
            IssueRepository.getInstance().addIssue(nouvelIncident);
            if (issueManager != null) {
                issueManager.addIssue(nouvelIncident);
            }

            // Création du fragment de détails (Screen1Fragment)
            Screen1Fragment screen1 = new Screen1Fragment();

            // On lui injecte l'incident tout juste créé (qui contient l'image)
            screen1.setIssue(nouvelIncident);

            // On met à jour notre tableau de fragments pour que l'index 0 pointe sur ce détail
            tabFragments[0] = screen1;

            // On affiche l'écran de détails
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_main, screen1)
                    .addToBackStack(null)
                    .commit();

            // On met à jour visuellement le menu sur l'index 0 (Détails/Vue)
            menuNumber = 0;
            if (menu != null) {
                menu.setCurrentActivatedIndex(0);
            }
        }

        // 2. GESTION DU CLIC SUR UN INCIDENT EXISTANT (Depuis la liste par exemple)
        if (numFragment == 1 && actionCode == 0) {
            Issue selectedIssue = (Issue) object;
            Screen1Fragment fragment1 = new Screen1Fragment();
            fragment1.setIssue(selectedIssue);
            tabFragments[0] = fragment1;
            onMenuChange(0);
        }
    }
    @Override
    public void onPictureTaken(String photopath) {
        this.currentPhotoPath = photopath; // On sauvegarde le chemin
    }

    public String getCurrentPhotoPath() {
        return currentPhotoPath;
    }
}