package gr.groundhoppping.app.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import gr.groundhoppping.app.Match;

/**
 * Loads upcoming fixtures from the groundhopping.gr WordPress REST API.
 *
 * The API exposes only the generic wp/v2/fixture collection (no purpose-built
 * "upcoming fixtures" route, and no server-side sort/filter by custom meta), so this
 * paginates through fixture posts, filters/sorts by the ag_kickoff meta field client-side,
 * and then batch-resolves the referenced club and ground posts for display names/venues.
 */
public final class FixtureRepository {

    public interface Callback {
        void onSuccess(List<Match> matches);

        void onFailure(Exception error);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final TimeZone ATHENS = TimeZone.getTimeZone("Europe/Athens");
    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 50; // safety cap (~5000 fixtures) against a runaway loop
    private static final int MAX_UPCOMING = 60;
    private static final int INCLUDE_CHUNK_SIZE = 40;
    // Keep a match visible for a few hours after kickoff instead of dropping it mid-game.
    private static final long PAST_GRACE_MS = 3 * 60 * 60 * 1000L;
    // There's no server-side filter/sort, so every load pages through every fixture (1000+
    // and growing) just to find the ones that are upcoming. Caching the result briefly avoids
    // redoing that full scan on every screen resume (e.g. returning from Match Detail).
    private static final long CACHE_TTL_MS = 3 * 60 * 1000L;
    // Survives process death (app restart), unlike the in-memory cache above, so a cold
    // launch can show the last known matches immediately instead of a blank spinner while
    // the full fixture scan runs again in the background.
    private static final String DISK_CACHE_FILE_NAME = "fixture_cache.ser";

    @androidx.annotation.Nullable
    private static volatile List<Match> cachedMatches;
    private static volatile long cachedAtMillis;

    private static final String[] KICKOFF_PATTERNS = {
            // The live API returns ag_kickoff with an explicit UTC offset, e.g.
            // "2027-04-11T17:00:00+00:00" -- these must come first and must NOT be
            // interpreted against the Athens zone below, or every kickoff is off by
            // however many hours Athens is ahead of the offset actually given.
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ssXX",
            "yyyy-MM-dd'T'HH:mm:ssX",
            // Fallback patterns for a bare local timestamp with no offset at all,
            // treated as Athens wall-clock time.
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
    };

    private FixtureRepository() {
    }

    /** Equivalent to {@link #loadUpcomingMatches(Context, boolean, Callback)} with forceRefresh=false. */
    public static void loadUpcomingMatches(Context context, Callback callback) {
        loadUpcomingMatches(context, false, callback);
    }

    /**
     * @param forceRefresh skip the cache and always re-fetch, e.g. for an explicit
     *                      pull-to-refresh where the user wants genuinely fresh data now.
     */
    public static void loadUpcomingMatches(Context context, boolean forceRefresh, Callback callback) {
        List<Match> cached = cachedMatches;
        if (!forceRefresh && cached != null && System.currentTimeMillis() - cachedAtMillis < CACHE_TTL_MS) {
            MAIN_THREAD.post(() -> callback.onSuccess(cached));
            return;
        }
        Context appContext = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            // Fresh process, nothing in memory yet: show the last successful fetch from
            // disk right away, then keep going to fetch live data below.
            if (!forceRefresh && cached == null) {
                List<Match> diskCached = readDiskCache(appContext);
                if (diskCached != null) {
                    MAIN_THREAD.post(() -> callback.onSuccess(diskCached));
                }
            }
            try {
                List<Match> matches = fetchUpcomingMatches();
                cachedMatches = matches;
                cachedAtMillis = System.currentTimeMillis();
                writeDiskCache(appContext, matches);
                MAIN_THREAD.post(() -> callback.onSuccess(matches));
            } catch (Exception e) {
                MAIN_THREAD.post(() -> callback.onFailure(e));
            }
        });
    }

    private static void writeDiskCache(Context context, List<Match> matches) {
        File file = new File(context.getCacheDir(), DISK_CACHE_FILE_NAME);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(new ArrayList<>(matches));
        } catch (IOException e) {
            // Best-effort cache -- a failed write just means the next cold start fetches live.
        }
    }

    @androidx.annotation.Nullable
    @SuppressWarnings("unchecked")
    private static List<Match> readDiskCache(Context context) {
        File file = new File(context.getCacheDir(), DISK_CACHE_FILE_NAME);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Match>) in.readObject();
        } catch (Exception e) {
            // Corrupt or incompatible (e.g. after an app update) -- ignore and fetch live.
            return null;
        }
    }

    private static List<Match> fetchUpcomingMatches() throws Exception {
        List<FixtureRecord> fixtures = fetchFixtureRecords();

        long cutoff = System.currentTimeMillis() - PAST_GRACE_MS;
        List<FixtureRecord> upcoming = new ArrayList<>();
        for (FixtureRecord fixture : fixtures) {
            if (fixture.kickoffMillis != null && fixture.kickoffMillis >= cutoff && !isCancelled(fixture.status)) {
                upcoming.add(fixture);
            }
        }
        Collections.sort(upcoming, Comparator.comparingLong(f -> f.kickoffMillis));
        if (upcoming.size() > MAX_UPCOMING) {
            upcoming = upcoming.subList(0, MAX_UPCOMING);
        }

        Set<Integer> clubIds = new HashSet<>();
        Set<Integer> groundIds = new HashSet<>();
        for (FixtureRecord fixture : upcoming) {
            if (fixture.homeClubId > 0) clubIds.add(fixture.homeClubId);
            if (fixture.awayClubId > 0) clubIds.add(fixture.awayClubId);
            if (fixture.groundId > 0) groundIds.add(fixture.groundId);
        }

        Set<Integer> competitionIds = new HashSet<>();
        for (FixtureRecord fixture : upcoming) {
            if (fixture.competitionTermId > 0) competitionIds.add(fixture.competitionTermId);
        }

        Map<Integer, NamedEntity> clubsById = fetchEntities("club", clubIds);
        Map<Integer, GroundInfo> groundsById = fetchGrounds(groundIds);
        Map<Integer, String> competitionNames = fetchCompetitionNames(competitionIds);

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE · d MMM", Locale.US);
        dateFormat.setTimeZone(ATHENS);
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.US);
        timeFormat.setTimeZone(ATHENS);

        List<Match> matches = new ArrayList<>();
        for (FixtureRecord fixture : upcoming) {
            NamedEntity home = clubsById.get(fixture.homeClubId);
            NamedEntity away = clubsById.get(fixture.awayClubId);
            GroundInfo ground = groundsById.get(fixture.groundId);

            String homeTeam = home != null ? home.displayName : fallback(fixture.homeTeamNameLegacy, "TBD");
            String awayTeam = away != null ? away.displayName : fallback(fixture.awayTeamNameLegacy, "TBD");
            String venue = ground != null ? ground.displayName : fallback(fixture.groundNameLegacy, "Venue TBC");
            String area = ground != null ? ground.area : venue;
            String transitNote = nonEmpty(fixture.transitNote)
                    ? htmlUnescape(fixture.transitNote) : "Transit info not available yet";

            String competitionLabel = competitionNames.get(fixture.competitionTermId);
            if (!nonEmpty(competitionLabel)) {
                competitionLabel = fixture.tier.label;
            }

            Date kickoff = new Date(fixture.kickoffMillis);
            // No dedicated "derby" field exists in the schema yet, so this is always null for now.
            matches.add(new Match(
                    fixture.tier,
                    competitionLabel,
                    dateFormat.format(kickoff),
                    timeFormat.format(kickoff),
                    homeTeam,
                    awayTeam,
                    venue,
                    area,
                    transitNote,
                    null,
                    ground != null ? ground.lat : null,
                    ground != null ? ground.lng : null,
                    nonEmpty(fixture.doorPrice) ? htmlUnescape(fixture.doorPrice) : null,
                    nonEmpty(fixture.vibeNote) ? htmlUnescape(fixture.vibeNote) : null));
        }
        return matches;
    }

    private static List<FixtureRecord> fetchFixtureRecords() throws Exception {
        List<FixtureRecord> result = new ArrayList<>();
        for (int page = 1; page <= MAX_PAGES; page++) {
            String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/fixture?per_page=" + PAGE_SIZE
                    + "&page=" + page + "&_fields=id,competition,meta";
            JSONArray array = HttpUtil.getJsonArray(url);
            if (array.length() == 0) {
                break;
            }
            for (int i = 0; i < array.length(); i++) {
                result.add(parseFixture(array.getJSONObject(i)));
            }
            if (array.length() < PAGE_SIZE) {
                break;
            }
        }
        return result;
    }

    private static FixtureRecord parseFixture(JSONObject obj) {
        FixtureRecord record = new FixtureRecord();
        JSONArray competitionIds = obj.optJSONArray("competition");
        record.tier = TierMapper.fromCompetitionTerms(competitionIds);
        // Each fixture carries exactly one competition term in practice; take the first.
        record.competitionTermId = (competitionIds != null && competitionIds.length() > 0)
                ? competitionIds.optInt(0, 0) : 0;

        JSONObject meta = obj.optJSONObject("meta");
        if (meta != null) {
            record.kickoffMillis = parseKickoff(meta.optString("ag_kickoff", ""));
            record.homeClubId = meta.optInt("ag_home_club_id", 0);
            record.awayClubId = meta.optInt("ag_away_club_id", 0);
            record.groundId = meta.optInt("ag_ground_id", 0);
            record.status = meta.optString("ag_status", "");
            record.transitNote = meta.optString("ag_transit_note", "");
            record.doorPrice = meta.optString("ag_door_price", "");
            record.vibeNote = meta.optString("ag_vibe_note", "");
            record.homeTeamNameLegacy = meta.optString("home_team_name", "");
            record.awayTeamNameLegacy = meta.optString("away_team_name", "");
            record.groundNameLegacy = meta.optString("ground_name", "");
        }
        return record;
    }

    @androidx.annotation.Nullable
    private static Long parseKickoff(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        for (String pattern : KICKOFF_PATTERNS) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setTimeZone(ATHENS);
                format.setLenient(false);
                return format.parse(value).getTime();
            } catch (ParseException ignored) {
                // try the next pattern
            }
        }
        return null;
    }

    private static boolean isCancelled(String status) {
        if (status == null) {
            return false;
        }
        String lower = status.toLowerCase(Locale.ROOT);
        return lower.contains("cancel") || lower.contains("postpon");
    }

    private static Map<Integer, NamedEntity> fetchEntities(String postType, Set<Integer> ids) throws Exception {
        Map<Integer, NamedEntity> result = new HashMap<>();
        for (List<Integer> chunk : chunk(ids, INCLUDE_CHUNK_SIZE)) {
            if (chunk.isEmpty()) {
                continue;
            }
            String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/" + postType + "?per_page=100&include="
                    + joinIds(chunk) + "&_fields=id,title,meta";
            JSONArray array = HttpUtil.getJsonArray(url);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                int id = obj.optInt("id", -1);
                if (id < 0) {
                    continue;
                }
                NamedEntity entity = new NamedEntity();
                String nameEn = optMetaString(obj, "ag_name_en");
                entity.displayName = nonEmpty(nameEn) ? nameEn : htmlUnescape(optTitle(obj));
                result.put(id, entity);
            }
        }
        return result;
    }

    private static Map<Integer, GroundInfo> fetchGrounds(Set<Integer> ids) throws Exception {
        Map<Integer, GroundInfo> result = new HashMap<>();
        for (List<Integer> chunk : chunk(ids, INCLUDE_CHUNK_SIZE)) {
            if (chunk.isEmpty()) {
                continue;
            }
            String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/ground?per_page=100&include="
                    + joinIds(chunk) + "&_fields=id,title,meta";
            JSONArray array = HttpUtil.getJsonArray(url);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                int id = obj.optInt("id", -1);
                if (id < 0) {
                    continue;
                }
                String nameEn = optMetaString(obj, "ag_name_en");
                String address = optMetaString(obj, "ag_address");

                GroundInfo ground = new GroundInfo();
                ground.displayName = nonEmpty(nameEn) ? nameEn : htmlUnescape(optTitle(obj));
                ground.area = nonEmpty(address) ? address.split(",")[0].trim() : ground.displayName;
                ground.lat = optMetaDouble(obj, "ag_lat");
                ground.lng = optMetaDouble(obj, "ag_lng");
                // 0,0 is the unset default for these meta fields, not a real Athens location.
                if (ground.lat != null && ground.lng != null && ground.lat == 0 && ground.lng == 0) {
                    ground.lat = null;
                    ground.lng = null;
                }
                result.put(id, ground);
            }
        }
        return result;
    }

    private static Map<Integer, String> fetchCompetitionNames(Set<Integer> ids) throws Exception {
        Map<Integer, String> result = new HashMap<>();
        for (List<Integer> chunk : chunk(ids, INCLUDE_CHUNK_SIZE)) {
            if (chunk.isEmpty()) {
                continue;
            }
            String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/competition?per_page=100&include="
                    + joinIds(chunk) + "&_fields=id,name";
            JSONArray array = HttpUtil.getJsonArray(url);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                int id = obj.optInt("id", -1);
                if (id < 0) {
                    continue;
                }
                // Taxonomy terms return "name" as a plain string, unlike a post's {rendered} title.
                result.put(id, htmlUnescape(obj.optString("name", "")));
            }
        }
        return result;
    }

    private static String optTitle(JSONObject obj) {
        JSONObject title = obj.optJSONObject("title");
        return title != null ? title.optString("rendered", "") : "";
    }

    private static String optMetaString(JSONObject obj, String key) {
        JSONObject meta = obj.optJSONObject("meta");
        return meta != null ? meta.optString(key, "") : "";
    }

    @androidx.annotation.Nullable
    private static Double optMetaDouble(JSONObject obj, String key) {
        JSONObject meta = obj.optJSONObject("meta");
        if (meta == null || !meta.has(key)) {
            return null;
        }
        return meta.optDouble(key, 0);
    }

    private static List<List<Integer>> chunk(Set<Integer> ids, int size) {
        List<Integer> all = new ArrayList<>(ids);
        List<List<Integer>> chunks = new ArrayList<>();
        for (int i = 0; i < all.size(); i += size) {
            chunks.add(all.subList(i, Math.min(all.size(), i + size)));
        }
        if (chunks.isEmpty()) {
            chunks.add(Collections.emptyList());
        }
        return chunks;
    }

    private static String joinIds(List<Integer> ids) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(ids.get(i));
        }
        return builder.toString();
    }

    private static boolean nonEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String fallback(String legacy, String defaultValue) {
        return nonEmpty(legacy) ? htmlUnescape(legacy) : defaultValue;
    }

    private static String htmlUnescape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&amp;", "&")
                .replace("&#8211;", "–")
                .replace("&#8212;", "—")
                .replace("&#8216;", "‘")
                .replace("&#8217;", "’")
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .trim();
    }

    private static final class FixtureRecord {
        Match.Tier tier;
        int competitionTermId;
        Long kickoffMillis;
        int homeClubId;
        int awayClubId;
        int groundId;
        String status;
        String transitNote;
        String doorPrice;
        String vibeNote;
        String homeTeamNameLegacy;
        String awayTeamNameLegacy;
        String groundNameLegacy;
    }

    private static final class NamedEntity {
        String displayName;
    }

    private static final class GroundInfo {
        String displayName;
        String area;
        Double lat;
        Double lng;
    }
}
