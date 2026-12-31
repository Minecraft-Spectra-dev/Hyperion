package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Some mods, such as Raise Sound Limit Simplified, start music on the sound thread while the game keeps
 * ticking. A tick in between finds music that is not active yet, takes it for finished and forgets it.
 * Nothing can stop that music any more, and the next track then plays on top of it.
 */
@Mixin(MusicManager.class)
abstract class MusicStartMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private SoundInstance currentMusic;
    /** Until when music counts as starting, or 0. The limit only matters if the start never returns. */
    @Unique private volatile long hyperion$starting;

    @WrapOperation(method="startPlaying",require=0,at=@At(value="INVOKE",
    //#if MC<1_21_06 || MC>=1_21_11
        target="Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;forMusic(Lnet/minecraft/sounds/SoundEvent;)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"))
    private SimpleSoundInstance hyperion$begin(SoundEvent event,Operation<SimpleSoundInstance> original){
    //#else
        //$$ target="Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;forMusic(Lnet/minecraft/sounds/SoundEvent;F)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"))
    //$$ private SimpleSoundInstance hyperion$begin(SoundEvent event,float volume,Operation<SimpleSoundInstance> original){
    //#endif
        hyperion$starting=System.nanoTime()+5_000_000_000L|1; // before the game can see any change
        // The tick that asked for this may have looked just before another start finished.
        var previous=currentMusic;
        if(previous!=null)minecraft.getSoundManager().stop(previous);
        //#if MC<1_21_06 || MC>=1_21_11
        return original.call(event);
        //#else
        //$$ return original.call(event,volume);
        //#endif
    }
    // Not right after play(): since 26.4 the new music is only stored once that has returned.
    @Inject(method="startPlaying",require=0,at=@At(value="FIELD",opcode=Opcodes.PUTFIELD,shift=At.Shift.AFTER,
        target="Lnet/minecraft/client/sounds/MusicManager;nextSongDelay:I"))
    private void hyperion$started(CallbackInfo ci){hyperion$starting=0;}
    @WrapOperation(method="tick",require=0,at=@At(value="INVOKE",
        target="Lnet/minecraft/client/sounds/SoundManager;isActive(Lnet/minecraft/client/resources/sounds/SoundInstance;)Z"))
    private boolean hyperion$active(SoundManager manager,SoundInstance music,Operation<Boolean> original){
        // Look again afterwards, in case a start began or replaced the music in the meantime.
        return hyperion$isStarting()||original.call(manager,music)||hyperion$isStarting()||music!=currentMusic;
    }
    @Unique private boolean hyperion$isStarting(){
        long until=hyperion$starting;
        return until!=0&&System.nanoTime()-until<0;
    }
}
