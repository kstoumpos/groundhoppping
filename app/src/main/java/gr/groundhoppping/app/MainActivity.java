package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Home screen: the weekly Match Radar feed. Sample fixtures until a real backend exists. */
public class MainActivity extends AppCompatActivity {

    @Nullable
    private Match.Tier selectedTier = null;

    private RadarAdapter adapter;
    private TextView chipAll;
    private TextView chipPro;
    private TextView chipAmateur;
    private TextView chipWomens;
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emptyState = findViewById(R.id.txt_empty_state);

        RecyclerView recyclerView = findViewById(R.id.recycler_matches);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RadarAdapter(buildRows(selectedTier), this::openMatchDetail);
        recyclerView.setAdapter(adapter);

        chipAll = findViewById(R.id.chip_all);
        chipPro = findViewById(R.id.chip_pro);
        chipAmateur = findViewById(R.id.chip_amateur);
        chipWomens = findViewById(R.id.chip_womens);

        chipAll.setOnClickListener(v -> applyFilter(null));
        chipPro.setOnClickListener(v -> applyFilter(Match.Tier.PRO));
        chipAmateur.setOnClickListener(v -> applyFilter(Match.Tier.AMATEUR));
        chipWomens.setOnClickListener(v -> applyFilter(Match.Tier.WOMENS));
        updateChipStyles();

        findViewById(R.id.nav_map).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_guide).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GuideActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    private void openMatchDetail(Match match) {
        Intent intent = new Intent(MainActivity.this, MatchDetailActivity.class);
        intent.putExtra(MatchDetailActivity.EXTRA_MATCH, match);
        startActivity(intent);
    }

    private void applyFilter(@Nullable Match.Tier tier) {
        selectedTier = tier;
        updateChipStyles();
        List<RadarRow> rows = buildRows(selectedTier);
        adapter.submitRows(rows);
        emptyState.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateChipStyles() {
        styleChip(chipAll, selectedTier == null, R.drawable.bg_chip_active,
                R.drawable.bg_chip_outline_cream, R.color.navy_ink, R.color.cream_dim);
        styleChip(chipPro, selectedTier == Match.Tier.PRO, R.drawable.bg_chip_filled_orange,
                R.drawable.bg_chip_outline_orange, R.color.navy_ink, R.color.brand_orange);
        styleChip(chipAmateur, selectedTier == Match.Tier.AMATEUR, R.drawable.bg_chip_filled_green,
                R.drawable.bg_chip_outline_green, R.color.navy_ink, R.color.brand_green);
        styleChip(chipWomens, selectedTier == Match.Tier.WOMENS, R.drawable.bg_chip_filled_gold,
                R.drawable.bg_chip_outline_gold, R.color.navy_ink, R.color.brand_gold);
    }

    private void styleChip(TextView chip, boolean active, int activeBg, int inactiveBg,
                            int activeTextColor, int inactiveTextColor) {
        chip.setBackgroundResource(active ? activeBg : inactiveBg);
        chip.setTextColor(ContextCompat.getColor(this, active ? activeTextColor : inactiveTextColor));
    }

    private List<RadarRow> buildRows(@Nullable Match.Tier filter) {
        List<RadarRow> rows = new ArrayList<>();
        String currentDate = null;

        for (Match match : SampleMatches.all()) {
            if (filter != null && match.tier != filter) {
                continue;
            }
            if (!match.date.equals(currentDate)) {
                currentDate = match.date;
                rows.add(RadarRow.header(currentDate.toUpperCase(Locale.ROOT)));
            }
            rows.add(RadarRow.match(match));
        }

        return rows;
    }
}
