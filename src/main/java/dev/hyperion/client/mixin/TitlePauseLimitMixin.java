//#if MC>=26_02_00
package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.hyperion.client.TitleMusic;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The game cuts any remaining pause to the maximum of the track, which is 30 seconds on the title screen. */
@Mixin(MusicManager.class)
abstract class TitlePauseLimitMixin {
    @WrapOperation(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/sounds/Music;maxDelay()I"))
    private int hyperion$limit(Music music,Operation<Integer> original){
        int limit=original.call(music);
        return TitleMusic.is(music)?TitleMusic.limit(limit):limit;
    }
}
//#endif
