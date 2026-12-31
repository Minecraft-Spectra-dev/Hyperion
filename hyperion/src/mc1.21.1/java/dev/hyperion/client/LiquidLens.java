package dev.hyperion.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import static org.lwjgl.opengl.GL11.*;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3x2f;
import static dev.hyperion.client.PanelScreen.*;

/** A short curved optical profile mapped onto the live colour buffer. */
final class LiquidLens implements AutoCloseable {
    private TextureTarget surface;
    private boolean unavailable;
    @Override public void close(){
        if(surface!=null){
            surface.destroyBuffers();
            surface=null;
        }
    }
    private void disable(Throwable e){
        unavailable=true;
        HyperionClient.report(e);
    }
    void submit(Minecraft mc,Canvas c,float strength,int dim){
        if(unavailable||strength<.005f||dim>=100||!RenderSystem.isOnRenderThread())return;
        RenderTarget src=mc.getMainRenderTarget();
        int w=src.width,h=src.height;
        if(w<=0||h<=0)return;
        c.g.flush();
        int bound=RenderSystem.getShaderTexture(0);
        boolean blending=glIsEnabled(GL_BLEND);
        try{
            if(surface==null||surface.width!=w||surface.height!=h){
                close();
                surface=new TextureTarget(w,h,false,Minecraft.ON_OSX);
                surface.setFilterMode(GL_LINEAR);
            }
            src.bindWrite(false);
            RenderSystem.bindTexture(surface.getColorTextureId());
            glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,0,0,w,h);
            var pose=LegacyPose.of(c.g).projected();
            float px=(float)mc.getWindow().getGuiScale();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,surface.getColorTextureId());
            var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            new GlassRim(pose,px/w,px/h,strength,Math.round(255*(1-dim*.01f))).draw(out);
            BufferUploader.drawWithShader(out.buildOrThrow());
        }catch(RuntimeException|LinkageError e){disable(e);}
        finally{
            src.bindWrite(false);
            RenderSystem.setShaderTexture(0,bound);
            if(!blending)RenderSystem.disableBlend();
        }
    }
}
