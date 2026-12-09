package gr.groundhoppping.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.content.res.ColorStateList;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Shows one fixture: kickoff details, how to get there, etiquette notes and venue info. */
public class MatchDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MATCH = "extra_match";

    @Override
    @SuppressWarnings("deprecation") // getSerializableExtra(String, Class) needs API 33; minSdk is 24.
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_detail);

        Match match = (Match) getIntent().getSerializableExtra(EXTRA_MATCH);
        if (match == null) {
            finish();
            return;
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_share).setOnClickListener(v -> shareMatch(match));
        findViewById(R.id.btn_directions).setOnClickListener(v -> openDirections(match));

        int tierColor = ContextCompat.getColor(this, match.tier.colorRes);

        TextView tier = findViewById(R.id.txt_tier);
        tier.setText(match.competitionLabel);
        tier.setTextColor(tierColor);

        ((TextView) findViewById(R.id.txt_home_team)).setText(match.homeTeam);
        ((TextView) findViewById(R.id.txt_away_team)).setText(match.awayTeam);
        ((TextView) findViewById(R.id.txt_time)).setText(match.time);
        ((TextView) findViewById(R.id.txt_date)).setText(match.date);
        ((TextView) findViewById(R.id.txt_venue)).setText(match.venue);
        ((TextView) findViewById(R.id.txt_venue_address)).setText(match.venue);
        ((TextView) findViewById(R.id.txt_transit)).setText(match.transitNote);

        LinearLayout derbyRow = findViewById(R.id.derby_row);
        LinearLayout behaveDerbyRow = findViewById(R.id.behave_derby_row);
        if (match.derbyWarning != null) {
            derbyRow.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txt_derby_warning)).setText(match.derbyWarning);

            behaveDerbyRow.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txt_behave_derby)).setText(match.derbyWarning);
        } else {
            derbyRow.setVisibility(View.GONE);
            behaveDerbyRow.setVisibility(View.GONE);
        }

        LinearLayout vibeRow = findViewById(R.id.vibe_row);
        if (match.vibeNote != null) {
            vibeRow.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txt_vibe)).setText(match.vibeNote);
        } else {
            vibeRow.setVisibility(View.GONE);
        }

        LinearLayout doorPriceRow = findViewById(R.id.door_price_row);
        if (match.doorPrice != null) {
            doorPriceRow.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.txt_door_price)).setText(match.doorPrice);
        } else {
            doorPriceRow.setVisibility(View.GONE);
        }

        setUpVenueMap(match);

        ImageView back = findViewById(R.id.btn_back);
        ImageViewCompat.setImageTintList(back, ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.cream)));
    }

    private void setUpVenueMap(Match match) {
        View mapFragmentView = findViewById(R.id.venue_map_fragment);
        View mapFallback = findViewById(R.id.txt_map_preview_fallback);

        if (match.lat == null || match.lng == null) {
            mapFragmentView.setVisibility(View.GONE);
            mapFallback.setVisibility(View.VISIBLE);
            return;
        }

        mapFragmentView.setVisibility(View.VISIBLE);
        mapFallback.setVisibility(View.GONE);

        FragmentManager fragmentManager = getSupportFragmentManager();
        SupportMapFragment mapFragment = (SupportMapFragment) fragmentManager.findFragmentById(R.id.venue_map_fragment);
        if (mapFragment == null) {
            return;
        }
        LatLng venuePosition = new LatLng(match.lat, match.lng);
        mapFragment.getMapAsync(map -> {
            map.getUiSettings().setAllGesturesEnabled(false);
            map.getUiSettings().setMapToolbarEnabled(false);
            map.addMarker(new MarkerOptions().position(venuePosition));
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(venuePosition, 15f));
        });
    }

    private void shareMatch(Match match) {
        String text = getString(R.string.share_match_template,
                match.homeTeam, match.awayTeam, match.date, match.time);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.cd_share)));
    }

    private void openDirections(Match match) {
        String query;
        try {
            query = URLEncoder.encode(match.venue, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            query = match.venue.replace(" ", "+");
        }
        Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + query);
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }
}
