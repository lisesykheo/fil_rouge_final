package edu.polytech.filrouge_tp3;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import java.util.List;

public class IssueAdapter extends ArrayAdapter<Issue> {
    private int layoutId;
    private ClickableIssue<Issue> callback;
    private List<Issue> issues;

    public IssueAdapter(Context context, int resource, List<Issue> objects, ClickableIssue<Issue> callback) {
        super(context, resource, objects);
        this.layoutId = resource;
        this.issues = objects;
        this.callback = callback;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(layoutId, parent, false);
        }
        Issue currentIssue = getItem(position);

        TextView title = convertView.findViewById(R.id.issue_title);
        TextView desc = convertView.findViewById(R.id.issue_desc);
        ImageView icon = convertView.findViewById(R.id.priority_icon);
        RatingBar rating = convertView.findViewById(R.id.rating_bar);

        title.setText(currentIssue.getTitle());
        desc.setText(currentIssue.getDescription());

        icon.setImageResource(currentIssue.getImageResource());

        rating.setRating(currentIssue.getPriority() / 2.0f);

        rating.setOnRatingBarChangeListener((ratingBar, value, fromUser) -> {
            if (fromUser) {
                callback.onRatingBarChange(position, value * 2.0f, this, issues);
            }
        });

        convertView.setOnClickListener(v -> callback.onClickItem(issues, position));

        return convertView;
    }
}