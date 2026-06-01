package edu.polytech.filrouge_tp3;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import androidx.fragment.app.Fragment;

public class DescriptionObjectFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_description_objet, container, false);

        RadioButton rbPetit = view.findViewById(R.id.radio_petit);
        RadioButton rbMoyen = view.findViewById(R.id.radio_moyen);
        RadioButton rbGrand = view.findViewById(R.id.radio_grand);

        View.OnClickListener listener = v -> {
            rbPetit.setChecked(v.getId() == R.id.layout_petit);
            rbMoyen.setChecked(v.getId() == R.id.layout_moyen);
            rbGrand.setChecked(v.getId() == R.id.layout_grand);
        };

        view.findViewById(R.id.layout_petit).setOnClickListener(listener);
        view.findViewById(R.id.layout_moyen).setOnClickListener(listener);
        view.findViewById(R.id.layout_grand).setOnClickListener(listener);

        view.findViewById(R.id.btn_continuer).setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_main, new NatureObjectFragment())
                        .addToBackStack(null).commit());

        return view;
    }
}
