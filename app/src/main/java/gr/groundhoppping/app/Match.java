package gr.groundhoppping.app;

import java.io.Serializable;

import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;

/** A single fixture shown on the Match Radar, Map and Match Detail screens. */
public class Match implements Serializable {

    public enum Tier implements Serializable {
        PRO("Pro · Super League", R.color.brand_orange),
        AMATEUR("Amateur", R.color.brand_green),
        WOMENS("Women's", R.color.brand_gold);

        public final String label;
        @ColorRes
        public final transient int colorRes;

        Tier(String label, @ColorRes int colorRes) {
            this.label = label;
            this.colorRes = colorRes;
        }
    }

    public final Tier tier;
    public final String date;
    public final String time;
    public final String homeTeam;
    public final String awayTeam;
    public final String venue;
    public final String area;
    public final String transitNote;
    @Nullable
    public final String derbyWarning;
    @Nullable
    public final Double lat;
    @Nullable
    public final Double lng;
    @Nullable
    public final String doorPrice;
    @Nullable
    public final String vibeNote;

    public Match(Tier tier, String date, String time, String homeTeam, String awayTeam, String venue,
                 String area, String transitNote, @Nullable String derbyWarning) {
        this(tier, date, time, homeTeam, awayTeam, venue, area, transitNote, derbyWarning,
                null, null, null, null);
    }

    public Match(Tier tier, String date, String time, String homeTeam, String awayTeam, String venue,
                 String area, String transitNote, @Nullable String derbyWarning,
                 @Nullable Double lat, @Nullable Double lng) {
        this(tier, date, time, homeTeam, awayTeam, venue, area, transitNote, derbyWarning,
                lat, lng, null, null);
    }

    public Match(Tier tier, String date, String time, String homeTeam, String awayTeam, String venue,
                 String area, String transitNote, @Nullable String derbyWarning,
                 @Nullable Double lat, @Nullable Double lng,
                 @Nullable String doorPrice, @Nullable String vibeNote) {
        this.tier = tier;
        this.date = date;
        this.time = time;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.venue = venue;
        this.area = area;
        this.transitNote = transitNote;
        this.derbyWarning = derbyWarning;
        this.lat = lat;
        this.lng = lng;
        this.doorPrice = doorPrice;
        this.vibeNote = vibeNote;
    }
}
