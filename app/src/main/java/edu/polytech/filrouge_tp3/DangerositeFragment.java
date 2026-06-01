package edu.polytech.filrouge_tp3;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.MutableLiveData;


public class DangerositeFragment extends Fragment {
    private Notifiable notifiable;
    @Override
    public void onAttach(android.content.Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) notifiable = (Notifiable) context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dangerosite, container, false);

        SeekBar seekBar = view.findViewById(R.id.dangerSeekBar);
        TextView tvScore = view.findViewById(R.id.tv_score_value);
        TextView tvBadge = view.findViewById(R.id.tv_danger_badge);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int score = (progress == 0) ? 1 : progress;
                tvScore.setText(String.valueOf(score));

                if (score <= 4) {
                    tvBadge.setText("FAIBLE");
                    tvBadge.getBackground().setTint(ContextCompat.getColor(getContext(), android.R.color.holo_green_dark));
                } else if (score <= 7) {
                    tvBadge.setText("MOYEN");
                    tvBadge.getBackground().setTint(ContextCompat.getColor(getContext(), R.color.orange));
                } else {
                    tvBadge.setText("ÉLEVÉE");
                    tvBadge.getBackground().setTint(ContextCompat.getColor(getContext(), android.R.color.holo_red_dark));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        view.findViewById(R.id.btn_retour).setOnClickListener(v -> getParentFragmentManager().popBackStack());

        view.findViewById(R.id.btn_valider_danger).setOnClickListener(v -> {
            int noteDeLUtilisateur = seekBar.getProgress();
            if (noteDeLUtilisateur == 0) noteDeLUtilisateur = 1;

            Bundle result = new Bundle();
            result.putInt("SCORE_CHOISI", noteDeLUtilisateur);
            getParentFragmentManager().setFragmentResult("requestKey", result);

            if (notifiable != null) {
                notifiable.onDataChange(Screen3Fragment.FRAGMENT_ID, noteDeLUtilisateur, 3, null);
            }

            getParentFragmentManager().popBackStack();
        });

        return view;
    }}
