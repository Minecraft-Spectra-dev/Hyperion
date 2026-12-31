package dev.hyperion.client.mixin;

import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
abstract class ShotGrabMixin {
    @Inject(method="grab(Lnet/minecraft/client/Minecraft;Z)V",at=@At("HEAD"),cancellable=true)
    private static void hyperion$defer(Minecraft mc,boolean panorama,CallbackInfo ci){
        if(ShotPrivacy.defer(mc,()->Screenshot.grab(mc,panorama)))ci.cancel();
    }
}
