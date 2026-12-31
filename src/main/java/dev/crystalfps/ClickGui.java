package dev.crystalfps;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClickGui extends Screen {
    private static final int BG = 0xF0121317, SIDE = 0xF00C0D10, CARD = 0xFF1B1D23, HOVER = 0xFF23262E,
            ACCENT = 0xFF8B6CF6, TEXT = 0xFFE8E8EC, DIM = 0xFF8A8D98, OFF = 0xFF3A3D47;
    private static final int W = 420, H = 230, SIDE_W = 96, ROW = 30, SETTING_ROW = 16;

    /** One drawn row, kept for click handling. */
    private record Hit(Module module, Setting setting, int y, int height) {}

    private static Module.Category category = null; // null = all
    private final List<Hit> hits = new ArrayList<>();
    private final float[] knobs = new float[Modules.ALL.size()];
    private String search = "";
    private Module expanded, binding;
    private boolean bindingGui;
    private Setting dragging;
    private double scroll;
    private long openedAt, lastFrame;

    public ClickGui() {
        super(Component.literal("CrystalFPS"));
    }

    @Override
    protected void init() {
        openedAt = lastFrame = Util.getMillis();
        for (int i = 0; i < knobs.length; i++) knobs[i] = Modules.ALL.get(i).enabled ? 1 : 0;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int listX() { return left() + SIDE_W + 8; }
    private int listW() { return W - SIDE_W - 16; }
    private int listTop() { return top() + 30; }
    private int listBottom() { return top() + H - 8; }

    private static String keyName(int key) {
        if (key < 0) return "none";
        return InputConstants.getKey(key, 0).getDisplayName().getString();
    }

    private List<Module> visible() {
        String q = search.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream()
                .filter(m -> q.isEmpty()
                        ? category == null || m.category == category
                        : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // No blur or dimming: cheaper, and you can still see the fight.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        float step = Math.min(1f, (now - lastFrame) / 90f);
        lastFrame = now;
        float open = Math.min(1f, (now - openedAt) / 120f);
        float eased = 1f - (1f - open) * (1f - open);

        g.pose().pushPose();
        g.pose().translate(0, (1f - eased) * 12f, 0);

        int x = left(), y = top();
        g.fill(x, y, x + W, y + H, BG);
        g.fill(x, y, x + SIDE_W, y + H, SIDE);
        g.drawString(font, "CrystalFPS", x + 10, y + 10, ACCENT, false);

        int cy = y + 30;
        for (int i = -1; i < Module.Category.values().length; i++) {
            Module.Category c = i < 0 ? null : Module.Category.values()[i];
            String label = c == null ? "All" : c == Module.Category.COMBAT ? "Combat Visuals"
                    : c == Module.Category.PERFORMANCE ? "Performance"
                    : c == Module.Category.RENDER ? "Render" : "Miscellaneous";
            boolean sel = c == category && search.isEmpty();
            if (sel) g.fill(x, cy - 4, x + 2, cy + 12, ACCENT);
            g.drawString(font, label, x + 10, cy, sel ? TEXT : DIM, false);
            cy += 18;
        }
        g.drawString(font, "Menu key:", x + 8, y + H - 48, DIM, false);
        g.drawString(font, bindingGui ? "press..." : keyName(Config.guiKey), x + 8, y + H - 37, ACCENT, false);
        g.drawString(font, "Save", x + 8, y + H - 18, TEXT, false);
        g.drawString(font, "Reload", x + 46, y + H - 18, TEXT, false);

        g.fill(listX(), y + 8, listX() + listW(), y + 24, CARD);
        g.drawString(font, search.isEmpty() ? "Type to search..." : search + "_",
                listX() + 6, y + 12, search.isEmpty() ? DIM : TEXT, false);

        hits.clear();
        g.enableScissor(listX(), listTop(), listX() + listW(), listBottom());
        int ry = listTop() - (int) scroll;
        for (Module m : visible()) {
            int i = Modules.ALL.indexOf(m);
            float target = m.enabled ? 1 : 0;
            knobs[i] += (target - knobs[i]) * step;

            boolean hover = mouseX >= listX() && mouseX < listX() + listW() && mouseY >= ry && mouseY < ry + ROW - 2;
            g.fill(listX(), ry, listX() + listW(), ry + ROW - 2, hover ? HOVER : CARD);
            g.drawString(font, m.name, listX() + 6, ry + 4, TEXT, false);
            g.drawString(font, font.plainSubstrByWidth(m.description, listW() - 50), listX() + 6, ry + 16, DIM, false);
            int tx = listX() + listW() - 30;
            g.fill(tx, ry + 4, tx + 22, ry + 14, m.enabled ? ACCENT : OFF);
            int kx = tx + 1 + (int) (knobs[i] * 12);
            g.fill(kx, ry + 5, kx + 8, ry + 13, TEXT);
            hits.add(new Hit(m, null, ry, ROW - 2));
            ry += ROW;

            if (m != expanded) continue;
            String bind = binding == m ? "press a key (Esc clears)" : keyName(m.key);
            g.drawString(font, "Keybind: " + bind, listX() + 12, ry + 3, ACCENT, false);
            hits.add(new Hit(m, null, ry, -SETTING_ROW)); // negative height marks the keybind row
            ry += SETTING_ROW;
            for (Setting s : m.settings) {
                g.drawString(font, s.name, listX() + 12, ry + 3, TEXT, false);
                int sx = listX() + listW() - 90;
                if (s.toggle) {
                    g.drawString(font, s.on() ? "ON" : "OFF", sx + 66, ry + 3, s.on() ? ACCENT : DIM, false);
                } else {
                    double frac = (s.get() - s.min) / (s.max - s.min);
                    g.fill(sx, ry + 6, sx + 56, ry + 8, OFF);
                    g.fill(sx, ry + 6, sx + (int) (frac * 56), ry + 8, ACCENT);
                    String v = s.step < 1 ? String.format(Locale.ROOT, "%.2f", s.get()) : String.valueOf((int) s.get());
                    g.drawString(font, v, sx + 62, ry + 3, DIM, false);
                }
                hits.add(new Hit(m, s, ry, SETTING_ROW));
                ry += SETTING_ROW;
            }
            ry += 4;
        }
        g.disableScissor();
        g.pose().popPose();

        double contentHeight = ry + scroll - listTop();
        scroll = Math.max(0, Math.min(scroll, contentHeight - (listBottom() - listTop())));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        if (mx >= x && mx < x + SIDE_W && my >= y && my < y + H) {
            int index = (int) Math.floor((my - (y + 26)) / 18.0);
            if (index >= 0 && index <= Module.Category.values().length) {
                category = index == 0 ? null : Module.Category.values()[index - 1];
                search = "";
                scroll = 0;
            } else if (my >= y + H - 50 && my < y + H - 26) {
                bindingGui = true;
                binding = null;
            } else if (my >= y + H - 22) {
                if (mx < x + 40) {
                    Config.save();
                } else {
                    reload();
                }
            }
            return true;
        }
        if (mx < listX() || mx >= listX() + listW() || my < listTop() || my >= listBottom()) return false;
        for (Hit h : hits) {
            if (my < h.y || my >= h.y + Math.abs(h.height)) continue;
            if (h.height < 0) {
                binding = h.module;
                bindingGui = false;
            } else if (h.setting == null) {
                if (button == 1) expanded = expanded == h.module ? null : h.module;
                else h.module.toggle();
            } else if (h.setting.toggle) {
                h.setting.set(h.setting.on() ? 0 : 1);
                Refresher.request(h.module.refresh);
            } else {
                dragging = h.setting;
                drag(mx);
            }
            return true;
        }
        return false;
    }

    private void reload() {
        boolean[] before = new boolean[Modules.ALL.size()];
        for (int i = 0; i < before.length; i++) before[i] = Modules.ALL.get(i).enabled;
        Config.load();
        for (int i = 0; i < before.length; i++) {
            Module m = Modules.ALL.get(i);
            if (before[i] != m.enabled) VanillaOptions.apply(m);
            Refresher.request(m.refresh);
        }
    }

    private void drag(double mx) {
        double frac = (mx - (listX() + listW() - 90)) / 56.0;
        dragging.set(dragging.min + Math.max(0, Math.min(1, frac)) * (dragging.max - dragging.min));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        drag(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, scroll - sy * 20);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        boolean escape = key == 256;
        if (bindingGui) {
            if (!escape) Config.guiKey = key;
            bindingGui = false;
            return true;
        }
        if (binding != null) {
            binding.key = escape || key == Config.guiKey ? -1 : key;
            binding = null;
            return true;
        }
        if (escape || key == Config.guiKey) {
            onClose();
            return true;
        }
        if (key == 259 && !search.isEmpty()) { // backspace
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (binding != null || bindingGui || c < 32 || search.length() >= 30) return false;
        search += c;
        scroll = 0;
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
