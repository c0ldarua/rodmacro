# Rod Macro – Minecraft 1.8.9 Forge

Single-action rod-cast macro for private 1.8.9 PvP practice.

Press once → swap to slot 3 → right-click rod → wait → swap back to your original slot.
No looping, no auto-repeat.

---

## What's in the box

```
rodmacro/
├── build.gradle                        # ForgeGradle 1.2 build
├── gradle.properties
└── src/main/
    ├── java/com/rodmacro/
    │   ├── RodMacroMod.java            # @Mod entry point, registers handlers
    │   ├── ConfigHandler.java          # Forge Configuration wrapper
    │   ├── KeyHandler.java             # KeyBindings (activation + settings)
    │   ├── MacroController.java        # the actual sequence + HUD overlay
    │   └── gui/GuiSettings.java        # in-game settings panel
    └── resources/
        └── mcmod.info
```

## Defaults

| Setting           | Default                      | Range            |
|-------------------|------------------------------|------------------|
| Activation key    | **Mouse Button 3** (middle)  | any key / mouse  |
| Settings panel    | **RCTRL** (hard-coded)       | n/a              |
| Rod slot          | **3** (hard-coded, index 2)  | n/a              |
| Post-cast delay   | **150 ms**                   | 80 – 300 ms      |

All settings live in `.minecraft/config/rodmacro.cfg` and are saved automatically the moment you change them in the panel.

## Safety checks (macro silently does nothing if…)

- Minecraft window is not focused (`Display.isActive()` is false)
- Any GUI is open (inventory, chat, ESC, etc.)
- Player is not in a world

If you open a GUI **during** the wait, the macro restores your original slot immediately and aborts.

---

## Build instructions

You need:
- **JDK 8** (Forge 1.8.9 will not build on Java 17+)
- Internet access for the first build (ForgeGradle downloads MC + mappings)

From this folder:

```bash
# one-time setup (downloads decompiled MC + applies mappings)
./gradlew setupDecompWorkspace

# build the jar
./gradlew build
```

The output jar will be at:

```
build/libs/rodmacro-1.0.0.jar
```

> If `./gradlew` says `Could not find net.minecraftforge.gradle:ForgeGradle:1.2-SNAPSHOT`, make sure you're using Java 8. ForgeGradle 1.2 does not run on newer JDKs.

## Install

1. Install Minecraft Forge 1.8.9 (build 11.15.1.2318 or compatible) on your client.
2. Drop `rodmacro-1.0.0.jar` into your `.minecraft/mods/` folder.
3. Launch the 1.8.9-Forge profile.

## Usage

- Click **Mouse 3** while in-world → rod casts, slot returns 150 ms later.
- Press **RCTRL** → settings panel opens. Click the activation button to rebind, or use `-10` / `+10` to tune the delay.
- The text `Rod Casting...` appears at the top of the screen for the duration of the sequence.
- The keybindings also show up under **Options → Controls → "Rod Macro"**, so you can rebind there too if you prefer.

## Notes / caveats

- Mouse-3 conflicts with vanilla **Pick Block** by default. Both will fire on the same click. If that bothers you, rebind one of them in Options → Controls.
- The mod is `clientSideOnly = true`, so it doesn't need to be installed on the server.
- Delay timing uses `System.currentTimeMillis()` checked once per client tick — millisecond-accurate without spawning extra threads.
- Slot 3 is hard-coded as requested. If slot 3 is empty, the right-click is still sent (no-op for an empty hand) and the slot is restored normally.
