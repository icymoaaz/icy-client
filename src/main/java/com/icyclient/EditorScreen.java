package com.icyclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Right Shift menu: drag modules around and change how they look. */
public class EditorScreen extends Screen {
    private static final int ICE = 0xFF8FE3FF;
    private static final int PANEL = 0xE00B1C2E;
    private static final int PANEL_W = 210;
    private static final int PANEL_H = 164;
    private static final int SWATCH = 14;

    private static final int[] TEXT_COLORS = {
            0xFFBFEFFF, 0xFF55DDFF, 0xFF5599FF, 0xFFFFFFFF, 0xFF55FF99,
            0xFFFFFF55, 0xFFFFAA33, 0xFFFF5566, 0xFFDD88FF
    };
    private static final int[] BACKGROUND_COLORS = {
            0x90102A40, 0x90000000, 0x901E5A80, 0x906FC8E8, 0x90FFFFFF,
            0x90301850, 0x90401018, 0x90103818, 0xE0081420
    };

    private Module selected = Config.fps();
    private Module dragging;
    private double grabX;
    private double grabY;

    public EditorScreen() {
        super(Component.literal("Icy Client"));
    }

    private int panelX() {
        return (width - PANEL_W) / 2;
    }

    private int panelY() {
        return (height - PANEL_H) / 2;
    }

    @Override
    protected void init() {
        int x = panelX() + 8;
        int y = panelY() + 22;
        int half = (PANEL_W - 20) / 2;

        add("FPS", x, y, half, () -> selected = Config.fps());
        add("Coords", x + half + 4, y, half, () -> selected = Config.coords());
        add("Show: " + onOff(selected.enabled), x, y + 22, half, () -> selected.enabled = !selected.enabled);
        add("Background: " + onOff(selected.background), x + half + 4, y + 22, half,
                () -> selected.background = !selected.background);
        add("Size -", x, y + 44, 40, () -> selected.scale = Math.max(0.5f, selected.scale - 0.1f));
        add("Size +", x + 44, y + 44, 40, () -> selected.scale = Math.min(3.0f, selected.scale + 0.1f));
        add("Shadow", x + 88, y + 44, 50, () -> selected.shadow = !selected.shadow);
        add("Reset", x + 142, y + 44, 52, () -> {
            Config.reset(selected);
            selected = selected.id.equals("fps") ? Config.fps() : Config.coords();
        });
    }

    private void add(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> {
            action.run();
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private int textSwatchY() {
        return panelY() + 100;
    }

    private int backgroundSwatchY() {
        return panelY() + 130;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x50061525);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int px = panelX();
        int py = panelY();
        graphics.fill(px, py, px + PANEL_W, py + PANEL_H, PANEL);
        graphics.fill(px, py, px + PANEL_W, py + 2, ICE);
        graphics.drawCenteredString(font, "ICY CLIENT", width / 2, py + 8, ICE);

        graphics.drawString(font, "Text color", px + 8, textSwatchY() - 11, ICE, true);
        drawSwatches(graphics, TEXT_COLORS, textSwatchY(), selected.textColor);
        graphics.drawString(font, "Background color", px + 8, backgroundSwatchY() - 11, ICE, true);
        drawSwatches(graphics, BACKGROUND_COLORS, backgroundSwatchY(), selected.backgroundColor);
        graphics.drawCenteredString(font, "Drag FPS / Coords to move them", width / 2, py + PANEL_H - 12, 0xFF7FA8C0);

        super.render(graphics, mouseX, mouseY, delta);

        // Modules are drawn last so they stay visible while dragging over the panel.
        for (Module module : Config.modules()) {
            Hud.draw(graphics, module);
            Hud.Box box = Hud.box(module);
            if (!module.enabled) graphics.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), 0xB0000000);
            outline(graphics, box.x() - 1, box.y() - 1, box.width() + 2, box.height() + 2,
                    module == selected ? ICE : 0x80FFFFFF);
        }
    }

    private void drawSwatches(GuiGraphics graphics, int[] colors, int y, int current) {
        for (int i = 0; i < colors.length; i++) {
            int x = panelX() + 9 + i * (SWATCH + 8);
            graphics.fill(x, y, x + SWATCH, y + SWATCH, colors[i] | 0xFF000000);
            if (colors[i] == current) outline(graphics, x - 2, y - 2, SWATCH + 4, SWATCH + 4, 0xFFFFFFFF);
        }
    }

    private static void outline(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x, y, x + w, y + 1, color);
        graphics.fill(x, y + h - 1, x + w, y + h, color);
        graphics.fill(x, y, x + 1, y + h, color);
        graphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    private int swatchAt(double mx, double my, int y, int count) {
        if (my < y || my >= y + SWATCH) return -1;
        for (int i = 0; i < count; i++) {
            int x = panelX() + 9 + i * (SWATCH + 8);
            if (mx >= x && mx < x + SWATCH) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() == 0) {
            // Modules first: they are drawn on top of the panel.
            for (Module module : Config.modules()) {
                Hud.Box box = Hud.box(module);
                if (box.contains(mx, my)) {
                    selected = module;
                    dragging = module;
                    grabX = mx - box.x();
                    grabY = my - box.y();
                    rebuildWidgets();
                    return true;
                }
            }
            int text = swatchAt(mx, my, textSwatchY(), TEXT_COLORS.length);
            if (text >= 0) {
                selected.textColor = TEXT_COLORS[text];
                return true;
            }
            int background = swatchAt(mx, my, backgroundSwatchY(), BACKGROUND_COLORS.length);
            if (background >= 0) {
                selected.backgroundColor = BACKGROUND_COLORS[background];
                selected.background = true;
                rebuildWidgets();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            Hud.Box box = Hud.box(dragging);
            dragging.x = clamp((event.x() - grabX) / Math.max(1, width - box.width()));
            dragging.y = clamp((event.y() - grabY) / Math.max(1, height - box.height()));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            Config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (IcyClient.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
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
