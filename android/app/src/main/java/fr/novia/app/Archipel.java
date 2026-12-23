package fr.novia.app;

import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

import com.google.androidbrowserhelper.trusted.LauncherActivity;

import java.util.Calendar;

/** Le widget : l'archipel filmé en boucle (jour, nuit, Noël), et l'état réel des agents lu toutes les 30 minutes. */
public class Archipel extends AppWidgetProvider {
    static final String SITE = "https://doriansucfayant-gif.github.io/novia-planning/#agents";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager gestion, int[] ids) {
        RemoteViews vue = new RemoteViews(ctx.getPackageName(), R.layout.archipel);
        vue.setImageViewResource(R.id.film, film(Calendar.getInstance()));
        Intent ouvrir = new Intent(ctx, LauncherActivity.class).setData(Uri.parse(SITE)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        vue.setOnClickPendingIntent(android.R.id.background, PendingIntent.getActivity(ctx, 0, ouvrir, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        gestion.updateAppWidget(ids, vue);

        // l'état des agents : Google met parfois plus de 10 secondes à répondre, trop pour un widget, donc une petite tâche s'en charge
        ctx.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(1, new ComponentName(ctx, Etat.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build());
    }

    static int film(Calendar c) {
        double h = c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60.0;
        boolean nuit = h < 7.5 || h >= 17.5, noel = c.get(Calendar.MONTH) == Calendar.DECEMBER && c.get(Calendar.DAY_OF_MONTH) <= 27;
        return noel ? (nuit ? R.drawable.noel_nuit : R.drawable.noel_jour) : (nuit ? R.drawable.rien_nuit : R.drawable.rien_jour);
    }
}
