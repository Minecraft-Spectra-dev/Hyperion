package dev.hyperion.client;

//#if MC>=1_21_05
import com.mojang.blaze3d.systems.RenderSystem;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

class ClientTexture extends DynamicTexture {
    //#if MC>=1_21_05
    ClientTexture(String name,int width,int height,boolean clear){super(name,width,height,clear);}
    void linear(){setFilter(true,false);}
    //#else
    //$$ private boolean smooth;
    //$$ ClientTexture(String name,int width,int height,boolean clear){super(width,height,clear);}
    //$$ void linear(){smooth=true;setFilter(true,false);}
    //$$ @Override public void upload(){
        //$$ super.upload();
        //$$ if(smooth)setFilter(true,false);
    //$$ }
    //#endif
    void uploadRegion(int x,int y,int w,int h){
        //#if MC>=1_21_05
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(getTexture(),getPixels(),0,x,y,w,h,x,y);
        //#elseif MC>=1_21_04
        //$$ bind();
        //$$ getPixels().upload(0,x,y,x,y,w,h,false);
        //#else
        //$$ bind();
        //$$ getPixels().upload(0,x,y,x,y,w,h,smooth,true,false,false);
        //#endif
    }
    //#if MC>=1_21_05
    static int abgr(int color){return (color&0xff00ff00)|((color>>16)&255)|((color&255)<<16);}
    //#else
    //$$ static int abgr(int color){
        //$$ return (color&0xff00ff00)|((color>>16)&255)|((color&255)<<16);
    //$$ }
    //#endif
    void register(ResourceLocation id){Minecraft.getInstance().getTextureManager().register(id,this);}
    static void release(ResourceLocation id){Minecraft.getInstance().getTextureManager().release(id);}
    static void shutdown(){}
}
