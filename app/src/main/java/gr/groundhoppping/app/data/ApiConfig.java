package gr.groundhoppping.app.data;

import gr.groundhoppping.app.BuildConfig;

/** WordPress REST API endpoint for the user's groundhopping.gr install. */
public final class ApiConfig {

    /**
     * Defaults to the live site, set via BuildConfig.API_BASE_URL (which reads API_BASE_URL
     * from local.properties, falling back to https://groundhopping.gr). Override it in
     * local.properties to point at a local dev install instead.
     */
    public static final String BASE_URL = BuildConfig.API_BASE_URL;

    private ApiConfig() {
    }
}
