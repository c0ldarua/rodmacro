package com.rodmacro.gui;

import com.rodmacro.ConfigHandler;
import com.rodmacro.RodMacroMod;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/**
 * In-game settings panel, opened with RCTRL.
 *
 * Lets the user:
 *   - Re-bind the macro activation key (any keyboard key OR mouse button).
 *   - Adjust the post-cast delay in 10 ms steps within [80, 300].
 *   - Reset to defaults.
 *
 * All changes are persisted to the config file immediately via
 * {@link ConfigHandler#save()} so there is no save vs. cancel ambiguity.
 */
public class GuiSettings extends GuiScreen {

    // Button IDs
    private static final int ID_KEYBIND  = 0;
    private static final int ID_DELAY_DN = 1;
    private static final int ID_DELAY_UP = 2;
    private static final int ID_RESET    = 3;
    private static final int ID_DONE     = 4;

    private GuiButton keyBindButton;

    /** True while we're capturing the next key/mouse input as the new bind. */
    private boolean awaitingKey = false;

    @Override
    public void initGui() {
        buttonList.clear();
        int cx = width / 2;
        int top = height / 2 - 60;

        keyBindButton = new GuiButton(ID_KEYBIND, cx - 100, top, 200, 20, getKeyButtonLabel());
        GuiButton delayDn  = new GuiButton(ID_DELAY_DN, cx - 100, top + 50,   60, 20, "-10 ms");
        GuiButton delayUp  = new GuiButton(ID_DELAY_UP, cx +  40, top + 50,   60, 20, "+10 ms");
        GuiButton resetBtn = new GuiButton(ID_RESET,    cx - 100, top + 90,  200, 20, "Reset to Defaults");
        GuiButton doneBtn  = new GuiButton(ID_DONE,     cx - 100, top + 120, 200, 20, "Done");

        buttonList.add(keyBindButton);
        buttonList.add(delayDn);
        buttonList.add(delayUp);
        buttonList.add(resetBtn);
        buttonList.add(doneBtn);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int cx = width / 2;
        int top = height / 2 - 60;

        drawCenteredString(fontRendererObj, "\u00a7eRod Macro \u00a77- Settings",
                cx, top - 40, 0xFFFFFF);

        drawCenteredString(fontRendererObj, "Activation Key", cx, top - 12, 0xAAAAAA);

        drawCenteredString(fontRendererObj,
                "Delay: \u00a7a" + RodMacroMod.config.delayMs + " ms"
              + "  \u00a77(min " + ConfigHandler.MIN_DELAY_MS
              + ", max " + ConfigHandler.MAX_DELAY_MS + ")",
                cx, top + 35, 0xFFFFFF);

        drawCenteredString(fontRendererObj,
                "\u00a78Press RCTRL or ESC to close",
                cx, height - 16, 0x888888);

        // Refresh the keybind button label every frame.
        keyBindButton.displayString = awaitingKey
                ? "\u00a7e> Press any key / mouse <"
                : getKeyButtonLabel();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    // -------------------------------------------------------------- buttons

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case ID_KEYBIND:
                awaitingKey = true;
                break;

            case ID_DELAY_DN:
                RodMacroMod.config.delayMs = Math.max(
                        ConfigHandler.MIN_DELAY_MS,
                        RodMacroMod.config.delayMs - 10);
                RodMacroMod.config.save();
                break;

            case ID_DELAY_UP:
                RodMacroMod.config.delayMs = Math.min(
                        ConfigHandler.MAX_DELAY_MS,
                        RodMacroMod.config.delayMs + 10);
                RodMacroMod.config.save();
                break;

            case ID_RESET:
                RodMacroMod.config.delayMs           = ConfigHandler.DEFAULT_DELAY_MS;
                RodMacroMod.config.activationKeyCode = ConfigHandler.DEFAULT_ACTIVATION_KEY;
                RodMacroMod.config.save();
                applyKeyBinding(ConfigHandler.DEFAULT_ACTIVATION_KEY);
                break;

            case ID_DONE:
                mc.displayGuiScreen(null);
                break;
        }
    }

    // ---------------------------------------------------------- key capture

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (awaitingKey) {
            // ESC cancels the rebind without changing anything.
            if (keyCode != Keyboard.KEY_ESCAPE) {
                setActivationKey(keyCode);
            }
            awaitingKey = false;
            return;
        }

        // RCTRL toggles the panel closed (matches the open shortcut).
        if (keyCode == Keyboard.KEY_RCONTROL || keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
            return;
        }

        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (awaitingKey) {
            // Minecraft's KeyBinding encodes mouse buttons as (button - 100).
            setActivationKey(mouseButton - 100);
            awaitingKey = false;
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    /**
     * GuiScreen only forwards the first three mouse buttons to mouseClicked().
     * To capture Mouse4/Mouse5 etc. as bindable buttons, read raw mouse events
     * directly while in "awaiting key" mode.
     */
    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        if (awaitingKey) {
            int btn = Mouse.getEventButton();
            if (btn >= 0 && Mouse.getEventButtonState()) {
                setActivationKey(btn - 100);
                awaitingKey = false;
            }
        }
    }

    // -------------------------------------------------------------- helpers

    private void setActivationKey(int newCode) {
        RodMacroMod.config.activationKeyCode = newCode;
        RodMacroMod.config.save();
        applyKeyBinding(newCode);
    }

    /** Push the new key code into the live KeyBinding so it takes effect immediately. */
    private void applyKeyBinding(int newCode) {
        KeyBinding kb = RodMacroMod.keyHandler.activationKey;
        kb.setKeyCode(newCode);
        // Required: rebuilds the keycode -> keybinding hash that Minecraft
        // uses to dispatch input events. Without this the new code wouldn't
        // fire isPressed() until the next world reload.
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    /** Human-readable label for the currently bound key/mouse button. */
    private String getKeyButtonLabel() {
        int code = RodMacroMod.config.activationKeyCode;
        if (code < 0) {
            // -100 -> Mouse 1, -99 -> Mouse 2, -98 -> Mouse 3
            return "Mouse " + (code + 101);
        }
        try {
            String name = Keyboard.getKeyName(code);
            return name != null ? name : ("Key " + code);
        } catch (Exception e) {
            return "Key " + code;
        }
    }

    /** Don't pause the world while this GUI is open. */
    @Override
    public boolean doesGuiPauseGame() { return false; }
}
