package com.rodmacro;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Main mod class.
 *
 * Lifecycle (Forge):
 *   preInit -> create + load the config file (Forge Configuration system)
 *   init    -> build keybindings, register tick / input / overlay handlers
 *
 * Client-only mod: nothing runs server-side, so we mark clientSideOnly=true
 * to avoid being required on servers.
 */
@Mod(
    modid = RodMacroMod.MODID,
    name = RodMacroMod.NAME,
    version = RodMacroMod.VERSION,
    clientSideOnly = true,
    acceptedMinecraftVersions = "[1.8.9]"
)
public class RodMacroMod {

    public static final String MODID   = "rodmacro";
    public static final String NAME    = "Rod Macro";
    public static final String VERSION = "1.0.0";

    /** Singleton-style references – simple to access from GUI / handlers. */
    public static RodMacroMod      instance;
    public static ConfigHandler    config;
    public static KeyHandler       keyHandler;
    public static MacroController  macro;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        instance = this;
        // The suggested config file lives under  .minecraft/config/rodmacro.cfg
        config = new ConfigHandler(event.getSuggestedConfigurationFile());
        config.load();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        // Order matters: keybinds need config (for the saved activation key)
        keyHandler = new KeyHandler();
        macro      = new MacroController();

        // Register the two KeyBindings with Minecraft's KeyBinding system.
        // This makes them appear in Options -> Controls -> "Rod Macro".
        ClientRegistry.registerKeyBinding(keyHandler.activationKey);
        ClientRegistry.registerKeyBinding(keyHandler.settingsKey);

        // ---- Event bus registration ----
        // In 1.8.9 there are two event buses:
        //   * FMLCommonHandler.instance().bus()  -> TickEvent, InputEvent, ConfigChangedEvent
        //   * MinecraftForge.EVENT_BUS           -> RenderGameOverlayEvent and most world/entity events
        // We register on whichever the handler actually listens to.
        FMLCommonHandler.instance().bus().register(keyHandler);
        FMLCommonHandler.instance().bus().register(macro);
        MinecraftForge.EVENT_BUS.register(macro);   // for the on-screen "Rod Casting..." overlay
    }
}
