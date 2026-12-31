package dev.hyperion.client.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.hyperion.client.ShotPrivacy;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
abstract class ShotGrabMixin {
    @Inject(method="grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V",at=@At("HEAD"),cancellable=true)
    private static void hyperion$defer(File dir,RenderTarget target,Consumer<Component> result,CallbackInfo ci){
        var mc=Minecraft.getInstance();
        if(target==mc.getMainRenderTarget()&&ShotPrivacy.defer(mc,()->Screenshot.grab(dir,mc.getMainRenderTarget(),result)))ci.cancel();
    }
}
