package dev.hyperion.client;

import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class GuiDraw {
    private static final java.util.Map<ResourceLocation,RenderType> layers=new java.util.WeakHashMap<>();
    private static RenderType layer(ResourceLocation id){
        // The stock text shader discards faint pixels, including the edges of translucent shadows.
        ResourceLocation key=ResourceLocation.fromNamespaceAndPath(id.getNamespace(),id.getPath());
        return new RenderType("hyperion_ui",DefaultVertexFormat.POSITION_TEX_COLOR,VertexFormat.Mode.QUADS,
                65536,false,false,()->{
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,key);
            if(key.getPath().startsWith("textures/"))Minecraft.getInstance().getTextureManager().getTexture(key).setFilter(true,false);
        },RenderSystem::disableBlend){};
    }
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int tw,int th,int tint){
        blit(g,id,x,y,u,v,w,h,w,h,tw,th,tint);
    }
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int sw,int sh,int tw,int th){
        blit(g,id,x,y,u,v,w,h,sw,sh,tw,th,-1);
    }
    static void blit(GuiGraphics g,ResourceLocation id,int x,int y,float u,float v,int w,int h,int sw,int sh,int tw,int th,int tint){
        var buffer=g.bufferSource().getBuffer(layers.computeIfAbsent(id,GuiDraw::layer));
        var pose=g.pose().last().pose();
        float u1=(u+sw)/tw,v1=(v+sh)/th;
        u/=tw;v/=th;
        buffer.addVertex(pose,x,y,0).setUv(u,v).setColor(tint);
        buffer.addVertex(pose,x,y+h,0).setUv(u,v1).setColor(tint);
        buffer.addVertex(pose,x+w,y+h,0).setUv(u1,v1).setColor(tint);
        buffer.addVertex(pose,x+w,y,0).setUv(u1,v).setColor(tint);
    }
    private GuiDraw(){}
}
