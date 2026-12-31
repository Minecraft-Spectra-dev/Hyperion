package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.hyperion.client.GameText;
import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class ShotFrameMixin {
    @WrapMethod(method="renderFrame")
    private void hyperion$frame(boolean advance,Operation<Void> original){
        ShotPrivacy.frame((Minecraft)(Object)this,()->original.call(advance));
    }
    @WrapOperation(method="renderFrame",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private void hyperion$capture(GameRenderer renderer,net.minecraft.client.DeltaTracker delta,boolean advance,Operation<Void> original){
        var mc=(Minecraft)(Object)this;
        ShotPrivacy.extracted(mc);
        original.call(renderer,delta,advance);
        GameText.rendered();
        ShotPrivacy.rendered(mc);
    }
}
