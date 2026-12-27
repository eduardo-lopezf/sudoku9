package app.sudokunueve;

import static app.sudokunueve.engine.Tr.t;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.widget.RemoteViews;

import app.sudokunueve.engine.Daily;
import app.sudokunueve.engine.LocalDate;
import app.sudokunueve.engine.Logic;
import app.sudokunueve.engine.Streak;

import java.util.Calendar;

/** Widget de la pantalla de inicio: reto de hoy y racha. */
public class Widget extends AppWidgetProvider {
    private static final String NEW_DAY = "app.sudokunueve.NEW_DAY";

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (NEW_DAY.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) refresh(c);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }

    @Override
    public void onDisabled(Context c) { alarms(c).cancel(newDay(c)); }

    private static AlarmManager alarms(Context c) { return (AlarmManager) c.getSystemService(Context.ALARM_SERVICE); }

    private static PendingIntent newDay(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, Widget.class).setAction(NEW_DAY),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Pone al día los widgets que haya y se cita para la medianoche. */
    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        ComponentName me = new ComponentName(c, Widget.class);
        if (m == null || m.getAppWidgetIds(me).length == 0) return;
        m.updateAppWidget(me, views(c));
        Calendar night = Calendar.getInstance();
        night.add(Calendar.DAY_OF_MONTH, 1);
        night.set(Calendar.HOUR_OF_DAY, 0);
        night.set(Calendar.MINUTE, 0);
        night.set(Calendar.SECOND, 5);
        // Sin despertar el teléfono ni pedir hora exacta: basta con que esté al día cuando se mire.
        alarms(c).set(AlarmManager.RTC, night.getTimeInMillis(), newDay(c));
    }

    private static RemoteViews views(Context c) {
        Store store = new Store(c);
        Lang.load(c, store);
        LocalDate now = LocalDate.now();
        Streak s = store.streak();
        boolean done = store.dayState(now) > 0;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.title, t("Reto de hoy"));
        v.setTextViewText(R.id.state, done ? t("Completado") : Logic.levelName(Daily.level(now)));
        v.setTextViewText(R.id.streak, MainActivity.streakText(s.current));
        boolean night = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Palette now_ = Palette.get(store.theme(night)), day = Palette.get(store.theme(false)), dark = Palette.get(store.theme(true));
        color(v, R.id.back, "setColorFilter", now_.surface, day.surface, dark.surface);
        color(v, R.id.title, "setTextColor", now_.muted, day.muted, dark.muted);
        color(v, R.id.state, "setTextColor", now_.accent, day.accent, dark.accent);
        color(v, R.id.streak, "setTextColor", now_.text, day.text, dark.text);
        Intent open = new Intent(c, MainActivity.class).setAction(MainActivity.OPEN_DAILY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }

    /** Desde Android 12 el widget cambia solo entre día y noche; antes, al siguiente repaso. */
    private static void color(RemoteViews v, int id, String method, int now, int day, int night) {
        if (Build.VERSION.SDK_INT >= 31) v.setColorInt(id, method, day, night);
        else v.setInt(id, method, now);
    }
}
