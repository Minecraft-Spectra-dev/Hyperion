package dev.hyperion.client.mixin;

//#if MC>=26_04_00
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//#endif
import dev.hyperion.client.TitleMusic;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.sounds.*;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
//#if MC<26_04_00
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

@Mixin(AbstractSoundInstance.class)
abstract class TitleMusicMixin {
    @Shadow protected Sound sound;
    //#if MC>=26_04_00
    @Shadow protected WeighedSoundEvents soundEvent;
    @Shadow @Final protected Identifier identifier;
    //#elseif MC>=1_21_11
    //$$ @Shadow @Final protected Identifier identifier;
    //#else
    //$$ @Shadow @Final protected ResourceLocation location;
    //#endif
    @Shadow @Final protected SoundSource source;
    @Shadow @Final protected RandomSource random;

    //#if MC>=26_04_00
    /** The result tells whether there is anything to play. The fields are only set if there is. */
    @ModifyReturnValue(method="resolveAndSelectSound",at=@At("RETURN"))
    private boolean hyperion$title(boolean drawn,SoundManager manager){
        if(source!=SoundSource.MUSIC)return drawn;
        var chosen=TitleMusic.choose(identifier,drawn?sound:null,random);
        if(chosen==null)return false;
        if(!drawn&&(soundEvent=manager.getSoundEvent(identifier))==null)return false;
        sound=chosen;
        return true;
    //#elseif MC>=26_03_00
    //$$ @Inject(method="getOrResolve",at=@At("RETURN"))
    //$$ private void hyperion$title(SoundManager manager,CallbackInfoReturnable<WeighedSoundEvents> ci){
        //$$ if(source==SoundSource.MUSIC)sound=TitleMusic.choose(identifier,sound,random);
    //#elseif MC>=1_21_11
    //$$ @Inject(method="resolve",at=@At("RETURN"))
    //$$ private void hyperion$title(SoundManager manager,CallbackInfoReturnable<WeighedSoundEvents> ci){
        //$$ if(source==SoundSource.MUSIC)sound=TitleMusic.choose(identifier,sound,random);
    //#else
    //$$ @Inject(method="resolve",at=@At("RETURN"))
    //$$ private void hyperion$title(SoundManager manager,CallbackInfoReturnable<WeighedSoundEvents> ci){
        //$$ if(source==SoundSource.MUSIC)sound=TitleMusic.choose(location,sound,random);
    //#endif
    }
}
