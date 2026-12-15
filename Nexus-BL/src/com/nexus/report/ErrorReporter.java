package com.nexus.report;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Turns crashes into a text report the player can copy.
 * Java exceptions are shown at once. A native crash kills the process without running any
 * code, so it is read back from Android's exit records on the next start (Android 11+).
 */
public final class ErrorReporter {
	private static final String TAG = "NexusReport";
	private static final String PREFS = "nexus_report";
	private static final int MAX_CHARS = 40000;

	// android.app.ApplicationExitInfo reason codes
	private static final int REASON_CRASH = 4;
	private static final int REASON_CRASH_NATIVE = 5;
	private static final int REASON_ANR = 6;

	private ErrorReporter() {
	}

	/** Catches uncaught Java exceptions in the game process. */
	public static void install(final Context context) {
		final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
		Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
			@Override
			public void uncaughtException(Thread thread, Throwable error) {
				try {
					prefs(context).edit().putLong("javaShown", System.currentTimeMillis()).commit();
					show(context, header(context, "Error de Java en el hilo " + thread.getName())
							+ Log.getStackTraceString(error));
					android.os.Process.killProcess(android.os.Process.myPid());
				} catch (Throwable t) {
					Log.e(TAG, "could not report", t);
					if (previous != null) previous.uncaughtException(thread, error);
				}
			}
		});
	}

	/** Shows the report of a crash from an earlier run, once. */
	public static void showPreviousCrash(Context context) {
		if (Build.VERSION.SDK_INT < 30) return;
		try {
			ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
			Method method = ActivityManager.class.getMethod(
					"getHistoricalProcessExitReasons", String.class, int.class, int.class);
			List<?> exits = (List<?>) method.invoke(manager, context.getPackageName(), 0, 8);
			long seen = prefs(context).getLong("seen", 0);
			long javaShown = prefs(context).getLong("javaShown", 0);
			for (Object exit : exits) { // newest first
				if (!context.getPackageName().equals(call(exit, "getProcessName"))) continue;
				long time = (Long) call(exit, "getTimestamp");
				int reason = (Integer) call(exit, "getReason");
				if (time <= seen) return;
				if (reason != REASON_CRASH && reason != REASON_CRASH_NATIVE && reason != REASON_ANR) continue;
				prefs(context).edit().putLong("seen", time).commit();
				if (reason == REASON_CRASH && Math.abs(time - javaShown) < 15000) return;
				show(context, describe(context, exit, reason, time));
				return;
			}
		} catch (Exception e) {
			Log.e(TAG, "could not read exit records", e);
		}
	}

	private static String describe(Context context, Object exit, int reason, long time) throws Exception {
		String kind = reason == REASON_CRASH_NATIVE ? "Cierre nativo (C++)"
				: reason == REASON_ANR ? "La app dejo de responder" : "Error de Java";
		StringBuilder out = new StringBuilder(header(context, kind));
		out.append("Ocurrio: ").append(format(time)).append('\n');
		out.append("Detalle: ").append(call(exit, "getDescription"))
				.append(" (estado ").append(call(exit, "getStatus")).append(")\n");

		InputStream trace = (InputStream) call(exit, "getTraceInputStream");
		if (trace != null) {
			try {
				byte[] data = readAll(trace);
				out.append("\n--- Traza ---\n");
				// native traces are a protobuf tombstone, ANR traces are plain text
				out.append(reason == REASON_CRASH_NATIVE ? Tombstone.describe(data) : new String(data, "UTF-8"));
			} finally {
				trace.close();
			}
		}
		out.append("\n--- Registro de la app ---\n").append(ownLog((Integer) call(exit, "getPid")));
		return out.toString();
	}

	/** Android only lets an app read its own log lines. */
	private static String ownLog(int pid) {
		List<String> lines = new ArrayList<String>();
		try {
			Process process = Runtime.getRuntime().exec(
					new String[] {"logcat", "-d", "-v", "time", "--pid=" + pid, "*:I"});
			BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
			try {
				String line;
				while ((line = reader.readLine()) != null) {
					lines.add(line);
					if (lines.size() > 80) lines.remove(0);
				}
			} finally {
				reader.close();
			}
		} catch (IOException e) {
			return "(no disponible: " + e.getMessage() + ")";
		}
		StringBuilder out = new StringBuilder();
		for (String line : lines) out.append(line).append('\n');
		return out.length() == 0 ? "(vacio)" : out.toString();
	}

	private static String header(Context context, String kind) {
		return "Nexus - informe de error\n"
				+ "Tipo: " + kind + '\n'
				+ "Fecha del informe: " + format(System.currentTimeMillis()) + '\n'
				+ "Telefono: " + Build.MANUFACTURER + ' ' + Build.MODEL
				+ ", Android " + Build.VERSION.RELEASE + ", " + Build.CPU_ABI + '\n'
				+ "Nexus: " + version(context, context.getPackageName())
				+ " | Minecraft: " + version(context, "com.mojang.minecraftpe") + "\n\n";
	}

	private static String version(Context context, String pkg) {
		try {
			return context.getPackageManager().getPackageInfo(pkg, 0).versionName;
		} catch (PackageManager.NameNotFoundException e) {
			return "no instalado";
		}
	}

	private static String format(long time) {
		return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(time));
	}

	private static void show(Context context, String report) {
        com.nexus.ui.Reports.save(context,report);
		if (report.length() > MAX_CHARS) report = report.substring(0, MAX_CHARS) + "\n(recortado)";
		Intent intent = new Intent(context, ErrorActivity.class);
		intent.putExtra(ErrorActivity.EXTRA_REPORT, report);
		intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
		context.startActivity(intent);
	}

	private static Object call(Object target, String name) throws Exception {
		return target.getClass().getMethod(name).invoke(target);
	}

	private static byte[] readAll(InputStream in) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] buffer = new byte[8192];
		int read;
		while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
		return out.toByteArray();
	}

	private static SharedPreferences prefs(Context context) {
		return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}
}
