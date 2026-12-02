package dev.choc.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void choc$render(DrawContext ctx, int mx, int my, float delta, CallbackInfo ci) {
        var tr = MinecraftClient.getInstance().textRenderer;
        int w = ctx.getScaledWindowWidth();
        ctx.fill(0, 0, w, 2, 0xFFE8B04A);
        ctx.fill(0, 2, w, 3, 0xFF4A2A1A);
        ctx.drawTextWithShadow(tr, "CHOC CLIENT", 6, 8, 0xFFE8B04A);
        ctx.drawTextWithShadow(tr, "Right Shift: menu   C: zoom", 6, 20, 0xFFF6E8D0);
    }
}
