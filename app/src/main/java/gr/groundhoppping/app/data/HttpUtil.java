package gr.groundhoppping.app.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Minimal GET-and-parse-JSON helper, built on HttpURLConnection to avoid new dependencies. */
final class HttpUtil {

    private static final int TIMEOUT_MS = 15_000;

    private HttpUtil() {
    }

    static JSONArray getJsonArray(String url) throws IOException, JSONException {
        HttpURLConnection connection = openGet(url);
        try {
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_BAD_REQUEST) {
                // WP returns 400 (rest_post_invalid_page_number) once page exceeds the total —
                // treat that as "no more results" rather than an error.
                return new JSONArray();
            }
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Unexpected response " + status + " from " + url);
            }
            return new JSONArray(readBody(connection.getInputStream()));
        } finally {
            connection.disconnect();
        }
    }

    static JSONObject getJsonObject(String url) throws IOException, JSONException {
        HttpURLConnection connection = openGet(url);
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Unexpected response " + status + " from " + url);
            }
            return new JSONObject(readBody(connection.getInputStream()));
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection openGet(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }

    private static String readBody(InputStream inputStream) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
