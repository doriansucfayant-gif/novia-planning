package fr.novia.app;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/** Lit le pointage public des agents et écrit leur état en bas du widget. */
public class Etat extends JobService {
    static final String POINTAGE = "https://script.google.com/macros/s/AKfycbzrYLY8D6QgT2Ye3FZh4QlPVdPpybRoYvjCyb_K4nFr5_wXkVCrjtFPVxrMZIPa5Rjs/exec";
    static final Map<String, String> NOMS = Map.of("radar", "Radar IA", "grok", "Grok", "gardien", "Gardien", "biscotte", "Biscotte",
            "muse", "Muse réseaux", "reels", "Agent réels", "prosp", "Prospection", "planning", "Planning", "cerveau", "Bibliothécaire");

    @Override
    public boolean onStartJob(JobParameters tache) {
        new Thread(() -> {
            boolean rate = false;
            try {
                RemoteViews texte = new RemoteViews(getPackageName(), R.layout.archipel);
                texte.setTextViewText(R.id.etat, etat(lire()));
                texte.setViewVisibility(R.id.etat, View.VISIBLE);
                AppWidgetManager g = AppWidgetManager.getInstance(this);
                g.partiallyUpdateAppWidget(g.getAppWidgetIds(new ComponentName(this, Archipel.class)), texte);
            } catch (Exception e) {
                Log.w("Archipel", "pointage illisible", e);
                rate = true;   // Android réessaie un peu plus tard
            }
            jobFinished(tache, rate);
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters tache) {
        return true;
    }

    static JSONObject lire() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(POINTAGE).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(45000);
        try (Scanner s = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) {
            return new JSONObject(s.next());
        }
    }

    /** « Tout va bien · Radar IA 12:26 » (dernier agent passé), ou le nombre de pannes. */
    static String etat(JSONObject d) throws Exception {
        int pannes = d.getJSONArray("pannes").length();
        if (pannes > 0) return pannes + (pannes > 1 ? " pannes" : " panne");
        JSONArray evts = d.getJSONArray("evts");
        String qui = null;
        long quand = 0;
        for (int i = 0; i < evts.length(); i++) {
            JSONArray e = evts.getJSONArray(i);
            if (NOMS.containsKey(e.getString(0)) && e.getLong(2) > quand) {
                qui = NOMS.get(e.getString(0));
                quand = e.getLong(2);
            }
        }
        return qui == null ? "Tout va bien" : "Tout va bien · " + qui + " " + new SimpleDateFormat("HH:mm", Locale.FRANCE).format(new Date(quand));
    }
}
