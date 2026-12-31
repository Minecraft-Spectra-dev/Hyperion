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
    //#if MC>=26_01_00
    @WrapMethod(method="renderFrame")
    //#else
    //$$ @WrapMethod(method="runTick")
    //#endif
    private void hyperion$frame(boolean advance,Operation<Void> original){
        ShotPrivacy.frame((Minecraft)(Object)this,()->original.call(advance));
    }
    //#if MC>=26_03_00
    @WrapOperation(method="renderFrame",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/GameRenderer;render()V"))
    private void hyperion$capture(GameRenderer renderer,Operation<Void> original){
    //#elseif MC>=26_01_00
    //$$ @WrapOperation(method="renderFrame",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    //$$ private void hyperion$capture(GameRenderer renderer,net.minecraft.client.DeltaTracker delta,boolean advance,Operation<Void> original){
    //#elseif MC>=1_21_00
    //$$ @WrapOperation(method="runTick",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    //$$ private void hyperion$capture(GameRenderer renderer,net.minecraft.client.DeltaTracker delta,boolean advance,Operation<Void> original){
    //#else
    //$$ @WrapOperation(method="runTick",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/GameRenderer;render(FJZ)V"))
    //$$ private void hyperion$capture(GameRenderer renderer,float delta,long time,boolean advance,Operation<Void> original){
    //#endif
        var mc=(Minecraft)(Object)this;
        //#if MC>=26_03_00
        ShotPrivacy.extracted(mc);
        original.call(renderer);
        GameText.rendered();
        //#elseif MC>=1_21_06
        //$$ ShotPrivacy.extracted(mc);
        //$$ original.call(renderer,delta,advance);
        //$$ GameText.rendered();
        //#elseif MC>=1_21_00

        //$$ original.call(renderer,delta,advance);
        //$$ ShotPrivacy.extracted(mc);GameText.rendered();
        //#else

        //$$ original.call(renderer,delta,time,advance);
        //$$ ShotPrivacy.extracted(mc);GameText.rendered();
        //#endif
        ShotPrivacy.rendered(mc);
    }
}
