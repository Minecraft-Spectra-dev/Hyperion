package dev.hyperion.client.mixin;

import dev.hyperion.client.GameAssist;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class AssistOptionsMixin {
    @Inject(method="bobView",at=@At("HEAD"),cancellable=true)
    private void hyperion$walk(CallbackInfo ci){if(GameAssist.enabled("no_view_bob"))ci.cancel();}
    @Inject(method="bobHurt",at=@At("HEAD"),cancellable=true)
    private void hyperion$tilt(CallbackInfo ci){if(GameAssist.enabled("no_damage_tilt"))ci.cancel();}
}
