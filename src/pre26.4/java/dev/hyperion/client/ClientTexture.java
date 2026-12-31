package dev.hyperion.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.GpuTexture;
//#else
//$$ import com.mojang.blaze3d.textures.GpuTexture;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif

class ClientTexture extends DynamicTexture {
    ClientTexture(String name,int width,int height,boolean clear){super(name,width,height,clear);}
    //#if MC>=1_21_11
    void register(Identifier id){Minecraft.getInstance().getTextureManager().register(id,this);}
    static void release(Identifier id){Minecraft.getInstance().getTextureManager().release(id);}
    //#else
    //$$ void register(ResourceLocation id){Minecraft.getInstance().getTextureManager().register(id,this);}
    //$$ static void release(ResourceLocation id){Minecraft.getInstance().getTextureManager().release(id);}
    //#endif
    static void write(GpuTexture target,NativeImage image,int x,int y){
        //#if MC>=26_02_00
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(target,image,0,0,x,y);
        //#else
        //$$ RenderSystem.getDevice().createCommandEncoder().writeToTexture(target,image,0,0,x,y,image.getWidth(),image.getHeight(),0,0);
        //#endif
    }
    static void shutdown(){} // The texture manager closes textures it owns.
}
