package gr.groundhoppping.app.data;

/** WordPress REST API endpoint for the user's groundhopping.gr install. */
public final class ApiConfig {

    /**
     * Only reachable on the same LAN as the WordPress install (it's a .local / mDNS hostname).
     * The app must be run on a device on that network — it will not resolve over mobile data
     * or from an emulator outside the LAN.
     */
    public static final String BASE_URL = "http://groundhopping.local";

    private ApiConfig() {
    }
}
