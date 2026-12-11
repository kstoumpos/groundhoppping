package gr.groundhoppping.app.data;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import gr.groundhoppping.app.Match;

/**
 * Loads upcoming fixtures from the groundhopping.gr app endpoint, /wp-json/ag/v1/upcoming
 * (inc/api.php in the theme).
 *
 * One request returns the next fixtures already sorted, with club and ground names,
 * coordinates, competition, tier and a kickoff carrying its real UTC offset. This replaces
 * paging through the whole wp/v2/fixture collection and resolving clubs, grounds and
 * competitions with extra requests.
 */
public final class FixtureRepository {

    public interface Callback {
        void onSuccess(List<Match> matches);

        void onFailure(Exception error);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final TimeZone ATHENS = TimeZone.getTimeZone("Europe/Athens");
    private static final int MAX_UPCOMING = 60;
    // Short cache so returning from Match Detail doesn't refetch; pull-to-refresh skips it.
    private static final long CACHE_TTL_MS = 3 * 60 * 1000L;

    @Nullable
    private static volatile List<Match> cachedMatches;
    private static volatile long cachedAtMillis;

    private FixtureRepository() {
    }

    /** Equivalent to {@link #loadUpcomingMatches(boolean, Callback)} with forceRefresh=false. */
    public static void loadUpcomingMatches(Callback callback) {
        loadUpcomingMatches(false, callback);
    }

    /**
     * @param forceRefresh skip the cache and always re-fetch, e.g. for an explicit
     *                     pull-to-refresh where the user wants genuinely fresh data now.
     */
    public static void loadUpcomingMatches(boolean forceRefresh, Callback callback) {
        List<Match> cached = cachedMatches;
        if (!forceRefresh && cached != null && System.currentTimeMillis() - cachedAtMillis < CACHE_TTL_MS) {
            MAIN_THREAD.post(() -> callback.onSuccess(cached));
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                String url = ApiConfig.BASE_URL + "/wp-json/ag/v1/upcoming?limit=" + MAX_UPCOMING + "&ag_lang=en";
                List<Match> matches = parseUpcoming(HttpUtil.getJsonObject(url));
                cachedMatches = matches;
                cachedAtMillis = System.currentTimeMillis();
                MAIN_THREAD.post(() -> callback.onSuccess(matches));
            } catch (Exception e) {
                MAIN_THREAD.post(() -> callback.onFailure(e));
            }
        });
    }

    @VisibleForTesting
    static List<Match> parseUpcoming(JSONObject response) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE · d MMM", Locale.US);
        dateFormat.setTimeZone(ATHENS);
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.US);
        timeFormat.setTimeZone(ATHENS);

        List<Match> matches = new ArrayList<>();
        JSONArray fixtures = response.optJSONArray("fixtures");
        if (fixtures == null) {
            return matches;
        }
        for (int i = 0; i < fixtures.length(); i++) {
            JSONObject obj = fixtures.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            Long kickoffMillis = parseKickoff(obj.optString("kickoff", ""));
            if (kickoffMillis == null) {
                continue;
            }
            // The server already leaves out postponed/cancelled fixtures; kept as a safety net.
            if (isCancelled(obj.optString("status", ""))) {
                continue;
            }

            Match.Tier tier = TierMapper.fromSiteTier(obj.optString("tier", ""));

            String homeTeam = fallback(nameOf(obj.optJSONObject("home")), "TBD");
            String awayTeam = fallback(nameOf(obj.optJSONObject("away")), "TBD");

            JSONObject ground = obj.optJSONObject("ground");
            String venue = "Venue TBC";
            String area = venue;
            Double lat = null;
            Double lng = null;
            if (ground != null) {
                venue = fallback(ground.optString("name", ""), venue);
                String address = ground.optString("address", "");
                area = nonEmpty(address) ? address.split(",")[0].trim() : venue;
                lat = optDouble(ground, "lat");
                lng = optDouble(ground, "lng");
                if (lat == null || lng == null) {
                    lat = null;
                    lng = null;
                }
            }

            String competitionLabel = competitionLabel(obj.optJSONObject("competition"));
            if (!nonEmpty(competitionLabel)) {
                competitionLabel = tier.label;
            }

            String transit = obj.optString("transit_note", "");
            String doorPrice = obj.optString("door_price", "");
            String vibe = obj.optString("vibe_note", "");

            Date kickoff = new Date(kickoffMillis);
            // No dedicated "derby" field exists in the schema yet, so this is always null for now.
            matches.add(new Match(
                    tier,
                    competitionLabel,
                    dateFormat.format(kickoff),
                    timeFormat.format(kickoff),
                    homeTeam,
                    awayTeam,
                    venue,
                    area,
                    nonEmpty(transit) ? transit : "Transit info not available yet",
                    null,
                    lat,
                    lng,
                    nonEmpty(doorPrice) ? doorPrice : null,
                    nonEmpty(vibe) ? vibe : null));
        }
        return matches;
    }

    /**
     * Parses the endpoint's ISO 8601 kickoff, which always carries its offset
     * (e.g. "2026-12-13T15:00:00+02:00"), so the instant is exact whatever the
     * device's own timezone.
     */
    @VisibleForTesting
    @Nullable
    static Long parseKickoff(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            format.setLenient(false);
            return format.parse(raw.trim()).getTime();
        } catch (ParseException e) {
            return null;
        }
    }

    /** "Union · Division" for amateur divisions (the top-level parent term, then the division), else the name. */
    private static String competitionLabel(@Nullable JSONObject competition) {
        if (competition == null) {
            return "";
        }
        String name = competition.optString("name", "").trim();
        String parent = competition.optString("parent", "").trim();
        if (nonEmpty(parent) && nonEmpty(name)) {
            return parent + " · " + name;
        }
        return name;
    }

    private static String nameOf(@Nullable JSONObject club) {
        return club != null ? club.optString("name", "") : "";
    }

    @Nullable
    private static Double optDouble(JSONObject obj, String key) {
        if (!obj.has(key) || obj.isNull(key)) {
            return null;
        }
        double value = obj.optDouble(key, Double.NaN);
        return Double.isNaN(value) ? null : value;
    }

    private static boolean isCancelled(String status) {
        if (status == null) {
            return false;
        }
        String lower = status.toLowerCase(Locale.ROOT);
        return lower.contains("cancel") || lower.contains("postpon");
    }

    private static boolean nonEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String fallback(String value, String defaultValue) {
        return nonEmpty(value) ? value.trim() : defaultValue;
    }
}
