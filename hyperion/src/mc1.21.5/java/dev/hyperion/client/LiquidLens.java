package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import dev.hyperion.client.mixin.Buffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;

final class LiquidLens implements AutoCloseable {
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("hyperion","glass/lens");
    private static final class Surface extends AbstractTexture {
        Surface(int w,int h){
            texture=RenderSystem.getDevice().createTexture("Hyperion lens",TextureFormat.RGBA8,w,h,1);
            setFilter(true,false);
        }
    }
    private Surface surface;
    private boolean unavailable;
    @Override public void close(){
        if(surface!=null){
            Minecraft.getInstance().getTextureManager().release(ID);
            surface=null;
        }
    }
    void submit(Minecraft mc,Canvas c,float strength,int dim){
        if(unavailable||strength<.005f||dim>=100||!RenderSystem.isOnRenderThread())return;
        var src=mc.getMainRenderTarget();
        int w=src.width,h=src.height;
        if(w<=0||h<=0)return;
        c.g.flush();
        try{
            if(surface==null||surface.getTexture().getWidth(0)!=w||surface.getTexture().getHeight(0)!=h){
                close();
                surface=new Surface(w,h);
                mc.getTextureManager().register(ID,surface);
            }
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                src.getColorTexture(),surface.getTexture(),0,0,0,0,0,w,h);
            float px=(float)mc.getWindow().getGuiScale();
            var rim=new GlassRim(LegacyPose.of(c.g).projected(),px/w,px/h,strength,Math.round(255*(1-dim*.01f)));
            rim.draw(((Buffers)(Object)c.g).hyperion$buffers().getBuffer(RenderType.guiTextured(ID)));
            c.g.flush();
        }catch(RuntimeException|LinkageError e){unavailable=true;HyperionClient.report(e);}
    }
}
