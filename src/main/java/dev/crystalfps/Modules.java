package dev.crystalfps;

import dev.crystalfps.Module.Category;
import dev.crystalfps.Module.Refresh;

import java.util.ArrayList;
import java.util.List;

import static dev.crystalfps.Setting.flag;
import static dev.crystalfps.Setting.range;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();

    // Client-Side Crystals
    public static final Setting CRYSTAL_SPIN = range("Spin speed", 3, 0, 6, 0.5);
    public static final Setting CRYSTAL_LAYERS = range("Model layers", 2, 1, 3, 1);
    public static final Setting CRYSTAL_BASE = flag("Hide base", true);
    public static final Setting CRYSTAL_BOB = flag("No bobbing", true);
    public static final Setting CRYSTAL_HIDE = flag("Hide on attack", true);
    public static final Setting CRYSTAL_GHOST = flag("Preview on place", true);
    public static final Module CRYSTALS = add(new Module("crystals", "Client-Side Crystals", Category.COMBAT, Refresh.NONE,
            "Lighter crystal model with instant place and break visuals.",
            CRYSTAL_SPIN, CRYSTAL_LAYERS, CRYSTAL_BASE, CRYSTAL_BOB, CRYSTAL_HIDE, CRYSTAL_GHOST));

    // Anchor Optimizer
    public static final Setting ANCHOR_PARTICLES = flag("No particles or hum", true);
    public static final Setting ANCHOR_FLAT = flag("Flat textures", true);
    public static final Module ANCHOR = add(new Module("anchor", "Anchor Optimizer", Category.COMBAT, Refresh.TEXTURES,
            "Removes respawn anchor ambient effects and texture detail.",
            ANCHOR_PARTICLES, ANCHOR_FLAT));

    // XP Bottle Speed
    public static final Setting XP_SPLASH = flag("No splash particles", true);
    public static final Setting XP_BOTTLES = flag("Hide thrown bottles", false);
    public static final Setting XP_ORBS = range("Orb view distance", 8, 0, 64, 4);
    public static final Module XP = add(new Module("xp", "XP Bottle Speed", Category.COMBAT, Refresh.NONE,
            "Cuts XP splash particles and distant orb rendering.",
            XP_SPLASH, XP_BOTTLES, XP_ORBS));

    // Potato Mode
    public static final Setting POTATO_FLAT = flag("Flat block colors", true);
    public static final Setting POTATO_SHADE = flag("No shading or AO", true);
    public static final Setting POTATO_SKY = flag("No sky or clouds", true);
    public static final Module POTATO = add(new Module("potato", "Potato Mode", Category.RENDER, Refresh.TEXTURES,
            "Solid-color blocks and no lighting detail. Reloads textures.",
            POTATO_FLAT, POTATO_SHADE, POTATO_SKY));

    public static final Setting ENTITY_DISTANCE = range("Max distance", 32, 8, 128, 8);
    public static final Setting ENTITY_SHADOWS = flag("No shadows", true);
    public static final Module ENTITIES = add(new Module("entities", "Entity Optimizer", Category.PERFORMANCE, Refresh.NONE,
            "Skips distant entities. Players and crystals always render.",
            ENTITY_DISTANCE, ENTITY_SHADOWS));

    public static final Setting PARTICLE_KEEP = range("Particles kept %", 20, 0, 100, 5);
    public static final Setting PARTICLE_BLOCKS = flag("No block breaking bits", true);
    public static final Module PARTICLES = add(new Module("particles", "Particle Reducer", Category.PERFORMANCE, Refresh.NONE,
            "Spawns fewer particles.", PARTICLE_KEEP, PARTICLE_BLOCKS));

    public static final Setting BLOCK_AMBIENT = flag("No ambient block effects", true);
    public static final Setting BLOCK_ENTITY_DISTANCE = range("Block entity distance", 32, 8, 64, 8);
    public static final Module BLOCKS = add(new Module("blocks", "Fast Block Rendering", Category.PERFORMANCE, Refresh.NONE,
            "Skips ambient block sampling and distant chests, signs, etc.",
            BLOCK_AMBIENT, BLOCK_ENTITY_DISTANCE));

    public static final Setting BOOST_ANIMATIONS = flag("Freeze animated textures", true);
    public static final Module BOOSTER = add(new Module("booster", "FPS Booster", Category.PERFORMANCE, Refresh.TEXTURES,
            "VSync and view bobbing off, no FPS cap, static textures.", BOOST_ANIMATIONS));

    public static final Module LOW_GRAPHICS = add(new Module("lowgraphics", "Low Graphics Mode", Category.RENDER, Refresh.CHUNKS,
            "Fast graphics, no clouds, shadows or biome blending."));

    public static final Setting FIRE_LOWER = range("Lower by", 0.3, 0, 0.6, 0.05);
    public static final Setting FIRE_HIDE = flag("Hide completely", false);
    public static final Module FIRE = add(new Module("fire", "Reduced Fire Overlay", Category.RENDER, Refresh.NONE,
            "Moves the first-person fire out of your view.", FIRE_LOWER, FIRE_HIDE));

    public static final Module WEATHER = add(new Module("weather", "No Weather Effects", Category.RENDER, Refresh.NONE,
            "No rain or snow rendering, splashes or rain sounds."));

    public static final Setting EXPLOSION_PUFF = flag("Keep one small puff", true);
    public static final Module EXPLOSIONS = add(new Module("explosions", "Reduced Explosions", Category.COMBAT, Refresh.NONE,
            "Replaces large explosion clouds.", EXPLOSION_PUFF));

    public static final Setting ITEM_GLINT = flag("No enchant glint", true);
    public static final Setting ITEM_DISTANCE = range("Dropped item distance", 24, 4, 64, 4);
    public static final Module ITEMS = add(new Module("items", "Optimized Item Rendering", Category.PERFORMANCE, Refresh.NONE,
            "Removes glint passes and distant dropped items.", ITEM_GLINT, ITEM_DISTANCE));

    public static final Setting HUD_EFFECTS = flag("Hide effect icons", false);
    public static final Setting HUD_SCOREBOARD = flag("Hide scoreboard", true);
    public static final Setting HUD_BOSS = flag("Hide boss bars", true);
    public static final Setting HUD_VIGNETTE = flag("Hide vignette", true);
    public static final Module HUD = add(new Module("hud", "Minimal HUD", Category.MISC, Refresh.NONE,
            "Removes HUD clutter.", HUD_EFFECTS, HUD_SCOREBOARD, HUD_BOSS, HUD_VIGNETTE));

    private static Module add(Module m) {
        ALL.add(m);
        return m;
    }

    private Modules() {}
}
