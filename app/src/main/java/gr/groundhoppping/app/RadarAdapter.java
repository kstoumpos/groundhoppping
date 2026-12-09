package gr.groundhoppping.app;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RadarAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_MATCH = 1;

    private List<RadarRow> rows;
    private final OnMatchClickListener listener;

    public RadarAdapter(List<RadarRow> rows, OnMatchClickListener listener) {
        this.rows = rows;
        this.listener = listener;
    }

    public void submitRows(List<RadarRow> newRows) {
        this.rows = newRows;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type == RadarRow.Type.HEADER ? VIEW_TYPE_HEADER : VIEW_TYPE_MATCH;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_day_header, parent, false);
            return new HeaderViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_match_card, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        RadarRow row = rows.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(row.headerLabel);
        } else {
            ((MatchViewHolder) holder).bind(row.match, listener);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView label;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            label = (TextView) itemView;
        }

        void bind(String text) {
            label.setText(text);
        }
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        private final View tierDot;
        private final TextView tier;
        private final TextView time;
        private final TextView homeTeam;
        private final TextView awayTeam;
        private final View derbyRow;
        private final TextView derbyWarning;
        private final TextView venue;
        private final TextView transit;

        MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tierDot = itemView.findViewById(R.id.tier_dot);
            tier = itemView.findViewById(R.id.txt_tier);
            time = itemView.findViewById(R.id.txt_time);
            homeTeam = itemView.findViewById(R.id.txt_home_team);
            awayTeam = itemView.findViewById(R.id.txt_away_team);
            derbyRow = itemView.findViewById(R.id.derby_row);
            derbyWarning = itemView.findViewById(R.id.txt_derby_warning);
            venue = itemView.findViewById(R.id.txt_venue);
            transit = itemView.findViewById(R.id.txt_transit);
        }

        void bind(Match match, OnMatchClickListener listener) {
            int tierColor = ContextCompat.getColor(itemView.getContext(), match.tier.colorRes);

            Drawable dotBackground = tierDot.getBackground().mutate();
            dotBackground.setTint(tierColor);
            tierDot.setBackground(dotBackground);

            tier.setText(match.competitionLabel);
            tier.setTextColor(tierColor);

            time.setText(match.time);
            homeTeam.setText(match.homeTeam);
            awayTeam.setText(match.awayTeam);
            venue.setText(match.venue);
            transit.setText(match.transitNote);

            if (match.derbyWarning != null) {
                derbyRow.setVisibility(View.VISIBLE);
                derbyWarning.setText(match.derbyWarning);
            } else {
                derbyRow.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onMatchClick(match));
        }
    }
}
