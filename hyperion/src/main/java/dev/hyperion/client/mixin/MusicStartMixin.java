package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Some mods, such as Raise Sound Limit Simplified, start music on the sound thread while the game keeps
 * ticking. A tick in between finds music that is not active yet, takes it for finished and forgets it.
 * Nothing can stop that music any more, and the next track then plays on top of it.
 */
@Mixin(MusicManager.class)
abstract class MusicStartMixin {
    /** Until when music counts as starting, or 0. The limit only matters if the start never returns. */
    @Unique private volatile long hyperion$starting;

    @WrapOperation(method="startPlaying",require=0,at=@At(value="INVOKE",
        target="Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;forMusic(Lnet/minecraft/sounds/SoundEvent;)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"))
    private SimpleSoundInstance hyperion$begin(SoundEvent event,Operation<SimpleSoundInstance> original){
        var music=original.call(event);
        hyperion$starting=System.nanoTime()+5_000_000_000L|1; // before the game can see the new music
        return music;
    }
    @WrapOperation(method="startPlaying",require=0,at=@At(value="INVOKE",
        target="Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;"))
    private SoundEngine.PlayResult hyperion$play(SoundManager manager,SoundInstance music,Operation<SoundEngine.PlayResult> original){
        try{return original.call(manager,music);}
        finally{hyperion$starting=0;}
    }
    @WrapOperation(method="tick",require=0,at=@At(value="INVOKE",
        target="Lnet/minecraft/client/sounds/SoundManager;isActive(Lnet/minecraft/client/resources/sounds/SoundInstance;)Z"))
    private boolean hyperion$active(SoundManager manager,SoundInstance music,Operation<Boolean> original){
        long until=hyperion$starting; // read first: once it is cleared, the music is already active
        return until!=0&&System.nanoTime()-until<0||original.call(manager,music);
    }
}
