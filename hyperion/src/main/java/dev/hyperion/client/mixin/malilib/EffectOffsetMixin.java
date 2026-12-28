package dev.hyperion.client.mixin.malilib;

import dev.hyperion.client.HyperionClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shared by MiniHUD and Litematica, whose top right text moves down for the effect icons. */
@Pseudo
@Mixin(targets="fi.dy.masa.malilib.render.RenderUtils",remap=false)
abstract class EffectOffsetMixin {
    @Inject(method="getHudOffsetForPotions",at=@At("HEAD"),cancellable=true)
    private static void hyperion$offset(CallbackInfoReturnable<Integer> callback){
        if(HyperionClient.noEffectIcons())callback.setReturnValue(0);
    }
}
