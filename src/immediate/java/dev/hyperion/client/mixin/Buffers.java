//#if MC>=1_21_02
package dev.hyperion.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphics.class)
public interface Buffers {
    @Accessor("bufferSource") BufferSource hyperion$buffers();
}
//#endif
