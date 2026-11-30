package gr.groundhoppping.app;

import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;

/** A single fixture shown on the Match Radar. Sample data until a real backend exists. */
public class Match {

    public enum Tier {
        PRO("Pro · Super League", R.color.brand_orange),
        AMATEUR("Amateur", R.color.brand_green),
        WOMENS("Women's", R.color.brand_gold);

        public final String label;
        @ColorRes
        public final int colorRes;

        Tier(String label, @ColorRes int colorRes) {
            this.label = label;
            this.colorRes = colorRes;
        }
    }

    public final Tier tier;
    public final String time;
    public final String homeTeam;
    public final String awayTeam;
    public final String venue;
    public final String transitNote;
    @Nullable
    public final String derbyWarning;

    public Match(Tier tier, String time, String homeTeam, String awayTeam, String venue,
                 String transitNote, @Nullable String derbyWarning) {
        this.tier = tier;
        this.time = time;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.venue = venue;
        this.transitNote = transitNote;
        this.derbyWarning = derbyWarning;
    }
}
