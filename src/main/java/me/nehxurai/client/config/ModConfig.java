package me.nehxurai.client.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import me.nehxurai.NoDropWhileWalking;

import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
    public static final int MIN_PRESSES = 1;
    public static final int MAX_PRESSES = 10;
    public static final int MIN_WINDOW_MS = 100;
    public static final int MAX_WINDOW_MS = 5000;
    public static final List<Integer> WINDOW_VALUES = Arrays.asList(250, 500, 750, 1000, 1250, 1500, 2000, 2500, 3000, 4000, 5000);

    private static final ModConfig INSTANCE = new ModConfig();

    public int requiredPresses = 3;
    public int windowMillis = 1000;
    public boolean preventHold = true;

    private ModConfig() {
    }

    public static ModConfig get() {
        return INSTANCE;
    }

    private static Path filePath() {
        return FabricLoader.getInstance().getConfigDir().resolve("ndww.json");
    }

    public static synchronized void load() {
        Path path = filePath();
        if (!Files.exists(path)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            //? if >=1.18 {
            JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
            //?} else {
            /*JsonObject obj = new JsonParser().parse(reader).getAsJsonObject();
            *///?}
            int presses = obj.has("requiredPresses")
                ? clamp(obj.get("requiredPresses").getAsInt(), MIN_PRESSES, MAX_PRESSES)
                : INSTANCE.requiredPresses;
            int window = obj.has("windowMillis")
                ? snapWindow(obj.get("windowMillis").getAsInt())
                : INSTANCE.windowMillis;
            boolean preventHold = obj.has("preventHold")
                ? obj.get("preventHold").getAsBoolean()
                : INSTANCE.preventHold;
            INSTANCE.requiredPresses = presses;
            INSTANCE.windowMillis = window;
            INSTANCE.preventHold = preventHold;
        } catch (Exception e) {
            NoDropWhileWalking.LOGGER.warn("Failed to load ndww config, using defaults", e);
        }
    }

    public static synchronized void save() {
        Path path = filePath();
        JsonObject obj = new JsonObject();
        obj.addProperty("requiredPresses", INSTANCE.requiredPresses);
        obj.addProperty("windowMillis", INSTANCE.windowMillis);
        obj.addProperty("preventHold", INSTANCE.preventHold);
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                new GsonBuilder().setPrettyPrinting().create().toJson(obj, writer);
            }
        } catch (Exception e) {
            NoDropWhileWalking.LOGGER.warn("Failed to save ndww config", e);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int snapWindow(int millis) {
        int clamped = clamp(millis, MIN_WINDOW_MS, MAX_WINDOW_MS);
        int best = WINDOW_VALUES.get(0);
        for (int candidate : WINDOW_VALUES) {
            if (Math.abs(candidate - clamped) < Math.abs(best - clamped)) {
                best = candidate;
            }
        }
        return best;
    }
}
