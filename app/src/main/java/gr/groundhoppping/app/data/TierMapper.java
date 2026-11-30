package gr.groundhoppping.app.data;

import org.json.JSONArray;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import gr.groundhoppping.app.Match;

/** Maps a fixture's "competition" taxonomy term IDs to a {@link Match.Tier}. */
final class TierMapper {

    // Super League 1 and Super League 2.
    private static final Set<Integer> PRO_TERM_IDS = new HashSet<>(Arrays.asList(49, 47));
    // Women's Football League.
    private static final int WOMENS_TERM_ID = 50;

    private TierMapper() {
    }

    /** Defaults to AMATEUR — covers Gamma Ethniki and every local EPS/Category division. */
    static Match.Tier fromCompetitionTerms(JSONArray termIds) {
        if (termIds == null) {
            return Match.Tier.AMATEUR;
        }
        for (int i = 0; i < termIds.length(); i++) {
            if (PRO_TERM_IDS.contains(termIds.optInt(i, -1))) {
                return Match.Tier.PRO;
            }
        }
        for (int i = 0; i < termIds.length(); i++) {
            if (termIds.optInt(i, -1) == WOMENS_TERM_ID) {
                return Match.Tier.WOMENS;
            }
        }
        return Match.Tier.AMATEUR;
    }
}
