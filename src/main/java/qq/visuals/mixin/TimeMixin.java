package qq.visuals.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qq.visuals.Feature;

@Mixin(ClientWorld.Properties.class)
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void qq$time(CallbackInfoReturnable<Long> cir) {
        if (Feature.TIME.on) cir.setReturnValue(new long[]{12800L, 18000L, 6000L, 23200L}[(int) Feature.TIME.get(0)]);
    }
}
