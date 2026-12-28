package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleMusic;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.concurrent.CompletableFuture;

/** Added tracks are plain files, not resources. */
@Mixin(SoundBufferLibrary.class)
abstract class TitleStreamMixin {
    @Inject(method="getStream",at=@At("HEAD"),cancellable=true)
    private void hyperion$file(Identifier path,boolean loop,CallbackInfoReturnable<CompletableFuture<AudioStream>> ci){
        var stream=TitleMusic.open(path,loop);
        if(stream!=null)ci.setReturnValue(stream);
    }
}
