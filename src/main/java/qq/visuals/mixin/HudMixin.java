package qq.visuals.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qq.visuals.Feature;

@Mixin(InGameHud.class)
public class HudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void qq$crosshair(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        if (Feature.CROSSHAIR.on) ci.cancel();
    }
}
