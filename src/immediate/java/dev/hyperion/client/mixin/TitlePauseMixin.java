package dev.hyperion.client.mixin;

import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MusicManager.class)
public interface TitlePauseMixin {
    @Accessor("currentMusic") SoundInstance hyperion$music();
}
