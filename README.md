# CrystalFPS

Fabric mod for Minecraft **1.21.1** (client only). Needs Fabric Loader 0.16+ and Java 21. No Fabric API.

**Status: not yet compiled or run in game.** Expect that the first build may report errors.

## Get the JAR without installing tools (GitHub)

1. Create a new repository on github.com.
2. Upload the **contents** of this folder, including the hidden `.github` folder. If your browser upload skips it, use "Add file > Create new file", name it `.github/workflows/build.yml`, and paste the contents in.
3. Open the **Actions** tab, then "Build mod". Run it if it has not started.
4. When it finishes, download `crystalfps-jar`. Use `crystalfps-1.0.0.jar`, not a `-sources` file.

## Or build on your computer

Install JDK 21 and Gradle 8.10, then run `gradle build` here. The JAR is in `build/libs/`.

## Install

Install Fabric Loader for 1.21.1 and put the JAR in your `mods` folder.

## Controls

- **Delete**: open or close the menu (in game, with no other screen open).
- Left-click a module to toggle it. Right-click for settings and its keybind.
- Type to search. Esc while binding clears the bind.
- Change the menu key at the bottom left of the menu.
- Settings save to `config/crystalfps.json` when the menu closes.

Every module starts off.

## What the modules can and cannot do

| Module | Effect | Expected FPS gain |
|---|---|---|
| Client-Side Crystals | Fewer model layers; hides a crystal when you hit it; previews one when you place it | Small; larger with many crystals |
| Anchor Optimizer | No anchor particles or hum, flat texture | Negligible |
| XP Bottle Speed | No splash particles, fewer orbs drawn | Noticeable during heavy XP use |
| Potato Mode | Flat colors, no AO, shading, sky or clouds | Depends on GPU; often modest |
| Entity Optimizer | Distance culling, no shadows | Good in crowded areas |
| Particle Reducer | Fewer particles | Good in fights |
| Fast Block Rendering | No ambient block sampling, block entity culling | Small to moderate |
| FPS Booster | VSync and FPS cap off, textures frozen | Large if you were capped |
| Low Graphics Mode | Vanilla fast settings | Moderate |
| Reduced Fire Overlay | Visibility only | None |
| No Weather Effects | Skips rain and snow | Good while it rains |
| Reduced Explosions | One puff instead of a cloud | Good in crystal fights |
| Optimized Item Rendering | No glint, distant drops hidden | Small to moderate |
| Minimal HUD | Less HUD | Negligible |

These are estimates, not measurements. Compare with F3 before and after.

The crystal and placement effects are **visual only**. They do not let you break or place any faster: the real crystal remains targetable until the server removes it. If the server rejects a hit or placement, the visuals correct themselves after 0.6 seconds. Some servers restrict visual prediction mods, so check the rules where you play.

Compatibility with Sodium, Iris and other rendering mods is untested.
