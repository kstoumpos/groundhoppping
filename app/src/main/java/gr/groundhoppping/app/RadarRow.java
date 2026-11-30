package gr.groundhoppping.app;

/** One row in the Match Radar list: either a day-group header or a match card. */
public class RadarRow {

    public enum Type { HEADER, MATCH }

    public final Type type;
    public final String headerLabel;
    public final Match match;

    private RadarRow(Type type, String headerLabel, Match match) {
        this.type = type;
        this.headerLabel = headerLabel;
        this.match = match;
    }

    public static RadarRow header(String label) {
        return new RadarRow(Type.HEADER, label, null);
    }

    public static RadarRow match(Match match) {
        return new RadarRow(Type.MATCH, null, match);
    }
}
