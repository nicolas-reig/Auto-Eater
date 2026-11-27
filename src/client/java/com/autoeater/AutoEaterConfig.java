package com.autoeater;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AutoEaterConfig {
    static final int MAX_HUNGER = 20;
    static final int AUTO_MIN = 0;
    static final int AUTO_MAX = MAX_HUNGER;
    private static final int DEFAULT_HUNGER_THRESHOLD = AUTO_MAX;
    static final int MAX_HEALTH_THRESHOLD = 19;
    private static final int DEFAULT_HEALTH_THRESHOLD = 10;
    private static final boolean DEFAULT_SKIP_DAMAGE_CANCELLATION_FOR_HEALTH = true;

    public static boolean killSwitch = false;
    public static int hungerThreshold = DEFAULT_HUNGER_THRESHOLD;
    public static int healthThreshold = DEFAULT_HEALTH_THRESHOLD;
    public static boolean skipDamageCancellationForHealth = DEFAULT_SKIP_DAMAGE_CANCELLATION_FOR_HEALTH;
    public static boolean inventoryScanEnabled = true;
    public static int cancelCooldownSeconds = 7;

    public static final List<String> DEFAULT_BLACKLIST = List.of(
            "rotten_flesh",
            "golden_apple",
            "enchanted_golden_apple",
            "beef",
            "porkchop",
            "chicken",
            "mutton",
            "rabbit",
            "cod",
            "salmon",
            "tropical_fish",
            "potato",
            "pufferfish",
            "suspicious_stew",
            "chorus_fruit",
            "poisonous_potato",
            "spider_eye"
    );

    public static List<String> blacklist = new ArrayList<>(DEFAULT_BLACKLIST);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("auto_eater.json");
    private static String legacyToggleKeyName;

    private AutoEaterConfig() {
    }

    public static boolean isBlacklisted(ItemStack stack) {
        return isBlacklisted(stack, blacklist);
    }

    static boolean isBlacklisted(ItemStack stack, List<String> entries) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null) {
            return false;
        }

        return "minecraft".equals(id.getNamespace())
                ? entries.contains(id.getPath())
                : entries.contains(id.toString());
    }

    static boolean isAutoThreshold(int threshold) {
        return threshold == AUTO_MIN || threshold == AUTO_MAX;
    }

    // Fixed values count full hunger points, while slider positions count missing points.
    static int reverseFixedHungerThreshold(int value) {
        return isAutoThreshold(value) ? value : MAX_HUNGER - value;
    }

    public static void loadConfig() {
        if (!Files.exists(CONFIG_PATH)) {
            saveConfig();
            return;
        }

        try {
            String json = Files.readString(CONFIG_PATH);
            Data configData = GSON.fromJson(json, Data.class);
            if (configData != null) {
                boolean hasLegacyToggleKey = apply(configData);
                if (hasLegacyToggleKey) {
                    saveConfig();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void saveConfig() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(toData()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Data toData() {
        Data data = new Data();
        data.killSwitch = killSwitch;
        data.hungerThreshold = hungerThreshold;
        data.healthThreshold = healthThreshold;
        data.skipDamageCancellationForHealth = skipDamageCancellationForHealth;
        data.inventoryScanEnabled = inventoryScanEnabled;
        data.cancelCooldownSeconds = cancelCooldownSeconds;
        data.blacklist = new ArrayList<>(blacklist);
        return data;
    }

    private static boolean apply(Data data) {
        killSwitch = data.killSwitch;
        hungerThreshold = readHungerThreshold(data);
        healthThreshold = Math.clamp(data.healthThreshold, 0, MAX_HEALTH_THRESHOLD);
        skipDamageCancellationForHealth = data.skipDamageCancellationForHealth;
        inventoryScanEnabled = data.inventoryScanEnabled;
        cancelCooldownSeconds = Math.max(0, data.cancelCooldownSeconds);
        blacklist = data.blacklist != null ? validateBlacklist(data.blacklist) : new ArrayList<>(DEFAULT_BLACKLIST);
        legacyToggleKeyName = getLegacyToggleKeyName(data);
        return legacyToggleKeyName != null;
    }

    private static int readHungerThreshold(Data data) {
        if (data.hungerThreshold != null) {
            return Math.clamp(data.hungerThreshold, AUTO_MIN, AUTO_MAX);
        }
        if (data.threshold != null) {
            return reverseFixedHungerThreshold(Math.clamp(data.threshold, AUTO_MIN, AUTO_MAX));
        }
        return DEFAULT_HUNGER_THRESHOLD;
    }

    public static Component getToggleKeyDisplayName() {
        return AutoEaterClient.getToggleKeyDisplayName();
    }

    public static String takeLegacyToggleKeyName() {
        String value = legacyToggleKeyName;
        legacyToggleKeyName = null;
        return value;
    }

    private static String getLegacyToggleKeyName(Data data) {
        if (data.toggleKeyCode != null && data.toggleKeyCode >= 0) {
            return InputConstants.getKey(new KeyEvent(data.toggleKeyCode, 0, 0)).getName();
        }

        if (data.toggleKey != null && !data.toggleKey.isEmpty()) {
            int keyCode = switch (data.toggleKey.charAt(0)) {
                case ',' -> InputConstants.KEY_COMMA;
                case '.' -> InputConstants.KEY_PERIOD;
                case '/' -> InputConstants.KEY_SLASH;
                case ';' -> InputConstants.KEY_SEMICOLON;
                case '\'' -> InputConstants.KEY_APOSTROPHE;
                case '[' -> InputConstants.KEY_LBRACKET;
                case ']' -> InputConstants.KEY_RBRACKET;
                case '\\' -> InputConstants.KEY_BACKSLASH;
                case '`' -> InputConstants.KEY_GRAVE;
                case '-' -> InputConstants.KEY_MINUS;
                case '=' -> InputConstants.KEY_EQUALS;
                default -> legacyAlphaNumericKeyCode(data.toggleKey.charAt(0));
            };
            return InputConstants.getKey(new KeyEvent(keyCode, 0, 0)).getName();
        }

        return null;
    }

    private static int legacyAlphaNumericKeyCode(char key) {
        char upperKey = Character.toUpperCase(key);
        if (upperKey >= 'A' && upperKey <= 'Z') {
            return InputConstants.KEY_A + (upperKey - 'A');
        }
        if (key == '0') {
            return InputConstants.KEY_0;
        }
        if (key >= '1' && key <= '9') {
            // Keyboard scan codes place 0 after 9, rather than before 1.
            return InputConstants.KEY_1 + (key - '1');
        }
        return InputConstants.KEY_COMMA;
    }

    private static List<String> validateBlacklist(List<String> values) {
        List<String> validated = new ArrayList<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }

            String normalized = value.trim();
            if (normalized.isEmpty()) {
                continue;
            }
            if (normalized.startsWith("minecraft:")) {
                normalized = normalized.substring("minecraft:".length());
            }
            if (validated.contains(normalized)) {
                continue;
            }
            if (normalized.contains(":")) {
                String namespace = normalized.substring(0, normalized.indexOf(':'));
                if (!namespace.matches("[a-z0-9_-]+")) {
                    continue;
                }
            }

            Identifier id = normalized.contains(":")
                    ? Identifier.tryParse(normalized)
                    : Identifier.withDefaultNamespace(normalized);
            if (id == null) {
                continue;
            }

            Item item = BuiltInRegistries.ITEM.getValue(id);
            if (id.equals(Identifier.withDefaultNamespace("air")) || item != Items.AIR) {
                validated.add(normalized);
            }
        }

        return validated;
    }

    public static List<String> parseBlacklist(String value) {
        if (value == null || value.isBlank()) {
            return new ArrayList<>();
        }

        List<String> raw = new ArrayList<>();
        for (String entry : value.split(",")) {
            raw.add(entry);
        }
        return validateBlacklist(raw);
    }

    public static String formatBlacklist() {
        return String.join(", ", blacklist);
    }

    public static Screen getConfigScreen(Screen parent) {
        return new AutoEaterConfigScreen(parent);
    }

    private static class Data {
        boolean killSwitch;
        Integer threshold;
        Integer hungerThreshold;
        int healthThreshold = DEFAULT_HEALTH_THRESHOLD;
        boolean skipDamageCancellationForHealth = DEFAULT_SKIP_DAMAGE_CANCELLATION_FOR_HEALTH;
        boolean inventoryScanEnabled = true;
        int cancelCooldownSeconds;
        Integer toggleKeyCode;
        String toggleKey;
        List<String> blacklist;
    }
}
