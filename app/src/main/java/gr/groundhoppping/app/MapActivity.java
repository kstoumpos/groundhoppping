package gr.groundhoppping.app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import gr.groundhoppping.app.data.ApiConfig;
import gr.groundhoppping.app.data.FixtureRepository;

/** A real Google Map of upcoming fixtures, pinned at their actual ground coordinates. */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Roughly central Athens — the camera's starting point before real pins load.
    private static final LatLng ATHENS_CENTER = new LatLng(37.9838, 23.7275);

    @Nullable
    private Match.Tier selectedTier = null;

    private List<Match> allMatches = new ArrayList<>();
    private final Map<Marker, Match> matchesByMarker = new HashMap<>();
    @Nullable
    private GoogleMap googleMap;

    private TextView chipAll;
    private TextView chipPro;
    private TextView chipAmateur;
    private TextView chipWomens;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        if (!BuildConfig.HAS_MAPS_API_KEY) {
            // Without a key, the map fragment stays blank with no indication why -- the
            // SupportMapFragment either fails to initialize or shows a bare "for developers
            // only" placeholder, and onMapReady may never fire, so no markers render either.
            findViewById(R.id.txt_missing_maps_key).setVisibility(View.VISIBLE);
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        chipAll = findViewById(R.id.map_chip_all);
        chipPro = findViewById(R.id.map_chip_pro);
        chipAmateur = findViewById(R.id.map_chip_amateur);
        chipWomens = findViewById(R.id.map_chip_womens);

        chipAll.setOnClickListener(v -> applyFilter(null));
        chipPro.setOnClickListener(v -> applyFilter(Match.Tier.PRO));
        chipAmateur.setOnClickListener(v -> applyFilter(Match.Tier.AMATEUR));
        chipWomens.setOnClickListener(v -> applyFilter(Match.Tier.WOMENS));
        updateChipStyles();

        findViewById(R.id.btn_locate).setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_coming_soon, Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_zoom_in).setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.animateCamera(CameraUpdateFactory.zoomIn());
            }
        });
        findViewById(R.id.btn_zoom_out).setOnClickListener(v -> {
            if (googleMap != null) {
                googleMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });

        findViewById(R.id.nav_radar).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_guide).setOnClickListener(v -> {
            Intent intent = new Intent(this, GuideActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_blog).setOnClickListener(v -> {
            Intent intent = new Intent(this, BlogActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reloads every time this screen becomes visible, not just on first create, so
        // data doesn't go stale if the app sat backgrounded for a while.
        loadMatches();
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        map.getUiSettings().setZoomControlsEnabled(false);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(ATHENS_CENTER, 11f));
        map.setOnInfoWindowClickListener(marker -> {
            Match match = matchesByMarker.get(marker);
            if (match != null) {
                openDetail(match);
            }
        });
        renderMarkers();
    }

    private void loadMatches() {
        FixtureRepository.loadUpcomingMatches(this, new FixtureRepository.Callback() {
            @Override
            public void onSuccess(List<Match> matches) {
                allMatches = matches;
                renderMarkers();
                populateNearbyStrip();
            }

            @Override
            public void onFailure(Exception error) {
                Toast.makeText(MapActivity.this, describeLoadError(error), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String describeLoadError(Exception error) {
        String cause = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
        return getString(R.string.load_matches_error_format, ApiConfig.BASE_URL, cause);
    }

    private void renderMarkers() {
        if (googleMap == null) {
            return;
        }
        googleMap.clear();
        matchesByMarker.clear();

        List<LatLng> positions = new ArrayList<>();
        for (Match match : allMatches) {
            if (selectedTier != null && match.tier != selectedTier) {
                continue;
            }
            if (match.lat == null || match.lng == null) {
                continue;
            }
            LatLng position = new LatLng(match.lat, match.lng);
            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(getString(R.string.vs_teams_format, match.homeTeam, match.awayTeam))
                    .snippet(getString(R.string.pin_label_format, match.area, match.time))
                    .icon(pinIcon(match.tier.colorRes)));
            if (marker != null) {
                matchesByMarker.put(marker, match);
            }
            positions.add(position);
        }

        if (positions.size() == 1) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(positions.get(0), 14f));
        } else if (positions.size() > 1) {
            LatLngBounds.Builder bounds = new LatLngBounds.Builder();
            for (LatLng position : positions) {
                bounds.include(position);
            }
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 120));
        }
    }

    private BitmapDescriptor pinIcon(@ColorRes int colorRes) {
        Drawable drawable = ContextCompat.getDrawable(this, R.drawable.ic_map_pin);
        if (drawable == null) {
            return BitmapDescriptorFactory.defaultMarker();
        }
        drawable = drawable.mutate();
        drawable.setTint(ContextCompat.getColor(this, colorRes));
        int width = Math.max(drawable.getIntrinsicWidth(), 1);
        int height = Math.max(drawable.getIntrinsicHeight(), 1);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void applyFilter(@Nullable Match.Tier tier) {
        selectedTier = tier;
        updateChipStyles();
        renderMarkers();
        populateNearbyStrip();
    }

    private void updateChipStyles() {
        styleChip(chipAll, selectedTier == null, R.drawable.bg_chip_dark,
                R.drawable.bg_chip_white, R.color.cream, R.color.navy_ink);
        styleChip(chipPro, selectedTier == Match.Tier.PRO, R.drawable.bg_chip_filled_orange,
                R.drawable.bg_chip_white, R.color.black, R.color.brand_orange_dark);
        styleChip(chipAmateur, selectedTier == Match.Tier.AMATEUR, R.drawable.bg_chip_filled_green,
                R.drawable.bg_chip_white, R.color.navy_ink, R.color.brand_green_dark);
        styleChip(chipWomens, selectedTier == Match.Tier.WOMENS, R.drawable.bg_chip_filled_gold,
                R.drawable.bg_chip_white, R.color.navy_ink, R.color.brand_gold_dark);
    }

    private void styleChip(TextView chip, boolean active, int activeBg, int inactiveBg,
                            int activeTextColor, int inactiveTextColor) {
        chip.setBackgroundResource(active ? activeBg : inactiveBg);
        chip.setTextColor(ContextCompat.getColor(this, active ? activeTextColor : inactiveTextColor));
    }

    private void populateNearbyStrip() {
        LinearLayout strip = findViewById(R.id.nearby_strip);
        strip.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Match match : allMatches) {
            if (selectedTier != null && match.tier != selectedTier) {
                continue;
            }
            View card = inflater.inflate(R.layout.item_nearby_match, strip, false);

            TextView tier = card.findViewById(R.id.txt_tier);
            tier.setText(match.competitionLabel);
            tier.setTextColor(ContextCompat.getColor(this, match.tier.colorRes));

            ((TextView) card.findViewById(R.id.txt_teams))
                    .setText(getString(R.string.vs_teams_format, match.homeTeam, match.awayTeam));
            ((TextView) card.findViewById(R.id.txt_meta))
                    .setText(getString(R.string.pin_label_format, match.time, match.area));

            card.setOnClickListener(v -> openDetail(match));
            strip.addView(card);
        }
    }

    private void openDetail(Match match) {
        Intent intent = new Intent(this, MatchDetailActivity.class);
        intent.putExtra(MatchDetailActivity.EXTRA_MATCH, match);
        startActivity(intent);
    }
}
