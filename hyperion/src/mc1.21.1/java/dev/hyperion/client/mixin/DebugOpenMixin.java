package dev.hyperion.client.mixin;

import dev.hyperion.client.HyperionClient;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every way of opening the debug screen ends here. Other F3 combinations do not pass through it.
 *  Applied early, because other mods replace this method from the same place. */
@Mixin(value=DebugScreenOverlay.class,priority=500)
abstract class DebugOpenMixin {
    @Inject(method="toggleOverlay",at=@At("HEAD"),cancellable=true)
    private void hyperion$privacy(CallbackInfo ci){
        if(!((DebugScreenOverlay)(Object)this).showDebugScreen()&&HyperionClient.refuseDebug())ci.cancel();
    }
}
