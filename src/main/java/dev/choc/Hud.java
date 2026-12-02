package dev.choc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class Hud {
    private static int argb(float a, int rgb) { return ((int) (a * 255) << 24) | rgb; }

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;

        if (Settings.hud) {
            int y = 6;
            ctx.drawTextWithShadow(mc.textRenderer, "CHOC CLIENT", 6, y, argb(Settings.hudOpacity, 0xE8B04A)); y += 11;
            if (Settings.showFps) { ctx.drawTextWithShadow(mc.textRenderer, mc.getCurrentFps() + " FPS", 6, y, argb(Settings.hudOpacity, 0xF6E8D0)); y += 11; }
            if (Settings.showCoords)
                ctx.drawTextWithShadow(mc.textRenderer, String.format("XYZ %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), 6, y, argb(Settings.hudOpacity, 0xF6E8D0));
        }

        if (Settings.keystrokes) {
            int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
            int s = 18, g = 2, bx = sw - (s * 3 + g * 2) - 8, by = sh - (s * 3 + g * 2) - 8;
            key(ctx, mc, "W", mc.options.forwardKey.isPressed(), bx + s + g, by, s);
            key(ctx, mc, "A", mc.options.leftKey.isPressed(), bx, by + s + g, s);
            key(ctx, mc, "S", mc.options.backKey.isPressed(), bx + s + g, by + s + g, s);
            key(ctx, mc, "D", mc.options.rightKey.isPressed(), bx + 2 * (s + g), by + s + g, s);
            key(ctx, mc, "JUMP", mc.options.jumpKey.isPressed(), bx, by + 2 * (s + g), s * 3 + g * 2, s);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, boolean down, int x, int y, int w) { key(ctx, mc, label, down, x, y, w, w); }
    private static void key(DrawContext ctx, MinecraftClient mc, String label, boolean down, int x, int y, int w, int h) {
        float a = Settings.keystrokeOpacity;
        ctx.fill(x, y, x + w, y + h, down ? argb(a, 0xE8B04A) : argb(a, 0x3A2116));
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawTextWithShadow(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF2A1408 : 0xFFF6E8D0);
    }
}
