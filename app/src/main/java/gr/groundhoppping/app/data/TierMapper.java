package gr.groundhoppping.app.data;

import gr.groundhoppping.app.Match;

/**
 * Maps the site's tier value (ag_fixture_tier() in the theme's functions.php, returned as
 * "tier" by /wp-json/ag/v1/upcoming) to a {@link Match.Tier}.
 *
 * The site works the tier out from the competition's slug, so this no longer depends on
 * database term IDs, which differ between the local and the live site.
 */
final class TierMapper {

    private TierMapper() {
    }

    /** Defaults to AMATEUR — covers Gamma Ethniki, every local union division and untagged fixtures. */
    static Match.Tier fromSiteTier(String siteTier) {
        if (siteTier == null) {
            return Match.Tier.AMATEUR;
        }
        switch (siteTier) {
            case "sl1":
            case "sl2":
            case "international":
                return Match.Tier.PRO;
            case "womens":
                return Match.Tier.WOMENS;
            default:
                return Match.Tier.AMATEUR;
        }
    }
}
