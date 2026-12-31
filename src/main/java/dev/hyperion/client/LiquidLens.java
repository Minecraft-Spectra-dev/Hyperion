package dev.hyperion.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
//#else
//$$ import com.mojang.blaze3d.textures.FilterMode;
//$$ import com.mojang.blaze3d.textures.GpuTexture;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;
import static dev.hyperion.client.PanelScreen.*;

/** A short curved optical profile mapped onto the live colour buffer. */
final class LiquidLens implements AutoCloseable {
    private TextureTarget surface;
    private boolean unavailable;
    private static final int STEPS=24, N=4*(STEPS+1);
    private static final float R=22;
    private static final float[] nx=new float[N],ny=new float[N];
    private static final float[] inset={1.15f,2.25f,3,5,8,12,17,21};
    private static final float[] shift={29,26,20,13,7,3.2f,1,0};
    private static final float[] weight={0,.8f,.98f,.92f,.73f,.45f,.18f,0};
    static {
        for(int i=0;i<N;i++){
            double a=(i/(STEPS+1)-1+i%(STEPS+1)/(double)STEPS)*Math.PI/2;
            nx[i]=(float)Math.cos(a);
            ny[i]=(float)Math.sin(a);
        }
    }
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
        var renderer=mc.gameRenderer;
        //#if MC>=26_02_00
        RenderTarget src=renderer.mainRenderTarget();
        //#else
        //$$ RenderTarget src=mc.getMainRenderTarget();
        //#endif
        var color=src.getColorTexture();
        if(color==null||color.isClosed()||(color.usage()&GpuTexture.USAGE_COPY_SRC)==0)return;
        int w=src.width,h=src.height;
        if(w<=0||h<=0)return;
        try{
            if(surface==null||surface.width!=w||surface.height!=h||surface.getColorTexture().getFormat()!=color.getFormat()){
                close();
                //#if MC>=26_03_00
                surface=new TextureTarget("Hyperion refraction",w,h,color.getFormat(),null);
                //#elseif MC>=26_02_00
                //$$ surface=new TextureTarget("Hyperion refraction",w,h,false,color.getFormat());
                //#else
                //$$ surface=new TextureTarget("Hyperion refraction",w,h,false);
                //#endif
            }
            //#if MC>=1_21_11
            var sample=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            var texture=TextureSetup.singleTexture(surface.getColorTextureView(),sample);
            //#else
            //$$ surface.getColorTexture().setTextureFilter(FilterMode.LINEAR,false);
            //$$ var texture=TextureSetup.singleTexture(surface.getColorTextureView());
            //#endif
            var pose=new Matrix3x2f(c.g.pose());
            var bounds=new ScreenRectangle(0,0,W,H).transformMaxBounds(pose);
            var win=mc.getWindow();
            float px=win.getGuiScale();
            //#if MC>=26_02_00
            renderer.gameRenderState().guiRenderState.addGuiElement(
            //#elseif MC>=26_01_00
            //$$ renderer.getGameRenderState().guiRenderState.addGuiElement(
            //#else
            //$$ ((dev.hyperion.client.mixin.GraphicsAccess)(Object)c.g).hyperion$gui().submitGuiElement(
            //#endif
                new Rim(this,src,surface,texture,pose,bounds,px/w,px/h,strength,Math.round(255*(1-dim*.01f))));
        }catch(RuntimeException|LinkageError e){disable(e);}
    }

    private record Rim(LiquidLens owner,RenderTarget source,TextureTarget target,TextureSetup textureSetup,
                       Matrix3x2f pose,ScreenRectangle bounds,float ux,float vy,float strength,int tint)
            implements GuiDraw.Image {

        @Override public ScreenRectangle scissorArea(){return null;}
        //#if MC>=1_21_09
        @Override public void buildVertices(VertexConsumer out){
        //#else
        //$$ @Override public void buildVertices(VertexConsumer out,float depth){
        //#endif
            // At mesh preparation the panorama/level is complete and the GUI hasn't been drawn.
            if(source.width!=target.width||source.height!=target.height||owner.surface!=target)return;
            try{
                //#if MC>=26_03_00
                target.copyColorFrom(source);
                //#else
                //$$ RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source.getColorTexture(),target.getColorTexture(),0,0,0,0,0,source.width,source.height);
                //#endif
            }catch(RuntimeException|LinkageError ex){
                owner.disable(ex);return;
            }
            for(int k=0;k<inset.length-1;k++){
                for(int i=0;i<N;i++){
                    int j=(i+1)%N;
                    //#if MC>=1_21_09
                    vertex(out,i,k);vertex(out,i,k+1);
                    vertex(out,j,k+1);vertex(out,j,k);
                    //#else
                    //$$ vertex(out,depth,i,k);vertex(out,depth,i,k+1);
                    //$$ vertex(out,depth,j,k+1);vertex(out,depth,j,k);
                    //#endif
                }
            }
        }
        //#if MC>=1_21_09
        private void vertex(VertexConsumer out,int i,int k){
        //#else
        //$$ private void vertex(VertexConsumer out,float depth,int i,int k){
        //#endif
            int corner=i/(STEPS+1);
            float x=(corner<2?W-R:R)+nx[i]*(R-inset[k]);
            float y=(corner==0||corner==3?R:H-R)+ny[i]*(R-inset[k]);
            float u=(pose.m20()+pose.m00()*(x-nx[i]*shift[k]))*ux;
            float v=(pose.m21()+pose.m11()*(y-ny[i]*shift[k]))*vy;
            //#if MC>=1_21_09
            out.addVertexWith2DPose(pose,x,y).setUv(u,1-v).setColor(tint,tint,tint,Math.round(255*strength*weight[k]));
            //#else
            //$$ out.addVertexWith2DPose(pose,x,y,depth).setUv(u,1-v).setColor(tint,tint,tint,Math.round(255*strength*weight[k]));
            //#endif
        }
    }
}
