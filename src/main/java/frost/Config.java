package frost;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

final class Config {
    static final Map<String, Boolean> FLAGS = new LinkedHashMap<>();
    static final int[] COLORS = {0x55DDFF, 0xAA77FF, 0xFF66AA, 0x66FF99, 0xFFAA33, 0xFF5555};
    static final String[] COLOR_NAMES = {"Крижаний", "Фіолетовий", "Рожевий", "Зелений", "Помаранчевий", "Червоний"};
    static int color = 0;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("frostvisuals.properties");

    static {
        for (String key : new String[]{"Інфо (FPS, XYZ, пінг)", "Клавіші", "Броня", "Target HUD",
                "Приціл", "Ефект удару", "Шлейф", "Китайський капелюх"}) {
            FLAGS.put(key, true);
        }
    }

    static boolean on(String key) {
        return FLAGS.getOrDefault(key, false);
    }

    static int rgb() {
        return COLORS[color];
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            FLAGS.replaceAll((k, v) -> Boolean.parseBoolean(p.getProperty(k, v.toString())));
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Frost Visuals: cannot read config: " + e);
        }
    }

    static void save() {
        Properties p = new Properties();
        FLAGS.forEach((k, v) -> p.setProperty(k, v.toString()));
        p.setProperty("color", Integer.toString(color));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Frost Visuals");
        } catch (IOException e) {
            System.err.println("Frost Visuals: cannot save config: " + e);
        }
    }
}
