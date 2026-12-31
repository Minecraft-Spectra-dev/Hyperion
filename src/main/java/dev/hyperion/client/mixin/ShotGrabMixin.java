package dev.hyperion.client.mixin;

//#if MC<26_02_00
//$$ import com.mojang.blaze3d.pipeline.RenderTarget;
//#endif
import dev.hyperion.client.ShotPrivacy;
//#if MC<26_02_00
//$$ import java.io.File;
//$$ import java.util.function.Consumer;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
//#if MC<26_02_00
//$$ import net.minecraft.network.chat.Component;
//#endif
import org.spongepowered.asm.mixin.Mixin;
//#if MC>=26_02_00
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//#else
//$$ import org.spongepowered.asm.mixin.injection.*;
//#endif
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
abstract class ShotGrabMixin {
    //#if MC>=26_02_00
    @Inject(method="grab(Lnet/minecraft/client/Minecraft;Z)V",at=@At("HEAD"),cancellable=true)
    private static void hyperion$defer(Minecraft mc,boolean panorama,CallbackInfo ci){
        if(ShotPrivacy.defer(mc,()->Screenshot.grab(mc,panorama)))ci.cancel();
    //#else
    //$$ @Inject(method="grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V",at=@At("HEAD"),cancellable=true)
    //$$ private static void hyperion$defer(File dir,RenderTarget target,Consumer<Component> result,CallbackInfo ci){
        //$$ var mc=Minecraft.getInstance();
        //$$ if(target==mc.getMainRenderTarget()&&ShotPrivacy.defer(mc,()->Screenshot.grab(dir,mc.getMainRenderTarget(),result)))ci.cancel();
    //#endif
    }
}
