package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Home screen: the weekly Match Radar feed. Sample fixtures until a real backend exists. */
public class MainActivity extends AppCompatActivity {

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

        RecyclerView recyclerView = findViewById(R.id.recycler_matches);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new RadarAdapter(buildRows(), match -> {
            Intent intent = new Intent(MainActivity.this, MatchDetailActivity.class);
            intent.putExtra(MatchDetailActivity.EXTRA_MATCH, match);
            startActivity(intent);
        }));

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

    private List<RadarRow> buildRows() {
        List<RadarRow> rows = new ArrayList<>();

        rows.add(RadarRow.header("SATURDAY · 28 NOV"));
        rows.add(RadarRow.match(SampleMatches.AEK_PANATHINAIKOS));
        rows.add(RadarRow.match(SampleMatches.ILIOUPOLI_EGALEO));
        rows.add(RadarRow.match(SampleMatches.PERISTERI_GLYFADA));

        rows.add(RadarRow.header("SUNDAY · 29 NOV"));
        rows.add(RadarRow.match(SampleMatches.OLYMPIACOS_OFI));
        rows.add(RadarRow.match(SampleMatches.CHALANDRI_NEA_IONIA));

        return rows;
    }
}
