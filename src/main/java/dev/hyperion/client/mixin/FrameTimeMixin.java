package dev.hyperion.client.mixin;

import dev.hyperion.client.FrameStats;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game reports every frame here, whether or not the debug screen is open. */
//#if MC>=1_20_02
@Mixin(DebugScreenOverlay.class)
//#else
//$$ @Mixin(net.minecraft.util.FrameTimer.class)
//#endif
abstract class FrameTimeMixin {
    @Inject(method="logFrameDuration",at=@At("HEAD"))
    //#if MC>=1_20_02
    private void hyperion$frame(long nanos,CallbackInfo ci){FrameStats.frame(nanos);}
    //#else
    //$$ private void hyperion$frame(long nanos,CallbackInfo ci){if((Object)this==net.minecraft.client.Minecraft.getInstance().getFrameTimer())FrameStats.frame(nanos);}
    //#endif
}
