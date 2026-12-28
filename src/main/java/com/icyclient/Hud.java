package com.icyclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class Hud {
    private static final int PADDING = 4;
    private static final int LINE = 10;
    private static final int BIOME_COLOR = 0xFF55FF55;

    private record Row(String text, String value, String side) {
    }

    public record Box(int x, int y, int width, int height) {
        public boolean contains(double mx, double my) {
            return mx >= x && mx < x + width && my >= y && my < y + height;
        }
    }

    private static List<Row> rows(Module module) {
        Minecraft mc = Minecraft.getInstance();
        List<Row> rows = new ArrayList<>();
        if (module.id.equals("fps")) {
            rows.add(new Row(mc.getFps() + " FPS", "", ""));
            return rows;
        }
        if (mc.player == null || mc.level == null) return rows;

        BlockPos pos = mc.player.blockPosition();
        String facing = "";
        String signX = "";
        String signZ = "";
        switch (mc.player.getDirection()) {
            case NORTH -> { facing = "N"; signZ = "-"; }
            case SOUTH -> { facing = "S"; signZ = "+"; }
            case WEST -> { facing = "W"; signX = "-"; }
            case EAST -> { facing = "E"; signX = "+"; }
            default -> { }
        }
        String biome = mc.level.getBiome(pos).unwrapKey()
                .map(key -> Component.translatable(
                        "biome." + key.identifier().getNamespace() + "." + key.identifier().getPath()).getString())
                .orElse("?");

        rows.add(new Row("X: " + pos.getX(), "", signX));
        rows.add(new Row("Y: " + pos.getY(), "", facing));
        rows.add(new Row("Z: " + pos.getZ(), "", signZ));
        rows.add(new Row("C: " + mc.levelRenderer.countRenderedSections() + "/"
                + mc.options.getEffectiveRenderDistance(), "", ""));
        rows.add(new Row("Biome: ", biome, ""));
        return rows;
    }

    private static int width(Module module, List<Row> rows) {
        Minecraft mc = Minecraft.getInstance();
        int widest = module.id.equals("coords") ? 80 : 0;
        for (Row row : rows) {
            int side = row.side().isEmpty() ? 0 : 14;
            widest = Math.max(widest, mc.font.width(row.text() + row.value()) + side);
        }
        return widest + PADDING * 2;
    }

    /** Where the module is on screen, in GUI pixels. */
    public static Box box(Module module) {
        Minecraft mc = Minecraft.getInstance();
        List<Row> rows = rows(module);
        int w = Math.round(width(module, rows) * module.scale);
        int h = Math.round((rows.size() * LINE + PADDING * 2 - 2) * module.scale);
        int x = (int) Math.round(module.x * Math.max(0, mc.getWindow().getGuiScaledWidth() - w));
        int y = (int) Math.round(module.y * Math.max(0, mc.getWindow().getGuiScaledHeight() - h));
        return new Box(x, y, w, h);
    }

    public static void draw(GuiGraphics graphics, Module module) {
        Minecraft mc = Minecraft.getInstance();
        List<Row> rows = rows(module);
        if (rows.isEmpty()) return;
        Box box = box(module);
        int width = width(module, rows);
        int height = rows.size() * LINE + PADDING * 2 - 2;

        graphics.pose().pushMatrix();
        graphics.pose().translate((float) box.x(), (float) box.y());
        graphics.pose().scale(module.scale, module.scale);
        if (module.background) graphics.fill(0, 0, width, height, module.backgroundColor);

        int y = PADDING;
        for (Row row : rows) {
            graphics.drawString(mc.font, row.text(), PADDING, y, module.textColor, module.shadow);
            if (!row.value().isEmpty()) {
                graphics.drawString(mc.font, row.value(), PADDING + mc.font.width(row.text()), y,
                        BIOME_COLOR, module.shadow);
            }
            if (!row.side().isEmpty()) {
                graphics.drawString(mc.font, row.side(), width - PADDING - mc.font.width(row.side()), y,
                        module.textColor, module.shadow);
            }
            y += LINE;
        }
        graphics.pose().popMatrix();
    }
}
