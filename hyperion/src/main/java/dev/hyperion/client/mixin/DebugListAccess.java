package dev.hyperion.client.mixin;

import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DebugScreenEntryList.class)
public interface DebugListAccess {
    @Accessor("isOverlayVisible") void hyperion$visible(boolean visible);
}
