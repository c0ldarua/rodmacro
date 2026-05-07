package com.rodmacro;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Wraps Forge's {@link Configuration} system.
 *
 * Stores two values in  config/rodmacro.cfg :
 *   activationKey : LWJGL key code for activation.
 *                   Mouse buttons are encoded as  (button - 100), so
 *                       -100 = Mouse1 (left)
 *                       -99  = Mouse2 (right)
 *                       -98  = Mouse3 (middle)   <-- default
 *   delayMs       : milliseconds to wait between casting the rod and
 *                   restoring the original hotbar slot. Clamped to [80,300].
 */
public class ConfigHandler {

    /** Mouse-3 (middle click). Matches Minecraft's KeyBinding mouse-button encoding. */
    public static final int DEFAULT_ACTIVATION_KEY = -98;
    public static final int DEFAULT_DELAY_MS      = 150;
    public static final int MIN_DELAY_MS          = 80;
    public static final int MAX_DELAY_MS          = 300;

    private static final String CATEGORY = "general";

    private final Configuration cfg;

    /** Live values read by the rest of the mod. */
    public int activationKeyCode = DEFAULT_ACTIVATION_KEY;
    public int delayMs           = DEFAULT_DELAY_MS;

    public ConfigHandler(File file) {
        this.cfg = new Configuration(file);
    }

    /** Read values from disk into memory. Creates the file with defaults if missing. */
    public void load() {
        cfg.load();

        activationKeyCode = cfg.getInt(
                "activationKey", CATEGORY,
                DEFAULT_ACTIVATION_KEY,
                -100, 255,
                "Activation key. Keyboard codes are LWJGL key codes; "
              + "mouse buttons are encoded as (button - 100) "
              + "(-100=Mouse1, -99=Mouse2, -98=Mouse3=default)."
        );

        delayMs = cfg.getInt(
                "delayMs", CATEGORY,
                DEFAULT_DELAY_MS,
                MIN_DELAY_MS, MAX_DELAY_MS,
                "Delay (ms) between casting the rod and switching back to the original slot."
        );

        if (cfg.hasChanged()) cfg.save();
    }

    /** Persist current in-memory values to disk. */
    public void save() {
        if (delayMs < MIN_DELAY_MS) delayMs = MIN_DELAY_MS;
        if (delayMs > MAX_DELAY_MS) delayMs = MAX_DELAY_MS;

        cfg.get(CATEGORY, "activationKey", DEFAULT_ACTIVATION_KEY).set(activationKeyCode);
        cfg.get(CATEGORY, "delayMs",       DEFAULT_DELAY_MS).set(delayMs);
        cfg.save();
    }
}
