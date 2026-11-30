package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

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

        findViewById(R.id.nav_map).setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_coming_soon, Toast.LENGTH_SHORT).show());
        findViewById(R.id.nav_guide).setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_coming_soon, Toast.LENGTH_SHORT).show());
    }

    private List<RadarRow> buildRows() {
        List<RadarRow> rows = new ArrayList<>();

        rows.add(RadarRow.header("SATURDAY · 28 NOV"));
        rows.add(RadarRow.match(new Match(
                Match.Tier.PRO, "Saturday · 28 Nov", "18:00", "AEK", "Panathinaikos",
                "Agia Sophia Stadium · Nea Filadelfeia", "Metro: Perissos · 10 min walk",
                "Derby — arrive 90 min early")));
        rows.add(RadarRow.match(new Match(
                Match.Tier.AMATEUR, "Saturday · 28 Nov", "15:00", "Ilioupoli FC", "Egaleo FC",
                "Ilioupoli Municipal Ground", "Free street parking nearby", null)));
        rows.add(RadarRow.match(new Match(
                Match.Tier.WOMENS, "Saturday · 28 Nov", "17:00", "Peristeri WFC", "AO Glyfada",
                "Peristeri Stadium", "Bus 051 · stop at main gate", null)));

        rows.add(RadarRow.header("SUNDAY · 29 NOV"));
        rows.add(RadarRow.match(new Match(
                Match.Tier.PRO, "Sunday · 29 Nov", "19:30", "Olympiacos", "OFI",
                "Georgios Karaiskakis Stadium · Piraeus", "Metro: Piraeus · 15 min walk", null)));
        rows.add(RadarRow.match(new Match(
                Match.Tier.AMATEUR, "Sunday · 29 Nov", "11:00", "Chalandri AO", "Nea Ionia AO",
                "Chalandri Municipal Ground", "12 min walk from Nomismatokopio stn.", null)));

        return rows;
    }
}
