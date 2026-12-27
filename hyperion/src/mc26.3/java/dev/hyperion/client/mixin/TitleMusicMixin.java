package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleMusic;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSoundInstance.class)
abstract class TitleMusicMixin {
    @Shadow protected Sound sound;
    @Shadow @Final protected Identifier identifier;
    @Shadow @Final protected SoundSource source;
    @Shadow @Final protected RandomSource random;

    @Inject(method="getOrResolve",at=@At("RETURN"))
    private void hyperion$title(SoundManager manager,CallbackInfoReturnable<WeighedSoundEvents> ci){
        if(source==SoundSource.MUSIC)sound=TitleMusic.choose(identifier,sound,random);
    }
}
