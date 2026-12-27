package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleMusic;
import net.minecraft.sounds.Music;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Title music has its own setting, independent of the general music frequency. */
@Mixin(targets="net.minecraft.client.sounds.MusicManager$MusicFrequency")
abstract class TitlePauseMixin {
    @Inject(method="getNextSongDelay",at=@At("HEAD"),cancellable=true)
    private void hyperion$pause(Music music,RandomSource random,CallbackInfoReturnable<Integer> ci){
        if(TitleMusic.is(music))ci.setReturnValue(TitleMusic.pause(music,random));
    }
}
