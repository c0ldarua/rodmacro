package com.rodmacro;

import com.rodmacro.gui.GuiSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * Owns the two {@link KeyBinding}s and polls them every client tick.
 *
 * Why poll on ClientTickEvent (rather than KeyInputEvent / MouseInputEvent)?
 *   Minecraft's KeyBinding system already handles BOTH keyboard keys and
 *   mouse buttons (mouse buttons use negative key codes). Polling
 *   {@code KeyBinding#isPressed()} once per tick gives us a uniform
 *   "press fired" signal regardless of whether the user bound a keyboard
 *   key or a mouse button. {@code isPressed()} also auto-decrements the
 *   internal press counter, so each physical press fires exactly once.
 */
public class KeyHandler {

    private static final String CATEGORY = "Rod Macro";

    /** User-rebindable key that runs the macro. Default: middle mouse (-98). */
    public final KeyBinding activationKey;

    /** Hard-coded RCTRL - opens the settings GUI. */
    public final KeyBinding settingsKey;

    public KeyHandler() {
        activationKey = new KeyBinding(
                "Activate Rod Macro",
                RodMacroMod.config.activationKeyCode,   // last value loaded from disk
                CATEGORY
        );
        settingsKey = new KeyBinding(
                "Open Settings (RCTRL)",
                Keyboard.KEY_RCONTROL,
                CATEGORY
        );
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) return;

        // Drain every pending press of the settings key. Don't open the GUI
        // if another GUI is already on-screen (e.g. inventory).
        while (settingsKey.isPressed()) {
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new GuiSettings());
            }
        }

        // Drain pending presses of the activation key.
        while (activationKey.isPressed()) {
            // The macro itself performs every safety check before doing any work.
            RodMacroMod.macro.start();
        }
    }
}
