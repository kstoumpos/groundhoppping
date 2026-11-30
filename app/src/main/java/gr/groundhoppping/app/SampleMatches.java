package gr.groundhoppping.app;

import java.util.Arrays;
import java.util.List;

/** Static sample fixtures shared by the Home and Map screens, pending a real backend. */
public final class SampleMatches {

    private SampleMatches() {
    }

    public static final Match AEK_PANATHINAIKOS = new Match(
            Match.Tier.PRO, "Saturday · 28 Nov", "18:00", "AEK", "Panathinaikos",
            "Agia Sophia Stadium · Nea Filadelfeia", "Nea Filadelfeia", "Metro: Perissos · 10 min walk",
            "Derby — arrive 90 min early");

    public static final Match ILIOUPOLI_EGALEO = new Match(
            Match.Tier.AMATEUR, "Saturday · 28 Nov", "15:00", "Ilioupoli FC", "Egaleo FC",
            "Ilioupoli Municipal Ground", "Ilioupoli", "Free street parking nearby", null);

    public static final Match PERISTERI_GLYFADA = new Match(
            Match.Tier.WOMENS, "Saturday · 28 Nov", "17:00", "Peristeri WFC", "AO Glyfada",
            "Peristeri Stadium", "Peristeri", "Bus 051 · stop at main gate", null);

    public static final Match OLYMPIACOS_OFI = new Match(
            Match.Tier.PRO, "Sunday · 29 Nov", "19:30", "Olympiacos", "OFI",
            "Georgios Karaiskakis Stadium · Piraeus", "Piraeus", "Metro: Piraeus · 15 min walk", null);

    public static final Match CHALANDRI_NEA_IONIA = new Match(
            Match.Tier.AMATEUR, "Sunday · 29 Nov", "11:00", "Chalandri AO", "Nea Ionia AO",
            "Chalandri Municipal Ground", "Chalandri", "12 min walk from Nomismatokopio stn.", null);

    public static List<Match> all() {
        return Arrays.asList(AEK_PANATHINAIKOS, ILIOUPOLI_EGALEO, PERISTERI_GLYFADA,
                OLYMPIACOS_OFI, CHALANDRI_NEA_IONIA);
    }
}
