package com.animatedhealthbar;

import net.neoforged.neoforge.common.ModConfigSpec;

public class HudConfig {

    public static final ModConfigSpec SPEC;

    // ===== DEFAULTS AND RANGES (single source of truth for config and editor) =====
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
    public static final ModConfigSpec.BooleanValue HP_ENABLED;
    public static final ModConfigSpec.BooleanValue HUNGER_ENABLED;
    public static final ModConfigSpec.BooleanValue ARMOR_ENABLED;
    public static final ModConfigSpec.BooleanValue ARMOR_TEXT_ENABLED;
    public static final ModConfigSpec.BooleanValue OXYGEN_ENABLED;
    public static final ModConfigSpec.BooleanValue MOUNT_ENABLED;
    public static final ModConfigSpec.BooleanValue TOUGHNESS_ENABLED;
    public static final ModConfigSpec.BooleanValue FOOD_PREVIEW_ENABLED;
    public static final ModConfigSpec.BooleanValue XP_ENABLED;
    public static final ModConfigSpec.BooleanValue XP_LEVEL_ENABLED;
    public static final ModConfigSpec.BooleanValue HP_TEXT_ENABLED;
    public static final ModConfigSpec.BooleanValue HUNGER_TEXT_ENABLED;
    public static final ModConfigSpec.BooleanValue OXYGEN_TEXT_ENABLED;
    public static final ModConfigSpec.BooleanValue MOUNT_TEXT_ENABLED;
    public static final ModConfigSpec.BooleanValue TOUGHNESS_TEXT_ENABLED;

    // ===== BAR SCALE =====
    public static final ModConfigSpec.IntValue BAR_WIDTH;
    public static final ModConfigSpec.IntValue BAR_HEIGHT;
    public static final ModConfigSpec.IntValue DOT_SPEED;

    // ===== XP LEVEL BADGE =====
    public static final ModConfigSpec.IntValue XP_LEVEL_OPACITY;
    public static final ModConfigSpec.IntValue XP_LEVEL_SIZE;
    public static final ModConfigSpec.IntValue XP_LEVEL_X_OFFSET;
    public static final ModConfigSpec.IntValue XP_LEVEL_Y_OFFSET;

    // ===== HP BAR =====
    public static final ModConfigSpec.IntValue HP_X_OFFSET;
    public static final ModConfigSpec.IntValue HP_Y_OFFSET;

    // ===== HUNGER BAR =====
    public static final ModConfigSpec.IntValue HUNGER_X_OFFSET;
    public static final ModConfigSpec.IntValue HUNGER_Y_OFFSET;

    // ===== OXYGEN BAR =====
    public static final ModConfigSpec.IntValue OXYGEN_X_OFFSET;
    public static final ModConfigSpec.IntValue OXYGEN_Y_OFFSET;

    // ===== MOUNT HP BAR =====
    public static final ModConfigSpec.IntValue MOUNT_X_OFFSET;
    public static final ModConfigSpec.IntValue MOUNT_Y_OFFSET;

    // ===== ARMOR =====
    public static final ModConfigSpec.EnumValue<ArmorPosition> ARMOR_POSITION;
    public static final ModConfigSpec.IntValue ARMOR_X_OFFSET;
    public static final ModConfigSpec.IntValue ARMOR_Y_OFFSET;
    public static final ModConfigSpec.BooleanValue ARMOR_VERTICAL;
    public static final ModConfigSpec.IntValue ARMOR_ICON_SIZE;

    public enum ArmorPosition {
        ABOVE_HP_BAR,
        LEFT_OF_HOTBAR,
        CUSTOM
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Animated Health Bar - HUD Configuration").push("hud");

        builder.comment("=== Enable / Disable ===").push("toggles");
        HP_ENABLED          = builder.comment("Show animated HP bar").define("hp_bar", true);
        HP_TEXT_ENABLED     = builder.comment("Show HP numbers above the bar").define("hp_text", true);
        HUNGER_ENABLED      = builder.comment("Show animated Hunger bar").define("hunger_bar", true);
        HUNGER_TEXT_ENABLED = builder.comment("Show Hunger numbers above the bar").define("hunger_text", true);
        OXYGEN_ENABLED      = builder.comment("Show animated Oxygen bar (when underwater)").define("oxygen_bar", true);
        OXYGEN_TEXT_ENABLED = builder.comment("Show Oxygen numbers above the bar").define("oxygen_text", true);
        MOUNT_ENABLED       = builder.comment("Show animated mount health bar (when riding)").define("mount_bar", true);
        MOUNT_TEXT_ENABLED  = builder.comment("Show mount HP numbers above the bar").define("mount_text", true);
        ARMOR_ENABLED       = builder.comment("Show armor icons").define("armor_icons", true);
        ARMOR_TEXT_ENABLED  = builder.comment("Show armor points value above armor icons").define("armor_text", true);
        TOUGHNESS_ENABLED   = builder.comment("Show armor toughness bar above armor icons").define("toughness_bar", false);
        TOUGHNESS_TEXT_ENABLED = builder.comment("Show armor toughness number above the bar").define("toughness_text", false);
        FOOD_PREVIEW_ENABLED = builder.comment("Show pulsing hunger restore preview for held food").define("food_preview", true);
        XP_ENABLED          = builder.comment("Show rounded animated XP bar").define("xp_bar", true);
        XP_LEVEL_ENABLED    = builder.comment("Show diamond XP level badge").define("xp_level_badge", true);
        builder.pop();

        builder.comment("=== Bar Scale (applies to all bars) ===").push("scale");
        BAR_WIDTH  = builder.comment("Width of all bars in pixels (default 80)")
                .defineInRange("bar_width", DEFAULT_BAR_WIDTH, MIN_BAR_WIDTH, MAX_BAR_WIDTH);
        BAR_HEIGHT = builder.comment("Height of all bars in pixels (default 6)")
                .defineInRange("bar_height", DEFAULT_BAR_HEIGHT, MIN_BAR_HEIGHT, MAX_BAR_HEIGHT);
        DOT_SPEED  = builder.comment("Running dots animation speed in pixels/sec (0 = paused)")
                .defineInRange("dot_speed", DEFAULT_DOT_SPEED, MIN_DOT_SPEED, MAX_DOT_SPEED);
        builder.pop();

        builder.comment("=== XP Level Badge ===").push("xp_level");
        XP_LEVEL_OPACITY  = builder.comment("Background opacity of the XP level diamond (0-100%)")
                .defineInRange("opacity", DEFAULT_XP_LEVEL_OPACITY, MIN_XP_LEVEL_OPACITY, MAX_XP_LEVEL_OPACITY);
        XP_LEVEL_SIZE     = builder.comment("Size of the XP level diamond in pixels")
                .defineInRange("size", DEFAULT_XP_LEVEL_SIZE, MIN_XP_LEVEL_SIZE, MAX_XP_LEVEL_SIZE);
        XP_LEVEL_X_OFFSET = builder.comment("X offset from default position").defineInRange("x_offset", 0, -500, 500);
        XP_LEVEL_Y_OFFSET = builder.comment("Y offset from default position").defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.comment("=== HP Bar ===").push("hp_bar");
        HP_X_OFFSET = builder.comment("X offset from default position").defineInRange("x_offset", 0, -500, 500);
        HP_Y_OFFSET = builder.comment("Y offset from default position").defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.comment("=== Hunger Bar ===").push("hunger_bar");
        HUNGER_X_OFFSET = builder.comment("X offset from default position").defineInRange("x_offset", 0, -500, 500);
        HUNGER_Y_OFFSET = builder.comment("Y offset from default position").defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.comment("=== Oxygen Bar ===").push("oxygen_bar");
        OXYGEN_X_OFFSET = builder.comment("X offset from default position").defineInRange("x_offset", 0, -500, 500);
        OXYGEN_Y_OFFSET = builder.comment("Y offset from default position").defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.comment("=== Mount Health Bar ===").push("mount_bar");
        MOUNT_X_OFFSET = builder.comment("X offset from default position").defineInRange("x_offset", 0, -500, 500);
        MOUNT_Y_OFFSET = builder.comment("Y offset from default position").defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.comment("=== Armor Icons ===").push("armor");
        ARMOR_POSITION = builder.comment(
                "ABOVE_HP_BAR - above the HP bar",
                "LEFT_OF_HOTBAR - vertical column left of hotbar",
                "CUSTOM - use x_offset and y_offset"
        ).defineEnum("position", ArmorPosition.LEFT_OF_HOTBAR);
        ARMOR_VERTICAL  = builder.comment("Vertical (true) or horizontal (false)")
                .define("vertical", true);
        ARMOR_ICON_SIZE = builder.comment("Size of each armor icon in pixels")
                .defineInRange("icon_size", DEFAULT_ARMOR_ICON_SIZE, MIN_ARMOR_ICON_SIZE, MAX_ARMOR_ICON_SIZE);
        ARMOR_X_OFFSET  = builder.comment("X offset (used when position=CUSTOM)")
                .defineInRange("x_offset", 0, -500, 500);
        ARMOR_Y_OFFSET  = builder.comment("Y offset (used when position=CUSTOM)")
                .defineInRange("y_offset", 0, -500, 500);
        builder.pop();

        builder.pop();
        SPEC = builder.build();
    }
}
