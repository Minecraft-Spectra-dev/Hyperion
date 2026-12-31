package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleMusic;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.concurrent.CompletableFuture;

/** Added tracks are plain files, not resources. */
@Mixin(SoundBufferLibrary.class)
abstract class TitleStreamMixin {
    @Inject(method="getStream",at=@At("HEAD"),cancellable=true)
    //#if MC>=1_21_11
    private void hyperion$file(Identifier path,boolean loop,CallbackInfoReturnable<CompletableFuture<AudioStream>> ci){
    //#else
    //$$ private void hyperion$file(ResourceLocation path,boolean loop,CallbackInfoReturnable<CompletableFuture<AudioStream>> ci){
    //#endif
        var stream=TitleMusic.open(path,loop);
        if(stream!=null)ci.setReturnValue(stream);
    }
}
