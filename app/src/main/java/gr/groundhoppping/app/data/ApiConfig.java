package gr.groundhoppping.app.data;

import gr.groundhoppping.app.BuildConfig;

/** WordPress REST API endpoint for the user's groundhopping.gr install. */
public final class ApiConfig {

    /**
     * Defaults to the site's .local (mDNS) hostname, set via BuildConfig.API_BASE_URL (which
     * reads API_BASE_URL from local.properties, falling back to http://groundhopping.local).
     * .local resolution on Android has real gaps — it's excluded over VPN or mobile data,
     * wasn't backported to Android 10/11, and doesn't work from an emulator's virtual network
     * at all — so if the app can't reach the site, override API_BASE_URL in local.properties
     * with the WordPress host's actual LAN IP instead.
     */
    public static final String BASE_URL = BuildConfig.API_BASE_URL;

    private ApiConfig() {
    }
}
