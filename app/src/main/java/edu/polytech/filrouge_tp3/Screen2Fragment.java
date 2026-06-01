package edu.polytech.filrouge_tp3;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;


/**
 *  Fragment prêt à remplir
 */
public class Screen2Fragment extends Fragment implements ClickableIssue<Issue>, IssueObserver {
    public final static int FRAGMENT_ID = 1;
    private IssueAdapter adapter;
    private final String TAG = "frallo " + getClass().getSimpleName();
    private Notifiable notifiable;
    private List<Issue> issueList;

    public Screen2Fragment() {
        Log.d(TAG, "screenFragment type 2 created");
    }

    @Override
    public void onStart() {
        super.onStart();
        notifiable.onFragmentDisplayed(FRAGMENT_ID);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Notifiable) {
            notifiable = (Notifiable) context;
        } else {
            throw new AssertionError("L'activité doit implémenter Notifiable");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_screen2, container, false);
        ListView listView = v.findViewById(R.id.list_view_id);

        issueList = new ArrayList<>(IssueRepository.getInstance().getIssues());
        adapter = new IssueAdapter(getContext(), R.layout.item_issue, issueList, this);
        listView.setAdapter(adapter);
        for (Issue issue : issueList) {
            issue.addObserver(this);
        }

        return v;
    }

    @Override
    public void onStatusChanged(Issue issue) {
        if (issue != null && issue.isResolved()) {
            issue.removeObserver(this);   // Plus besoin de l'écouter
            issueList.remove(issue);
            if (adapter != null) adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onPriorityChanged(Issue issue) {
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        for (Issue issue : issueList) {
            issue.removeObserver(this);
        }
    }

    /**
     * Gère le changement de note via la RatingBar de l'item.
     */
    @Override
    public void onRatingBarChange(int itemIndex, float value, IssueAdapter adapter, List<Issue> items) {
        items.get(itemIndex).setPriority(value);
        notifiable.onDataChange(FRAGMENT_ID, items.get(itemIndex), 1, value);
        adapter.notifyDataSetChanged();
    }

    /**
     * Gère le clic sur un élément de la liste pour naviguer vers le détail.
     */
    @Override
    public void onClickItem(List<Issue> items, int itemIndex) {
        notifiable.onDataChange(FRAGMENT_ID, items.get(itemIndex), 0, itemIndex);
    }

    @Override
    public Context getContext() {
        return super.getContext();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Resynchroniser avec le repository (incidents ajoutés ou supprimés
        // pendant que ce fragment n'était pas visible)
        for (Issue issue : issueList) {
            issue.removeObserver(this);
        }
        issueList.clear();
        issueList.addAll(IssueRepository.getInstance().getIssues());
        for (Issue issue : issueList) {
            issue.addObserver(this);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }
}
