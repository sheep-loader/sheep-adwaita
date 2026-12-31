package sheep.adwaita;

import sheep.api.SheepApi;
import sheep.loader.api.SheepLogger;

/** Central logger that prefixes every message with [sheep-adwaita]. */
public final class AdwaitaLog {
    public static final String PREFIX = "[sheep-adwaita]";

    private static volatile SheepLogger logger;

    private AdwaitaLog() {
    }

    public static void attach(SheepLogger loaderLogger) {
        logger = loaderLogger;
    }

    private static SheepLogger active() {
        SheepLogger l = logger;
        if (l != null) {
            return l;
        }
        try {
            return SheepApi.log();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String format(String message) {
        String msg = message == null ? "" : message;
        return msg.startsWith(PREFIX) ? msg : PREFIX + " " + msg;
    }

    public static void info(String message) {
        SheepLogger l = active();
        if (l != null) {
            l.info(format(message));
        }
    }

    public static void warn(String message) {
        SheepLogger l = active();
        if (l != null) {
            l.warn(format(message));
        }
    }

    public static void error(String message) {
        SheepLogger l = active();
        if (l != null) {
            l.error(format(message));
        }
    }

    public static void error(String message, Throwable cause) {
        SheepLogger l = active();
        if (l != null) {
            l.error(format(message), cause);
        }
    }
}
