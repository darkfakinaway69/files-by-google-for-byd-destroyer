package app.mapsvoice.extension.display;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;
import android.view.Display;

import app.mapsvoice.extension.settings.BydSettings;

/**
 * "Display size" (Files): Files' own display density, for Files only. Ported from the Maps patch of the same name
 * (google-maps-automotive-for-byd-destroyer, based on fangkampanat's UI density).
 * <p>
 * The choice is a scale of the system's density (75% to 150%), kept in Files' preferences and applied when Files'
 * Application and its activities attach their base context, so a new choice applies after Files restarts. With
 * nothing chosen Files keeps the system's size.
 * <p>
 * Chosen in Settings › Morphe BYD Settings › Display size.
 */
@SuppressWarnings("unused")
public final class DisplaySize {
    public static final String TITLE = "Display size";
    private static final String TAG = "DisplaySize";
    private static final String PREFERENCES = "mapsvoice_display_size";
    private static final String KEY_PERCENT = "scale_percent";
    /** Percent of the system's density; 100 keeps it. */
    private static final int[] CHOICES = {75, 85, 100, 115, 130, 150};
    private static final String[] NAMES = {"Smallest", "Smaller", "Default", "Larger", "Larger still", "Largest"};
    private static boolean logged;

    private DisplaySize() {
    }

    /** The chosen scale in percent; 100 when nothing (or something unknown) is stored. */
    static int chosenPercent(Context context) {
        try {
            int value = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_PERCENT, 100);
            for (int choice : CHOICES) if (choice == value) return value;
            Log.w(TAG, "unknown stored scale " + value);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the display size", t);
        }
        return 100;
    }

    private static int systemDpi() {
        return Resources.getSystem().getConfiguration().densityDpi;
    }

    private static int dpi(int percent) {
        return Math.round(systemDpi() * percent / 100f);
    }

    // Injection points.

    /** The start of Files' Application attachBaseContext. */
    public static Context wrap(Context base) {
        return configured(base, true);
    }

    /**
     * The start of attachBaseContext in the activities' shared base class (AppCompatActivity). The activity keeps its
     * own context as its base and takes only the resources, assets and theme of the configured one.
     */
    public static Context wrapActivity(Context base) {
        Context configured = configured(base, base == null || onMainDisplay(base));
        if (configured == base || configured == null) return configured;
        return new Configured(base, configured);
    }

    private static Context configured(Context base, boolean apply) {
        if (base == null || !apply) return base;
        try {
            int percent = chosenPercent(base);
            if (percent == 100) return base;
            int target = dpi(percent);
            int now = base.getResources().getConfiguration().densityDpi;
            if (now == target) return base;
            Configuration override = new Configuration();
            override.densityDpi = target;
            Context wrapped = base.createConfigurationContext(override);
            if (!logged) {
                logged = true;
                Log.i(TAG, "display size " + percent + "% = " + target + " dpi (system " + systemDpi() + " dpi)");
            }
            return wrapped;
        } catch (Throwable t) {
            Log.w(TAG, "could not apply the display size", t);
            return base;
        }
    }

    /** Other displays (such as a launcher's virtual display) keep the density their owner set. */
    private static boolean onMainDisplay(Context base) {
        try {
            Display display = base.getDisplay();
            if (display == null || display.getDisplayId() == Display.DEFAULT_DISPLAY) return true;
            return base.getResources().getConfiguration().densityDpi == systemDpi();
        } catch (Throwable t) {
            return true;   // no display yet: as the main display
        }
    }

    /** An activity's own context with the resources of the configured one. */
    private static final class Configured extends ContextWrapper {
        private final Context configured;

        Configured(Context base, Context configured) {
            super(base);
            this.configured = configured;
        }

        @Override
        public Resources getResources() {
            return configured.getResources();
        }

        @Override
        public AssetManager getAssets() {
            return configured.getAssets();
        }

        @Override
        public Resources.Theme getTheme() {
            return configured.getTheme();
        }
    }

    // Morphe BYD Settings › Display size.

    /** Turned on by the patch (Morphe BYD Settings lists it). */
    public static boolean patched() {
        return false;
    }

    public static String summary(Context context) {
        return label(chosenPercent(context));
    }

    public static void choose(Activity host) {
        int current = chosenPercent(host);
        CharSequence[] labels = new CharSequence[CHOICES.length];
        int checked = 0;
        for (int i = 0; i < CHOICES.length; i++) {
            labels[i] = BydSettings.twoLines(host, NAMES[i], CHOICES[i] + "%, " + dpi(CHOICES[i]) + " dpi");
            if (CHOICES[i] == current) checked = i;
        }
        BydSettings.show(host, BydSettings.builder(host)
                .setTitle(TITLE)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (CHOICES[which] != current) confirmRestart(host, CHOICES[which]);
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    private static void confirmRestart(Activity host, int percent) {
        BydSettings.show(host, BydSettings.builder(host)
                .setTitle(TITLE)
                .setMessage("Files restarts to use " + label(percent) + ".")
                .setPositiveButton("Restart", (dialog, which) -> {
                    // commit, not apply: the process ends right after.
                    host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                            .putInt(KEY_PERCENT, percent).commit();
                    restart(host);
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    private static String label(int percent) {
        String name = "Default";
        for (int i = 0; i < CHOICES.length; i++) if (CHOICES[i] == percent) name = NAMES[i];
        return name + " (" + percent + "%, " + dpi(percent) + " dpi)";
    }

    /**
     * Starts Files again from its own activity, while Files is still in front (Android 14 and later block a relaunch
     * scheduled from the background), then ends this process so the new one reads the new size.
     */
    private static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null && launch.getComponent() != null) {
                host.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not start Files again", t);
        }
        Runtime.getRuntime().exit(0);
    }
}
