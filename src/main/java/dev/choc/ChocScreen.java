package dev.choc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Draggable chocolate windows. Mouse is polled via GLFW so it doesn't depend on Screen input signatures. */
public class ChocScreen extends Screen {
    record Toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {}
    record Slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set) {}
    static class Win { String title; int x, y, w = 140; List<Object> rows = new ArrayList<>(); Win(String t, int x, int y) { title = t; this.x = x; this.y = y; } }

    private final List<Win> wins = new ArrayList<>();
    private Win dragWin; private int dragDX, dragDY;
    private Slider activeSlider; private Win activeSliderWin;
    private boolean wasDown;

    public ChocScreen() {
        super(Text.literal("Choc Client"));
        Win visual = new Win("Visual", 20, 20);
        visual.rows.add(new Toggle("Fullbright", () -> Settings.fullbright, v -> Settings.fullbright = v));
        visual.rows.add(new Slider("Zoom factor", 1.5f, 10f, () -> Settings.zoomFactor, v -> Settings.zoomFactor = v));
        Win hud = new Win("HUD", 180, 20);
        hud.rows.add(new Toggle("HUD", () -> Settings.hud, v -> Settings.hud = v));
        hud.rows.add(new Toggle("Show FPS", () -> Settings.showFps, v -> Settings.showFps = v));
        hud.rows.add(new Toggle("Show coords", () -> Settings.showCoords, v -> Settings.showCoords = v));
        hud.rows.add(new Slider("HUD opacity", 0.2f, 1f, () -> Settings.hudOpacity, v -> Settings.hudOpacity = v));
        Win keys = new Win("Keystrokes", 340, 20);
        keys.rows.add(new Toggle("Keystrokes", () -> Settings.keystrokes, v -> Settings.keystrokes = v));
        keys.rows.add(new Slider("Opacity", 0.2f, 1f, () -> Settings.keystrokeOpacity, v -> Settings.keystrokeOpacity = v));
        Win misc = new Win("Startup", 500, 20);
        misc.rows.add(new Slider("Loading anim (s)", 1f, 8f, () -> Settings.splashSeconds, v -> Settings.splashSeconds = v));
        wins.add(visual); wins.add(hud); wins.add(keys); wins.add(misc);
    }

    @Override public boolean shouldPause() { return false; }

    private static int rowH(Object o) { return o instanceof Slider ? 24 : 14; }
    private int winH(Win w) { int h = 16 + 4; for (Object o : w.rows) h += rowH(o); return h; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x99140A05);
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) press(mx, my);
        if (down) drag(mx, my); else { dragWin = null; activeSlider = null; }
        wasDown = down;

        for (Win w : wins) {
            ctx.fill(w.x, w.y, w.x + w.w, w.y + winH(w), 0xEE3A2116);
            ctx.fill(w.x, w.y, w.x + w.w, w.y + 16, 0xFFB8772A);
            ctx.fill(w.x, w.y + 16, w.x + w.w, w.y + 17, 0xFFFFD98A);
            ctx.drawTextWithShadow(textRenderer, w.title, w.x + 6, w.y + 4, 0xFF2A1408);
            int y = w.y + 20;
            for (Object o : w.rows) {
                if (o instanceof Toggle t) {
                    ctx.drawTextWithShadow(textRenderer, t.name(), w.x + 6, y + 3, 0xFFF6E8D0);
                    ctx.fill(w.x + w.w - 18, y + 2, w.x + w.w - 6, y + 12, t.get().get() ? 0xFFE8B04A : 0xFF1C0F09);
                } else if (o instanceof Slider s) {
                    ctx.drawTextWithShadow(textRenderer, s.name() + ": " + String.format("%.2f", s.get().get()), w.x + 6, y + 1, 0xFFF6E8D0);
                    int bx = w.x + 6, bw = w.w - 12;
                    ctx.fill(bx, y + 13, bx + bw, y + 18, 0xFF1C0F09);
                    float t = (s.get().get() - s.min()) / (s.max() - s.min());
                    ctx.fill(bx, y + 13, bx + (int) (bw * t), y + 18, 0xFFE8B04A);
                }
                y += rowH(o);
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("CHOC CLIENT  -  drag windows, click toggles, drag sliders"), width / 2, height - 14, 0xFFE8B04A);
    }

    private void press(int mx, int my) {
        for (int i = wins.size() - 1; i >= 0; i--) {
            Win w = wins.get(i);
            if (mx < w.x || mx > w.x + w.w || my < w.y || my > w.y + winH(w)) continue;
            wins.remove(i); wins.add(w); // bring to front
            if (my < w.y + 16) { dragWin = w; dragDX = mx - w.x; dragDY = my - w.y; return; }
            int y = w.y + 20;
            for (Object o : w.rows) {
                if (my >= y && my < y + rowH(o)) {
                    if (o instanceof Toggle t) t.set().accept(!t.get().get());
                    else if (o instanceof Slider s) { activeSlider = s; activeSliderWin = w; drag(mx, my); }
                    return;
                }
                y += rowH(o);
            }
            return;
        }
    }

    private void drag(int mx, int my) {
        if (dragWin != null) { dragWin.x = mx - dragDX; dragWin.y = my - dragDY; }
        if (activeSlider != null) {
            float t = Math.max(0f, Math.min(1f, (mx - (activeSliderWin.x + 6f)) / (activeSliderWin.w - 12f)));
            activeSlider.set().accept(activeSlider.min() + (activeSlider.max() - activeSlider.min()) * t);
        }
    }
}
