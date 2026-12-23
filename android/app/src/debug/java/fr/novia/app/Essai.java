package fr.novia.app;

import android.app.Activity;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;
import android.widget.FrameLayout;

/** Pose le widget comme le ferait l'écran d'accueil (il faut d'abord : appwidget grantbind --package fr.novia.app). */
public class Essai extends Activity {
    AppWidgetHost hote;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        AppWidgetManager g = AppWidgetManager.getInstance(this);
        hote = new AppWidgetHost(this, 1);
        int id = hote.allocateAppWidgetId();
        if (!g.bindAppWidgetIdIfAllowed(id, new ComponentName(this, Archipel.class))) throw new IllegalStateException("widget refusé");
        float px = getResources().getDisplayMetrics().density;
        FrameLayout f = new FrameLayout(this);
        f.setPadding((int) (20 * px), (int) (80 * px), 0, 0);
        f.addView(hote.createView(this, id, g.getAppWidgetInfo(id)), (int) (350 * px), (int) (300 * px));
        setContentView(f);
        hote.startListening();
    }
}
