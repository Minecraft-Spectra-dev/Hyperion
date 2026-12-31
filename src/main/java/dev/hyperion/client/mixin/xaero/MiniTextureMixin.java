//#if MC>=1_21_06
package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.MapFrame;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.GpuTextureView;
//#else
//$$ import com.mojang.blaze3d.textures.GpuTextureView;
//#endif
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
//#else
//$$ import net.minecraft.client.gui.render.state.GuiRenderState;
//$$ import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PictureInPictureRenderer.class)
abstract class MiniTextureMixin {
    @Shadow private GpuTextureView textureView;
    @Inject(method="blitTexture",at=@At("HEAD"),cancellable=true)
    private void hyperion$crop(PictureInPictureRenderState state,GuiRenderState gui,CallbackInfo ci){
        if(MapFrame.composite(state,gui,textureView))ci.cancel();
    }
}
//#endif
