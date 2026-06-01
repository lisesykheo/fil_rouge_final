package edu.polytech.filrouge_tp3;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;


public class NatureObjectFragment extends Fragment {

    private Notifiable notifiable;

    @Override
    public void onAttach(android.content.Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) notifiable = (Notifiable) context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_nature_objet, container, false);

        int[] ids = {
                R.id.card_arbre,
                R.id.card_debris,
                R.id.card_chantier,
                R.id.card_dechet,
                R.id.card_autre
        };

        View[] cards = new View[ids.length];

        for (int i = 0; i < ids.length; i++) {
            cards[i] = view.findViewById(ids[i]);
            final View currentCard = cards[i];

            if (currentCard != null) {
                currentCard.setOnClickListener(v -> {
                    for (View c : cards) {
                        if (c != null) c.setBackgroundColor(0x00000000);
                    }
                    v.setBackgroundColor(0x33FF9800);
                });
            }
        }

        // Bouton de validation final
        view.findViewById(R.id.btn_valider_description).setOnClickListener(v -> {
            if (notifiable != null) {
                notifiable.onDataChange(Screen3Fragment.FRAGMENT_ID, "Description validée", 1, null);
            }

            getParentFragmentManager().popBackStack("RetourFormulaire", androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        });

        return view;
    }
}
