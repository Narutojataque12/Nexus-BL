import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Compares symbol names requested by the launcher's native code with those exported by the game. */
public class SymCheck {
    public static void main(String[] args) throws Exception {
        byte[] data = Files.readAllBytes(Path.of(args[0]));
        ByteBuffer b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        // ELF32: locate .dynsym and its string table
        int shoff = b.getInt(0x20), shentsize = b.getShort(0x2E), shnum = b.getShort(0x30);
        Set<String> exported = new HashSet<>();
        for (int i = 0; i < shnum; i++) {
            int s = shoff + i * shentsize;
            if (b.getInt(s + 4) != 11) continue; // SHT_DYNSYM
            int offset = b.getInt(s + 16), size = b.getInt(s + 20), link = b.getInt(s + 24), entry = b.getInt(s + 36);
            int strtab = b.getInt(shoff + link * shentsize + 16);
            for (int o = offset; o < offset + size; o += entry) {
                if (b.getShort(o + 14) == 0) continue; // undefined symbol
                int start = strtab + b.getInt(o), end = start;
                while (data[end] != 0) end++;
                exported.add(new String(data, start, end - start, StandardCharsets.US_ASCII));
            }
        }

        Map<String, String> wanted = new TreeMap<>();
        Pattern symbol = Pattern.compile("\"(_Z[A-Za-z0-9_]+)\"");
        try (var files = Files.newDirectoryStream(Path.of(args[1]), "*.{c,cpp}")) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (name.startsWith("fakesym")) continue;
                for (String line : Files.readAllLines(file, StandardCharsets.ISO_8859_1)) {
                    if (line.stripLeading().startsWith("//")) continue;
                    Matcher m = symbol.matcher(line);
                    while (m.find()) wanted.putIfAbsent(m.group(1), name);
                }
            }
        }

        List<String> missing = wanted.keySet().stream().filter(n -> !exported.contains(n)).toList();
        System.out.println("exported by game: " + exported.size());
        System.out.println("requested: " + wanted.size() + "  found: " + (wanted.size() - missing.size())
                + "  missing: " + missing.size());
        missing.forEach(n -> System.out.println("  " + wanted.get(n) + ": " + n));
    }
}
