package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.hyperion.client.TitleMusic;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSoundInstance.class)
abstract class TitleMusicMixin {
    @Shadow protected Sound sound;
    @Shadow protected WeighedSoundEvents soundEvent;
    @Shadow @Final protected Identifier identifier;
    @Shadow @Final protected SoundSource source;
    @Shadow @Final protected RandomSource random;

    /** The result tells whether there is anything to play. The fields are only set if there is. */
    @ModifyReturnValue(method="resolveAndSelectSound",at=@At("RETURN"))
    private boolean hyperion$title(boolean drawn,SoundManager manager){
        if(source!=SoundSource.MUSIC)return drawn;
        var chosen=TitleMusic.choose(identifier,drawn?sound:null,random);
        if(chosen==null)return false;
        if(!drawn&&(soundEvent=manager.getSoundEvent(identifier))==null)return false;
        sound=chosen;
        return true;
    }
}
