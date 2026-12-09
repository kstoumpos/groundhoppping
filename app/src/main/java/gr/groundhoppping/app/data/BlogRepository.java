package gr.groundhoppping.app.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import gr.groundhoppping.app.BlogPost;

/** Loads recent posts from the groundhopping.gr blog (the standard WordPress posts collection). */
public final class BlogRepository {

    public interface Callback {
        void onSuccess(List<BlogPost> posts);

        void onFailure(Exception error);
    }

    public interface ContentCallback {
        void onSuccess(String contentHtml);

        void onFailure(Exception error);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());
    private static final TimeZone ATHENS = TimeZone.getTimeZone("Europe/Athens");
    private static final int POST_COUNT = 20;

    private BlogRepository() {
    }

    public static void loadRecentPosts(Callback callback) {
        EXECUTOR.execute(() -> {
            try {
                List<BlogPost> posts = fetchRecentPosts();
                MAIN_THREAD.post(() -> callback.onSuccess(posts));
            } catch (Exception e) {
                MAIN_THREAD.post(() -> callback.onFailure(e));
            }
        });
    }

    /** Fetches a single post's full HTML content, for in-app reading. */
    public static void loadPostContent(int postId, ContentCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                String html = fetchPostContent(postId);
                MAIN_THREAD.post(() -> callback.onSuccess(html));
            } catch (Exception e) {
                MAIN_THREAD.post(() -> callback.onFailure(e));
            }
        });
    }

    private static String fetchPostContent(int postId) throws Exception {
        String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/posts/" + postId + "?_fields=content";
        JSONObject obj = HttpUtil.getJsonObject(url);
        JSONObject content = obj.optJSONObject("content");
        // Left as raw WordPress-rendered HTML -- a WebView decodes entities and tags itself,
        // unlike the plain-text excerpt shown in the list.
        return content != null ? content.optString("rendered", "") : "";
    }

    private static List<BlogPost> fetchRecentPosts() throws Exception {
        // wp/v2/posts is already sorted newest-first by default, so no client-side
        // pagination/sorting is needed here, unlike the fixture collection.
        String url = ApiConfig.BASE_URL + "/wp-json/wp/v2/posts?per_page=" + POST_COUNT
                + "&_fields=id,title,excerpt,date,link";
        JSONArray array = HttpUtil.getJsonArray(url);

        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        inputFormat.setTimeZone(ATHENS);
        SimpleDateFormat displayFormat = new SimpleDateFormat("d MMM yyyy", Locale.US);
        displayFormat.setTimeZone(ATHENS);

        List<BlogPost> posts = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            int id = obj.optInt("id", -1);
            String title = htmlUnescape(optRendered(obj, "title"));
            String excerpt = htmlUnescape(stripTags(optRendered(obj, "excerpt")));
            String link = obj.optString("link", "");
            if (id < 0 || title.isEmpty() || link.isEmpty()) {
                continue;
            }
            String dateDisplay = formatDate(obj.optString("date", ""), inputFormat, displayFormat);
            posts.add(new BlogPost(id, title, excerpt, dateDisplay, link));
        }
        return posts;
    }

    private static String optRendered(JSONObject obj, String key) {
        JSONObject field = obj.optJSONObject(key);
        return field != null ? field.optString("rendered", "") : "";
    }

    private static String formatDate(String raw, SimpleDateFormat inputFormat, SimpleDateFormat displayFormat) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        try {
            return displayFormat.format(inputFormat.parse(raw.trim()));
        } catch (ParseException e) {
            return "";
        }
    }

    private static String stripTags(String html) {
        return html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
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
}
