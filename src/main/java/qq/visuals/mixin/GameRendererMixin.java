package qq.visuals.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qq.visuals.Feature;
import qq.visuals.QQ;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void qq$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Float> cir) {
        if (changing && Feature.ZOOM.on && QQ.zoom.isPressed()) cir.setReturnValue(cir.getReturnValueF() / Feature.ZOOM.get(0));
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void qq$hurt(MatrixStack matrices, float delta, CallbackInfo ci) {
        if (Feature.NO_HURTCAM.on) ci.cancel();
    }
}
