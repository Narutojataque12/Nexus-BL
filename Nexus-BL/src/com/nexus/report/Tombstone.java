package com.nexus.report;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the few fields we need from Android's tombstone protobuf
 * (system/core/debuggerd/proto/tombstone.proto): signal, abort message and
 * the backtrace of the thread that crashed.
 */
final class Tombstone {
	private Tombstone() {
	}

	static String describe(byte[] data) {
		try {
			StringBuilder out = new StringBuilder();
			long tid = 0;
			List<Field> threads = new ArrayList<Field>();
			for (Field field : parse(data)) {
				if (field.number == 6) tid = field.value;
				if (field.number == 10) {
					out.append("Senal:");
					for (Field s : parse(field.bytes)) {
						if (s.number == 2 || s.number == 4) out.append(' ').append(text(s.bytes));
						if (s.number == 9) out.append(" en 0x").append(Long.toHexString(s.value));
					}
					out.append('\n');
				}
				if (field.number == 14) out.append("Abort: ").append(text(field.bytes)).append('\n');
				if (field.number == 16) threads.add(field);
			}
			for (Field entry : threads) { // map<tid, Thread>
				long key = 0;
				byte[] thread = null;
				for (Field f : parse(entry.bytes)) {
					if (f.number == 1) key = f.value;
					if (f.number == 2) thread = f.bytes;
				}
				if (key != tid || thread == null) continue;
				int index = 0;
				for (Field f : parse(thread)) {
					if (f.number != 4) continue;
					long pc = 0;
					long offset = 0;
					String function = "";
					String file = "";
					for (Field frame : parse(f.bytes)) {
						if (frame.number == 1) pc = frame.value;
						if (frame.number == 4) function = text(frame.bytes);
						if (frame.number == 5) offset = frame.value;
						if (frame.number == 6) file = text(frame.bytes);
					}
					out.append(String.format("#%02d pc %08x %s", index++, pc,
							file.substring(file.lastIndexOf('/') + 1)));
					if (function.length() > 0) out.append(" (").append(function).append('+').append(offset).append(')');
					out.append('\n');
				}
			}
			return out.toString();
		} catch (RuntimeException e) {
			return "(traza ilegible: " + e + ")\n";
		}
	}

	private static final class Field {
		int number;
		long value;
		byte[] bytes = new byte[0];
	}

	private static List<Field> parse(byte[] data) {
		List<Field> fields = new ArrayList<Field>();
		int[] at = {0};
		while (at[0] < data.length) {
			long key = varint(data, at);
			Field field = new Field();
			field.number = (int) (key >>> 3);
			int wire = (int) (key & 7);
			if (wire == 0) {
				field.value = varint(data, at);
			} else if (wire == 2) {
				int length = (int) varint(data, at);
				field.bytes = new byte[length];
				System.arraycopy(data, at[0], field.bytes, 0, length);
				at[0] += length;
			} else if (wire == 1) {
				at[0] += 8;
			} else if (wire == 5) {
				at[0] += 4;
			} else {
				throw new IllegalStateException("wire type " + wire);
			}
			fields.add(field);
		}
		return fields;
	}

	private static long varint(byte[] data, int[] at) {
		long result = 0;
		for (int shift = 0; shift < 64; shift += 7) {
			byte b = data[at[0]++];
			result |= (long) (b & 0x7f) << shift;
			if (b >= 0) break;
		}
		return result;
	}

	private static String text(byte[] bytes) {
		try {
			return new String(bytes, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
	}
}
