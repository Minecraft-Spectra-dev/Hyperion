package dev.hyperion.client.mixin;

import dev.hyperion.client.FrameStats;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game reports every frame here, whether or not the debug screen is open. */
@Mixin(DebugScreenOverlay.class)
abstract class FrameTimeMixin {
    @Inject(method="logFrameDuration",at=@At("HEAD"))
    private void hyperion$frame(long nanos,CallbackInfo ci){FrameStats.frame(nanos);}
}
