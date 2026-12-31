package dev.hyperion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

class ClientTexture extends DynamicTexture {
    private boolean smooth;
    ClientTexture(String name,int width,int height,boolean clear){super(width,height,clear);}
    void linear(){smooth=true;setFilter(true,false);}
    @Override public void upload(){
        super.upload();
        if(smooth)setFilter(true,false);
    }
    void uploadRegion(int x,int y,int w,int h){
        bind();
        getPixels().upload(0,x,y,x,y,w,h,smooth,true,false,false);
    }
    static int abgr(int color){
        return (color&0xff00ff00)|((color>>16)&255)|((color&255)<<16);
    }
    void register(ResourceLocation id){Minecraft.getInstance().getTextureManager().register(id,this);}
    static void release(ResourceLocation id){Minecraft.getInstance().getTextureManager().release(id);}
    static void shutdown(){}
}
