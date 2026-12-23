package com.dvrold.viewer;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class DiagnosticsLog {
    private static final Object LOCK = new Object();
    private static final String LOG_TAG = "DVR-old";
    private static final int MAX_LOG_BYTES = 256 * 1024;
    private static volatile Context appContext;
    private static volatile String[] sensitiveValues = new String[0];
    private static boolean crashHandlerInstalled;

    private DiagnosticsLog() {
    }

    static void initialize(Context context, DeviceConfig config) {
        appContext = context.getApplicationContext();
        setSensitiveValues(config);
        synchronized (LOCK) {
            if (!crashHandlerInstalled) {
                Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
                Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
                    write("FATAL", "Uncaught exception on " + thread.getName() + ":\n" + stackTrace(error));
                    if (previous != null) previous.uncaughtException(thread, error);
                });
                crashHandlerInstalled = true;
            }
        }
        PackageInfo packageInfo = packageInfo(appContext);
        event(appContext, "App started; version=" + packageInfo.versionName + "; package=" + appContext.getPackageName()
                + "; Android=" + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "; device=" + Build.MANUFACTURER + " " + Build.MODEL
                + "; ABI=" + java.util.Arrays.toString(Build.SUPPORTED_ABIS));
    }

    static void setSensitiveValues(DeviceConfig config) {
        if (config == null) {
            sensitiveValues = new String[0];
            return;
        }
        sensitiveValues = new String[]{config.host, config.username, config.password};
    }

    static void event(Context context, String message) {
        if (context != null) appContext = context.getApplicationContext();
        write("INFO", message);
    }

    static void error(Context context, String component, Throwable error, DeviceConfig config) {
        if (context != null) appContext = context.getApplicationContext();
        setSensitiveValues(config);
        write("ERROR", component + ":\n" + stackTrace(error));
    }

    private static void write(String level, String message) {
        Context context = appContext;
        if (context == null) return;
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
        String safeMessage = redact(message);
        byte[] line = (timestamp + " " + level + " " + safeMessage + "\n").getBytes(StandardCharsets.UTF_8);
        synchronized (LOCK) {
            File file = logFile(context);
            try {
                File parent = file.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                if (file.exists() && file.length() + line.length > MAX_LOG_BYTES) {
                    int keepBytes = (int) Math.min(file.length(), MAX_LOG_BYTES / 2);
                    byte[] tail = new byte[keepBytes];
                    try (RandomAccessFile existing = new RandomAccessFile(file, "r")) {
                        existing.seek(Math.max(0, existing.length() - keepBytes));
                        existing.readFully(tail);
                    }
                    try (FileOutputStream output = new FileOutputStream(file, false)) {
                        output.write("--- older diagnostics trimmed ---\n".getBytes(StandardCharsets.UTF_8));
                        output.write(tail);
                    }
                }
                try (FileOutputStream output = new FileOutputStream(file, true)) {
                    output.write(line);
                }
            } catch (Exception ignored) {
            }
        }
        writeToLogcat(level, safeMessage);
    }

    private static void writeToLogcat(String level, String message) {
        int priority = "FATAL".equals(level) || "ERROR".equals(level) ? Log.ERROR : Log.INFO;
        String[] lines = message.split("\\n", -1);
        for (String line : lines) {
            if (line.isEmpty()) {
                Log.println(priority, LOG_TAG, " ");
                continue;
            }
            for (int start = 0; start < line.length(); start += 3000) {
                int end = Math.min(line.length(), start + 3000);
                Log.println(priority, LOG_TAG, line.substring(start, end));
            }
        }
    }

    private static File logFile(Context context) {
        return new File(context.getFilesDir(), "diagnostics.log");
    }

    private static String redact(String value) {
        String result = value == null ? "" : value;
        for (String secret : sensitiveValues) {
            if (secret != null && !secret.isEmpty()) result = result.replace(secret, "<redacted>");
        }
        return result;
    }

    private static String stackTrace(Throwable error) {
        if (error == null) return "Unknown error";
        StringWriter text = new StringWriter();
        error.printStackTrace(new PrintWriter(text));
        return text.toString();
    }

    private static PackageInfo packageInfo(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
        } catch (Exception ignored) {
            return new PackageInfo();
        }
    }
}
