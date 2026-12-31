//#if MC>=1_21_09
package dev.hyperion.client;

import com.mojang.blaze3d.platform.NativeImage;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.GpuTextureView;
//#else
//$$ import com.mojang.blaze3d.textures.GpuTextureView;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.GlyphRenderTypes;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif

final class GlyphPage extends FontTexture {
    //#if MC>=1_21_11
    final Identifier id;
    //#else
    //$$ final ResourceLocation id;
    //#endif
    final GpuTextureView view;
    //#if MC>=26_04_00
    GlyphPage(Identifier id){
        super(Minecraft.getInstance().getTextureManager(),id,GlyphRenderTypes.createForColorTexture(id),true);
    //#elseif MC>=1_21_11
    //$$ GlyphPage(Identifier id){
        //$$ super(id::toString,GlyphRenderTypes.createForColorTexture(id),true);
    //#else
    //$$ GlyphPage(ResourceLocation id){
        //$$ super(id::toString,GlyphRenderTypes.createForColorTexture(id),true);
    //#endif
        this.id=id;
        var manager=Minecraft.getInstance().getTextureManager();
        //#if MC>=26_04_00
        view=manager.getTexture(id).textureView();
        var target=view.texture();
        //#elseif MC>=26_03_00
        //$$ sampler=com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getClampToEdge(
            //$$ com.mojang.renderpearl.api.textures.FilterMode.LINEAR);
        //$$ manager.register(id,this);
        //$$ view=getTextureView();
        //$$ var target=getTexture();
        //#elseif MC>=1_21_11
        //$$ sampler=com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getClampToEdge(
            //$$ com.mojang.blaze3d.textures.FilterMode.LINEAR);
        //$$ manager.register(id,this);
        //$$ view=getTextureView();
        //$$ var target=getTexture();
        //#else
        //$$ setFilter(true,false);
        //$$ manager.register(id,this);
        //$$ view=getTextureView();
        //$$ var target=getTexture();
        //#endif
        // Keep the gaps between bilinearly sampled glyphs transparent white.
        try(var clear=new NativeImage(target.getWidth(0),target.getHeight(0),true)){
            clear.fillRect(0,0,clear.getWidth(),clear.getHeight(),0x00ffffff);
            ClientTexture.write(target,clear,0,0);
        }
    }
    //#if MC>=26_04_00
    void release(){close();}
    //#else
    //$$ void release(){Minecraft.getInstance().getTextureManager().release(id);}
    //#endif
}
//#endif
