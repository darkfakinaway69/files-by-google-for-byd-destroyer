package app.mapsvoice.extension;

import android.content.Context;
import android.content.pm.PackageInstaller;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "Install apps" (Files): keeps Files from cancelling an install the user has just confirmed.
 * <p>
 * Files installs an APK with an installer session, and cancels it ("Canceling…") when the system's "Do you want to
 * install this app?" screen closes with any result but OK. Android's own installer never gives that result: on Install
 * it tells the session "accepted" and closes, which counts as "cancelled". When the user says no, it tells the session,
 * and Files gets that as the install's own status, so the screen's result isn't needed.
 * <p>
 * Only a screen that closed without an answer (for example, installs from Files not allowed) leaves the session
 * waiting: after {@link #WAIT_MS}, such a session is cancelled as Files would have.
 */
@SuppressWarnings("unused")
public final class FilesInstall {
    private static final String TAG = "FilesInstall";
    private static final long WAIT_MS = 10_000;
    /** A session waiting for an answer is at 0.8 (all copied); once accepted, it goes on from there. */
    private static final float WAITING = 0.85f;

    private FilesInstall() {
    }

    /** In place of Files' cancel, when the confirmation screen closed without OK. [installer]: Files' own installer. */
    public static void confirmationClosed(Object installer) {
        try {
            Set<Integer> waiting = waiting();
            Log.i(TAG, "confirmation closed, waiting sessions: " + waiting);
            if (waiting.isEmpty()) return;
            new Handler(Looper.getMainLooper()).postDelayed(() -> checkAnswered(installer, waiting), WAIT_MS);
        } catch (Throwable t) {
            Log.w(TAG, "could not check the install", t);
        }
    }

    private static void checkAnswered(Object installer, Set<Integer> before) {
        try {
            // Files drops its older sessions when it starts another install: that one isn't in [before].
            Set<Integer> waiting = waiting();
            waiting.retainAll(before);
            if (waiting.isEmpty()) return;
            Log.i(TAG, "no answer from the installer, cancelling " + waiting);
            cancel(installer);
        } catch (Throwable t) {
            Log.w(TAG, "could not cancel the install", t);
        }
    }

    /** Files' install sessions that nobody has accepted (or refused: those are gone). */
    private static Set<Integer> waiting() throws ReflectiveOperationException {
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        List<PackageInstaller.SessionInfo> sessions =
                context.getPackageManager().getPackageInstaller().getMySessions();
        Set<Integer> waiting = new HashSet<>();
        for (PackageInstaller.SessionInfo session : sessions) {
            if (session.getProgress() < WAITING) waiting.add(session.getSessionId());
        }
        return waiting;
    }

    /** Files' own cancel. Its body is written by the patch. */
    private static void cancel(Object installer) {
        throw new UnsupportedOperationException("not patched");
    }
}
