package dev.hyperion.client;

import dev.hyperion.client.mixin.TitlePauseMixin;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.resources.ResourceLocation;

final class LegacyMusic {
    static boolean playing(MusicManager manager,ResourceLocation id){
        var current=((TitlePauseMixin)(Object)manager).hyperion$music();
        return current!=null&&current.getSound()!=null&&id.equals(current.getSound().getLocation());
    }
    private LegacyMusic(){}
}
