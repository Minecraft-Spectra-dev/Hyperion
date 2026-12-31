//#if MC>=1_21_06
package dev.hyperion.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphics.class)
public interface GraphicsAccess {
    @Accessor("guiRenderState") GuiRenderState hyperion$gui();
}
//#endif
