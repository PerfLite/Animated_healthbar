package com.animatedhealthbar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON-backed client configuration mirroring the NeoForge ModConfigSpec API
 * so renderers and the HUD editor remain source-compatible.
 */
public class HudConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(AnimatedHealthBarFabricClient.MODID + "-client.json");

    public static final ConfigSpec SPEC = new ConfigSpec();

    // ===== DEFAULTS AND RANGES =====
    public static final int DEFAULT_BAR_WIDTH = 80;
    public static final int MIN_BAR_WIDTH = 40;
    public static final int MAX_BAR_WIDTH = 200;

    public static final int DEFAULT_BAR_HEIGHT = 5;
    public static final int MIN_BAR_HEIGHT = 3;
    public static final int MAX_BAR_HEIGHT = 16;

    public static final int DEFAULT_ARMOR_ICON_SIZE = 8;
    public static final int MIN_ARMOR_ICON_SIZE = 4;
    public static final int MAX_ARMOR_ICON_SIZE = 32;

    public static final int DEFAULT_DOT_SPEED = 8;
    public static final int MIN_DOT_SPEED = 0;
    public static final int MAX_DOT_SPEED = 25;

    public static final int DEFAULT_XP_LEVEL_OPACITY = 80;
    public static final int MIN_XP_LEVEL_OPACITY = 0;
    public static final int MAX_XP_LEVEL_OPACITY = 100;

    public static final int DEFAULT_XP_LEVEL_SIZE = 15;
    public static final int MIN_XP_LEVEL_SIZE = 10;
    public static final int MAX_XP_LEVEL_SIZE = 32;

    // ===== TOGGLES =====
    public static final BooleanValue HP_ENABLED             = new BooleanValue("hp_bar", true);
    public static final BooleanValue HP_TEXT_ENABLED        = new BooleanValue("hp_text", true);
    public static final BooleanValue HUNGER_ENABLED         = new BooleanValue("hunger_bar", true);
    public static final BooleanValue HUNGER_TEXT_ENABLED    = new BooleanValue("hunger_text", true);
    public static final BooleanValue OXYGEN_ENABLED         = new BooleanValue("oxygen_bar", true);
    public static final BooleanValue OXYGEN_TEXT_ENABLED    = new BooleanValue("oxygen_text", true);
    public static final BooleanValue MOUNT_ENABLED          = new BooleanValue("mount_bar", true);
    public static final BooleanValue MOUNT_TEXT_ENABLED     = new BooleanValue("mount_text", true);
    public static final BooleanValue ARMOR_ENABLED          = new BooleanValue("armor_icons", true);
    public static final BooleanValue ARMOR_TEXT_ENABLED     = new BooleanValue("armor_text", true);
    public static final BooleanValue TOUGHNESS_ENABLED      = new BooleanValue("toughness_bar", false);
    public static final BooleanValue TOUGHNESS_TEXT_ENABLED = new BooleanValue("toughness_text", false);
    public static final BooleanValue FOOD_PREVIEW_ENABLED   = new BooleanValue("food_preview", true);
    public static final BooleanValue XP_ENABLED             = new BooleanValue("xp_bar", true);
    public static final BooleanValue XP_LEVEL_ENABLED       = new BooleanValue("xp_level_badge", true);

    // ===== BAR SCALE & ANIMATION =====
    public static final IntValue BAR_WIDTH  = new IntValue("bar_width", DEFAULT_BAR_WIDTH, MIN_BAR_WIDTH, MAX_BAR_WIDTH);
    public static final IntValue BAR_HEIGHT = new IntValue("bar_height", DEFAULT_BAR_HEIGHT, MIN_BAR_HEIGHT, MAX_BAR_HEIGHT);
    public static final IntValue DOT_SPEED  = new IntValue("dot_speed", DEFAULT_DOT_SPEED, MIN_DOT_SPEED, MAX_DOT_SPEED);

    // ===== XP LEVEL BADGE =====
    public static final IntValue XP_LEVEL_OPACITY  = new IntValue("xp_level_opacity", DEFAULT_XP_LEVEL_OPACITY, MIN_XP_LEVEL_OPACITY, MAX_XP_LEVEL_OPACITY);
    public static final IntValue XP_LEVEL_SIZE     = new IntValue("xp_level_size", DEFAULT_XP_LEVEL_SIZE, MIN_XP_LEVEL_SIZE, MAX_XP_LEVEL_SIZE);
    public static final IntValue XP_LEVEL_X_OFFSET = new IntValue("xp_level_x_offset", 0, -500, 500);
    public static final IntValue XP_LEVEL_Y_OFFSET = new IntValue("xp_level_y_offset", 0, -500, 500);

    // ===== HP BAR =====
    public static final IntValue HP_X_OFFSET = new IntValue("hp_x_offset", 0, -500, 500);
    public static final IntValue HP_Y_OFFSET = new IntValue("hp_y_offset", 0, -500, 500);

    // ===== HUNGER BAR =====
    public static final IntValue HUNGER_X_OFFSET = new IntValue("hunger_x_offset", 0, -500, 500);
    public static final IntValue HUNGER_Y_OFFSET = new IntValue("hunger_y_offset", 0, -500, 500);

    // ===== OXYGEN BAR =====
    public static final IntValue OXYGEN_X_OFFSET = new IntValue("oxygen_x_offset", 0, -500, 500);
    public static final IntValue OXYGEN_Y_OFFSET = new IntValue("oxygen_y_offset", 0, -500, 500);

    // ===== MOUNT HP BAR =====
    public static final IntValue MOUNT_X_OFFSET = new IntValue("mount_x_offset", 0, -500, 500);
    public static final IntValue MOUNT_Y_OFFSET = new IntValue("mount_y_offset", 0, -500, 500);

    // ===== ARMOR =====
    public static final EnumValue<ArmorPosition> ARMOR_POSITION = new EnumValue<>("armor_position", ArmorPosition.LEFT_OF_HOTBAR, ArmorPosition.class);
    public static final BooleanValue ARMOR_VERTICAL = new BooleanValue("armor_vertical", true);
    public static final IntValue ARMOR_ICON_SIZE = new IntValue("armor_icon_size", DEFAULT_ARMOR_ICON_SIZE, MIN_ARMOR_ICON_SIZE, MAX_ARMOR_ICON_SIZE);
    public static final IntValue ARMOR_X_OFFSET = new IntValue("armor_x_offset", 0, -500, 500);
    public static final IntValue ARMOR_Y_OFFSET = new IntValue("armor_y_offset", 0, -500, 500);

    public enum ArmorPosition {
        ABOVE_HP_BAR,
        LEFT_OF_HOTBAR,
        CUSTOM
    }

    private static final ConfigValue<?>[] ALL_VALUES = {
            HP_ENABLED, HP_TEXT_ENABLED,
            HUNGER_ENABLED, HUNGER_TEXT_ENABLED,
            OXYGEN_ENABLED, OXYGEN_TEXT_ENABLED,
            MOUNT_ENABLED, MOUNT_TEXT_ENABLED,
            ARMOR_ENABLED, ARMOR_TEXT_ENABLED, TOUGHNESS_ENABLED, TOUGHNESS_TEXT_ENABLED,
            FOOD_PREVIEW_ENABLED, XP_ENABLED, XP_LEVEL_ENABLED,
            BAR_WIDTH, BAR_HEIGHT, DOT_SPEED,
            XP_LEVEL_OPACITY, XP_LEVEL_SIZE, XP_LEVEL_X_OFFSET, XP_LEVEL_Y_OFFSET,
            HP_X_OFFSET, HP_Y_OFFSET,
            HUNGER_X_OFFSET, HUNGER_Y_OFFSET,
            OXYGEN_X_OFFSET, OXYGEN_Y_OFFSET,
            MOUNT_X_OFFSET, MOUNT_Y_OFFSET,
            ARMOR_POSITION, ARMOR_VERTICAL, ARMOR_ICON_SIZE, ARMOR_X_OFFSET, ARMOR_Y_OFFSET
    };

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
            JsonObject json = JsonParser.parseString(raw).getAsJsonObject();
            for (ConfigValue<?> v : ALL_VALUES) {
                v.read(json);
            }
        } catch (Exception ignored) {
            save();
        }
    }

    public static void save() {
        JsonObject json = new JsonObject();
        for (ConfigValue<?> v : ALL_VALUES) {
            v.write(json);
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static final class ConfigSpec {
        public void save() {
            HudConfig.save();
        }
    }

    public abstract static class ConfigValue<T> {
        protected final String key;
        protected T value;

        protected ConfigValue(String key, T defaultValue) {
            this.key = key;
            this.value = defaultValue;
        }

        public T get() {
            return value;
        }

        public void set(T value) {
            this.value = value;
        }

        abstract void read(JsonObject json);
        abstract void write(JsonObject json);
    }

    public static final class BooleanValue extends ConfigValue<Boolean> {
        BooleanValue(String key, boolean defaultValue) {
            super(key, defaultValue);
        }

        @Override
        void read(JsonObject json) {
            if (json.has(key) && json.get(key).isJsonPrimitive()) {
                this.value = json.get(key).getAsBoolean();
            }
        }

        @Override
        void write(JsonObject json) {
            json.addProperty(key, value);
        }
    }

    public static final class IntValue extends ConfigValue<Integer> {
        private final int min;
        private final int max;

        IntValue(String key, int defaultValue, int min, int max) {
            super(key, defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        public void set(Integer value) {
            super.set(Math.max(min, Math.min(max, value)));
        }

        @Override
        void read(JsonObject json) {
            if (json.has(key) && json.get(key).isJsonPrimitive()) {
                set(json.get(key).getAsInt());
            }
        }

        @Override
        void write(JsonObject json) {
            json.addProperty(key, value);
        }
    }

    public static final class EnumValue<E extends Enum<E>> extends ConfigValue<E> {
        private final Class<E> enumClass;

        EnumValue(String key, E defaultValue, Class<E> enumClass) {
            super(key, defaultValue);
            this.enumClass = enumClass;
        }

        @Override
        void read(JsonObject json) {
            if (json.has(key) && json.get(key).isJsonPrimitive()) {
                try {
                    this.value = Enum.valueOf(enumClass, json.get(key).getAsString());
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        @Override
        void write(JsonObject json) {
            json.addProperty(key, value.name());
        }
    }
}
