package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

class ClientTexture extends DynamicTexture {
    ClientTexture(String name,int width,int height,boolean clear){super(name,width,height,clear);}
    void linear(){setFilter(true,false);}
    void uploadRegion(int x,int y,int w,int h){
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(getTexture(),getPixels(),0,x,y,w,h,x,y);
    }
    static int abgr(int color){return (color&0xff00ff00)|((color>>16)&255)|((color&255)<<16);}
    void register(ResourceLocation id){Minecraft.getInstance().getTextureManager().register(id,this);}
    static void release(ResourceLocation id){Minecraft.getInstance().getTextureManager().release(id);}
    static void shutdown(){}
}
