package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.LinkedHashMap;
import java.util.Map;

/** A stylised map of this week's fixtures. No live map tiles yet, so pins sit on a static
 *  illustrated basemap at fixed positions rather than real coordinates. */
public class MapActivity extends AppCompatActivity {

    @Nullable
    private Match.Tier selectedTier = null;

    private final Map<Integer, Match> pinsByViewId = new LinkedHashMap<>();
    private TextView chipAll;
    private TextView chipPro;
    private TextView chipAmateur;
    private TextView chipWomens;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        bindPin(R.id.pin_1, R.id.pin_1_label, SampleMatches.AEK_PANATHINAIKOS);
        bindPin(R.id.pin_2, R.id.pin_2_label, SampleMatches.ILIOUPOLI_EGALEO);
        bindPin(R.id.pin_3, R.id.pin_3_label, SampleMatches.PERISTERI_GLYFADA);
        bindPin(R.id.pin_4, R.id.pin_4_label, SampleMatches.OLYMPIACOS_OFI);
        bindPin(R.id.pin_5, R.id.pin_5_label, SampleMatches.CHALANDRI_NEA_IONIA);

        chipAll = findViewById(R.id.map_chip_all);
        chipPro = findViewById(R.id.map_chip_pro);
        chipAmateur = findViewById(R.id.map_chip_amateur);
        chipWomens = findViewById(R.id.map_chip_womens);

        chipAll.setOnClickListener(v -> applyFilter(null));
        chipPro.setOnClickListener(v -> applyFilter(Match.Tier.PRO));
        chipAmateur.setOnClickListener(v -> applyFilter(Match.Tier.AMATEUR));
        chipWomens.setOnClickListener(v -> applyFilter(Match.Tier.WOMENS));

        applyFilter(null);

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
        pinsByViewId.put(pinId, match);
    }

    private void applyFilter(@Nullable Match.Tier tier) {
        selectedTier = tier;
        updateChipStyles();

        for (Map.Entry<Integer, Match> entry : pinsByViewId.entrySet()) {
            boolean visible = selectedTier == null || entry.getValue().tier == selectedTier;
            findViewById(entry.getKey()).setVisibility(visible ? View.VISIBLE : View.GONE);
        }

        populateNearbyStrip();
    }

    private void updateChipStyles() {
        styleChip(chipAll, selectedTier == null, R.drawable.bg_chip_dark,
                R.drawable.bg_chip_white, R.color.cream, R.color.navy_ink);
        styleChip(chipPro, selectedTier == Match.Tier.PRO, R.drawable.bg_chip_filled_orange,
                R.drawable.bg_chip_white, R.color.cream, R.color.brand_orange);
        styleChip(chipAmateur, selectedTier == Match.Tier.AMATEUR, R.drawable.bg_chip_filled_green,
                R.drawable.bg_chip_white, R.color.cream, R.color.brand_green);
        styleChip(chipWomens, selectedTier == Match.Tier.WOMENS, R.drawable.bg_chip_filled_gold,
                R.drawable.bg_chip_white, R.color.cream, R.color.brand_gold);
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
        for (Match match : SampleMatches.all()) {
            if (selectedTier != null && match.tier != selectedTier) {
                continue;
            }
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
