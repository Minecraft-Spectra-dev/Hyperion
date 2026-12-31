package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.hyperion.client.TitleMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MusicManager.class)
abstract class MusicDelayMixin {
    @WrapOperation(method="tick",at=@At(value="INVOKE",ordinal=1,
        target="Lnet/minecraft/util/Mth;nextInt(Lnet/minecraft/util/RandomSource;II)I"))
    private int hyperion$pause(RandomSource random,int min,int max,Operation<Integer> original){
        //#if MC>=1_21_04
        var music=Minecraft.getInstance().getSituationalMusic().music();
        //#else
        //$$ var music=Minecraft.getInstance().getSituationalMusic();
        //#endif
        return TitleMusic.is(music)?TitleMusic.pause(music,random):original.call(random,min,max);
    }
}
