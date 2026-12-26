package qq.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static final int[] COLORS = {0xB266FF, 0x33CCFF, 0xFF4D88, 0x55FF88, 0xFFAA33};
    public static int color = 0; // COLORS.length = радуга

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("qqvisuals.properties"); }

    public static int rgb() {
        if (color < COLORS.length) return COLORS[color];
        return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.6f, 1f) & 0xFFFFFF;
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            for (Feature f : Feature.values()) f.on = Boolean.parseBoolean(p.getProperty(f.name(), "" + f.on));
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length + 1);
        } catch (IOException | NumberFormatException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        for (Feature f : Feature.values()) p.setProperty(f.name(), "" + f.on);
        p.setProperty("color", "" + color);
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "qqvisuals"); } catch (IOException ignored) { }
    }
}
