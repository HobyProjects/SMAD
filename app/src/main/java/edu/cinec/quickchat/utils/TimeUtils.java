package edu.cinec.quickchat.utils;

import android.content.Context;

import java.util.Calendar;
import java.util.Locale;

public final class TimeUtils {
    private TimeUtils() {}

    public static String formatChatTime(Context ctx, long epochMillis) {
        Calendar now = Calendar.getInstance();
        Calendar ts  = Calendar.getInstance();
        ts.setTimeInMillis(epochMillis);

        if (isSameDay(now, ts)) {
            return android.text.format.DateFormat.getTimeFormat(ctx).format(ts.getTime()); // e.g., 10:43 AM
        }

        Calendar yest = (Calendar) now.clone();
        yest.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(yest, ts)) {
            return "Yesterday, " + android.text.format.DateFormat.getTimeFormat(ctx).format(ts.getTime());
        }

        Calendar weekAgo = (Calendar) now.clone();
        weekAgo.add(Calendar.DAY_OF_YEAR, -7);
        if (ts.after(weekAgo)) {
            java.text.SimpleDateFormat fmt =
                    new java.text.SimpleDateFormat("EEE h:mm a", Locale.getDefault());
            return fmt.format(ts.getTime());
        }

        if (now.get(Calendar.YEAR) == ts.get(Calendar.YEAR)) {
            java.text.SimpleDateFormat fmt =
                    new java.text.SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());
            return fmt.format(ts.getTime());
        }

        java.text.SimpleDateFormat fmt =
                new java.text.SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault());
        return fmt.format(ts.getTime());
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.ERA)  == b.get(Calendar.ERA)
                && a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
