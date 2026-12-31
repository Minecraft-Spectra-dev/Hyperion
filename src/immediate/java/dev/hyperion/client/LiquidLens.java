package dev.hyperion.client;

//#if MC<1_21_05
//$$ import com.mojang.blaze3d.pipeline.RenderTarget;
//$$ import com.mojang.blaze3d.pipeline.TextureTarget;
//#endif
import com.mojang.blaze3d.systems.RenderSystem;
//#if MC>=1_21_05
import com.mojang.blaze3d.textures.TextureFormat;
import dev.hyperion.client.mixin.Buffers;
//#else
//$$ import com.mojang.blaze3d.vertex.*;
//$$ import net.minecraft.client.renderer.GameRenderer;
//$$ import static org.lwjgl.opengl.GL11.*;
//#endif
import net.minecraft.client.Minecraft;
//#if MC>=1_21_05
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
//#else
//$$ import org.joml.Matrix3x2f;
//$$ import static dev.hyperion.client.PanelScreen.*;
//#endif

//#if MC<1_21_05
//$$ /** A short curved optical profile mapped onto the live colour buffer. */
//#endif
final class LiquidLens implements AutoCloseable {
    //#if MC>=1_21_05
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("hyperion","glass/lens");
    private static final class Surface extends AbstractTexture {
        Surface(int w,int h){
            texture=RenderSystem.getDevice().createTexture("Hyperion lens",TextureFormat.RGBA8,w,h,1);
            setFilter(true,false);
        }
    }
    private Surface surface;
    //#else
    //$$ private TextureTarget surface;
    //#endif
    private boolean unavailable;
    @Override public void close(){
        if(surface!=null){
            //#if MC>=1_21_05
            Minecraft.getInstance().getTextureManager().release(ID);
            //#else
            //$$ surface.destroyBuffers();
            //#endif
            surface=null;
        }
    }
    //#if MC<1_21_05
    //$$ private void disable(Throwable e){
        //$$ unavailable=true;
        //$$ HyperionClient.report(e);
    //$$ }
    //#endif
    void submit(Minecraft mc,Canvas c,float strength,int dim){
        if(unavailable||strength<.005f||dim>=100||!RenderSystem.isOnRenderThread())return;
        //#if MC>=1_21_05
        var src=mc.getMainRenderTarget();
        //#else
        //$$ RenderTarget src=mc.getMainRenderTarget();
        //#endif
        int w=src.width,h=src.height;
        if(w<=0||h<=0)return;
        c.g.flush();
        //#if MC<1_21_05
        //$$ int bound=RenderSystem.getShaderTexture(0);
        //$$ boolean blending=glIsEnabled(GL_BLEND);
        //#endif
        try{
            //#if MC>=1_21_05
            if(surface==null||surface.getTexture().getWidth(0)!=w||surface.getTexture().getHeight(0)!=h){
            //#else
            //$$ if(surface==null||surface.width!=w||surface.height!=h){
            //#endif
                close();
                //#if MC>=1_21_05
                surface=new Surface(w,h);
                mc.getTextureManager().register(ID,surface);
                //#elseif MC>=1_21_02
                //$$ surface=new TextureTarget(w,h,false);
                //$$ surface.setFilterMode(GL_LINEAR);
                //#else
                //$$ surface=new TextureTarget(w,h,false,Minecraft.ON_OSX);
                //$$ surface.setFilterMode(GL_LINEAR);
                //#endif
            }
            //#if MC>=1_21_05
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                src.getColorTexture(),surface.getTexture(),0,0,0,0,0,w,h);
            //#else
            //$$ src.bindWrite(false);
            //$$ RenderSystem.bindTexture(surface.getColorTextureId());
            //$$ glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,0,0,w,h);
            //$$ var pose=LegacyPose.of(c.g).projected();
            //#endif
            float px=(float)mc.getWindow().getGuiScale();
        //#if MC>=1_21_05
            var rim=new GlassRim(LegacyPose.of(c.g).projected(),px/w,px/h,strength,Math.round(255*(1-dim*.01f)));
            rim.draw(((Buffers)(Object)c.g).hyperion$buffers().getBuffer(RenderType.guiTextured(ID)));
            c.g.flush();
        }catch(RuntimeException|LinkageError e){unavailable=true;HyperionClient.report(e);}
        //#elseif MC>=1_21_02
            //$$ RenderSystem.enableBlend();
            //$$ RenderSystem.defaultBlendFunc();
            //$$ RenderSystem.setShader(net.minecraft.client.renderer.CoreShaders.POSITION_TEX_COLOR);
            //$$ RenderSystem.setShaderTexture(0,surface.getColorTextureId());
            //$$ var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            //$$ new GlassRim(pose,px/w,px/h,strength,Math.round(255*(1-dim*.01f))).draw(out);
            //$$ BufferUploader.drawWithShader(out.buildOrThrow());
        //$$ }catch(RuntimeException|LinkageError e){disable(e);}
        //$$ finally{
            //$$ src.bindWrite(false);
            //$$ RenderSystem.setShaderTexture(0,bound);
            //$$ if(!blending)RenderSystem.disableBlend();
        //$$ }
        //#elseif MC>=1_21_00
            //$$ RenderSystem.enableBlend();
            //$$ RenderSystem.defaultBlendFunc();
            //$$ RenderSystem.setShader(SoftAlpha::shader);
            //$$ RenderSystem.setShaderTexture(0,surface.getColorTextureId());
            //$$ var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            //$$ new GlassRim(pose,px/w,px/h,strength,Math.round(255*(1-dim*.01f))).draw(out);
            //$$ BufferUploader.drawWithShader(out.buildOrThrow());
        //$$ }catch(RuntimeException|LinkageError e){disable(e);}
        //$$ finally{
            //$$ src.bindWrite(false);
            //$$ RenderSystem.setShaderTexture(0,bound);
            //$$ if(!blending)RenderSystem.disableBlend();
        //$$ }
        //#else
            //$$ RenderSystem.enableBlend();
            //$$ RenderSystem.defaultBlendFunc();
            //$$ RenderSystem.setShader(SoftAlpha::shader);
            //$$ RenderSystem.setShaderTexture(0,surface.getColorTextureId());
            //$$ var out=Tesselator.getInstance().getBuilder();out.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            //$$ new GlassRim(pose,px/w,px/h,strength,Math.round(255*(1-dim*.01f))).draw(out);
            //$$ BufferUploader.drawWithShader(out.end());
        //$$ }catch(RuntimeException|LinkageError e){disable(e);}
        //$$ finally{
            //$$ src.bindWrite(false);
            //$$ RenderSystem.setShaderTexture(0,bound);
            //$$ if(!blending)RenderSystem.disableBlend();
        //$$ }
        //#endif
    }
}
