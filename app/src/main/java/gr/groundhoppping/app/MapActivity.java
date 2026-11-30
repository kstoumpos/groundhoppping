package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Arrays;
import java.util.List;

/** A stylised map of this week's fixtures. No live map tiles yet, so pins sit on a static
 *  illustrated basemap at fixed positions rather than real coordinates. */
public class MapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        bindPin(R.id.pin_1, R.id.pin_1_label, SampleMatches.AEK_PANATHINAIKOS);
        bindPin(R.id.pin_2, R.id.pin_2_label, SampleMatches.ILIOUPOLI_EGALEO);
        bindPin(R.id.pin_3, R.id.pin_3_label, SampleMatches.PERISTERI_GLYFADA);
        bindPin(R.id.pin_4, R.id.pin_4_label, SampleMatches.OLYMPIACOS_OFI);
        bindPin(R.id.pin_5, R.id.pin_5_label, SampleMatches.CHALANDRI_NEA_IONIA);

        populateNearbyStrip();

        findViewById(R.id.btn_locate).setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_coming_soon, Toast.LENGTH_SHORT).show());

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
    }

    private void bindPin(int pinId, int labelId, Match match) {
        TextView label = findViewById(labelId);
        label.setText(getString(R.string.pin_label_format, match.area, match.time));
        findViewById(pinId).setOnClickListener(v -> openDetail(match));
    }

    private void populateNearbyStrip() {
        LinearLayout strip = findViewById(R.id.nearby_strip);
        List<Match> nearby = Arrays.asList(
                SampleMatches.AEK_PANATHINAIKOS,
                SampleMatches.ILIOUPOLI_EGALEO,
                SampleMatches.PERISTERI_GLYFADA);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Match match : nearby) {
            View card = inflater.inflate(R.layout.item_nearby_match, strip, false);

            TextView tier = card.findViewById(R.id.txt_tier);
            tier.setText(match.tier.label);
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
