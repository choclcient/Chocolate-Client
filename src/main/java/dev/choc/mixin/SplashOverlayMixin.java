package dev.choc.mixin;

import dev.choc.Settings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Chocolate-drip loading screen drawn over the vanilla splash. */
@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Unique private static long chocStart = -1;

    @Inject(method = "render", at = @At("TAIL"))
    private void choc$render(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        if (chocStart < 0) chocStart = System.currentTimeMillis();
        float t = (System.currentTimeMillis() - chocStart) / 1000f;
        float dur = Math.max(0.5f, Settings.splashSeconds);
        float p = Math.min(1f, t / dur);
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        ctx.fill(0, 0, w, h, 0xFF1C0F09);
        for (int x = 0; x < w; x += 6) {
            float seed = ((x * 31) % 17) / 17f;
            int len = (int) (Math.min(1f, p * 1.3f) * h * (0.15f + 0.35f * seed)) + (int) (Math.sin(t * 2 + x) * 4);
            ctx.fill(x, 0, x + 5, len, 0xFF4A2A1A);
            ctx.fill(x, len, x + 5, len + 4, 0xFFE8B04A);
        }

        var tr = MinecraftClient.getInstance().textRenderer;
        int cx = w / 2, cy = h / 2;
        ctx.drawCenteredTextWithShadow(tr, Text.literal("C  H  O  C     C  L  I  E  N  T"), cx, cy - 12, 0xFFFFD98A);
        ctx.drawCenteredTextWithShadow(tr, Text.literal("the sweetest client experience"), cx, cy + 2, 0xFFF6E8D0);
        int bw = 160;
        ctx.fill(cx - bw / 2 - 1, cy + 22, cx + bw / 2 + 1, cy + 29, 0xFFB8772A);
        ctx.fill(cx - bw / 2, cy + 23, cx + bw / 2, cy + 28, 0xFF1C0F09);
        ctx.fill(cx - bw / 2, cy + 23, cx - bw / 2 + (int) (bw * p), cy + 28, 0xFFE8B04A);
    }
}
