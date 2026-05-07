package com.rodmacro;

import com.rodmacro.gui.GuiSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

/**
 * Runs the rod-cast sequence and handles the post-cast delayed slot restore.
 *
 * Sequence (single-shot, never loops):
 *   1) Remember the player's current hotbar slot.
 *   2) Switch to slot 3 (index 2).
 *   3) Send a use-item packet (right-click) to cast the rod.
 *   4) Wait config.delayMs milliseconds.
 *   5) Switch back to the original slot.
 *
 * The delay is measured with System.currentTimeMillis() so the timing is
 * millisecond-accurate even though we only poll once per client tick (~50 ms).
 * Single-threaded - no race conditions with the main thread.
 */
public class MacroController {

    private boolean running         = false;
    private long    sequenceStartMs = 0L;
    private int     originalSlot    = -1;

    // ----------------------------------------------------------------- start

    /**
     * Kick off the sequence. Performs every safety check up front - if any
     * fails we silently do nothing (no partial state).
     */
    public void start() {
        if (running) return;                        // already in flight - no re-entry
        Minecraft mc = Minecraft.getMinecraft();

        // Safety: window must be focused (no background macroing).
        if (!Display.isActive())                          return;
        // Safety: any open GUI (inventory / chat / pause / our settings).
        if (mc.currentScreen != null)                     return;
        // Safety: must be in-world.
        if (mc.thePlayer == null || mc.theWorld == null)  return;

        // Step 1 - remember the player's hotbar slot.
        originalSlot = mc.thePlayer.inventory.currentItem;

        // Step 2 - switch to slot 3 (currentItem is 0-indexed: 0..8).
        mc.thePlayer.inventory.currentItem = 2;

        // Step 3 - simulate a right-click using the held item. This triggers
        // Item#onItemRightClick on the server, which is what casts the rod.
        mc.playerController.sendUseItem(
                mc.thePlayer,
                mc.theWorld,
                mc.thePlayer.inventory.getCurrentItem()
        );

        // Step 4 - arm the delayed restore.
        sequenceStartMs = System.currentTimeMillis();
        running         = true;
    }

    // -------------------------------------------------------------- per-tick

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!running) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {                 // disconnected mid-sequence
            reset();
            return;
        }

        // Abort early (and restore the slot immediately) if the user opens
        // a GUI mid-sequence - inventory, chat, ESC menu, anything except
        // our own settings panel.
        if (mc.currentScreen != null && !(mc.currentScreen instanceof GuiSettings)) {
            restoreSlot(mc);
            reset();
            return;
        }

        // Step 4 (cont.) - wait for the configured delay.
        long elapsed = System.currentTimeMillis() - sequenceStartMs;
        if (elapsed >= RodMacroMod.config.delayMs) {
            // Step 5 - switch back to the original slot.
            restoreSlot(mc);
            reset();
        }
    }

    private void restoreSlot(Minecraft mc) {
        if (originalSlot >= 0 && originalSlot <= 8 && mc.thePlayer != null) {
            mc.thePlayer.inventory.currentItem = originalSlot;
        }
    }

    private void reset() {
        running         = false;
        sequenceStartMs = 0L;
        originalSlot    = -1;
    }

    public boolean isRunning() { return running; }

    // ---------------------------------------------------------- HUD overlay

    /**
     * Tiny on-screen indicator while the sequence is mid-flight.
     * Drawn on the TEXT layer so it sits above the hotbar but below chat.
     */
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!running) return;

        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        String text = "\u00a7eRod Casting...";                  // §e = yellow
        int x = sr.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidth(text) / 2;
        int y = 8;
        mc.fontRendererObj.drawStringWithShadow(text, x, y, 0xFFFFFF);
    }
}
