package dev.hyperion.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class GuiDraw {
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int tw,int th,int tint){
        g.blit(RenderType::guiTextured,id,x,y,u,v,w,h,tw,th,tint);
    }
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int sw,int sh,int tw,int th){
        g.blit(RenderType::guiTextured,id,x,y,u,v,w,h,sw,sh,tw,th);
    }
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int sw,int sh,int tw,int th,int tint){
        g.blit(RenderType::guiTextured,id,x,y,u,v,w,h,sw,sh,tw,th,tint);
    }
    private GuiDraw(){}
}
