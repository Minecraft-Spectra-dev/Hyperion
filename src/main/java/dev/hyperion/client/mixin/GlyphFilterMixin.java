//#if MC>=1_21_11
package dev.hyperion.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
//#else
//$$ import com.mojang.blaze3d.textures.FilterMode;
//$$ import com.mojang.blaze3d.textures.GpuSampler;
//#endif
import dev.hyperion.client.GameText;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.GlyphRenderState;
//#else
//$$ import net.minecraft.client.gui.render.state.GlyphRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GlyphRenderState.class)
abstract class GlyphFilterMixin {
    //#if MC>=26_03_00
    @ModifyArg(method="textureSetup",index=1,at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/render/TextureSetup;singleTextureWithLightmap(Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;)Lnet/minecraft/client/gui/render/TextureSetup;"))
    //#else
    //$$ @ModifyArg(method="textureSetup",index=1,at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/render/TextureSetup;singleTextureWithLightmap(Lcom/mojang/blaze3d/textures/GpuTextureView;Lcom/mojang/blaze3d/textures/GpuSampler;)Lnet/minecraft/client/gui/render/TextureSetup;"))
    //#endif
    private GpuSampler hyperion$filter(GpuSampler vanilla){
        var view=((GlyphRenderState)(Object)this).renderable().textureView();
        return GameText.owns(view)?GameText.sampler(view):vanilla;
    }
}
//#endif
