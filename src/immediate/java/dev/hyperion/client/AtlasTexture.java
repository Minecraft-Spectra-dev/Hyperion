package dev.hyperion.client;

//#if MC>=1_21_05
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
//#else
//$$ import com.mojang.blaze3d.platform.TextureUtil;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
//#if MC<1_21_05
//$$ import net.minecraft.server.packs.resources.ResourceManager;
//#endif
import java.nio.ByteBuffer;
//#if MC<1_21_05
//$$ import static org.lwjgl.opengl.GL11.*;
//#endif

class AtlasTexture extends AbstractTexture {
    private final boolean mipped;
    AtlasTexture(ResourceLocation id,int size,int levels){
        mipped=levels>1;
        //#if MC>=1_21_05
        texture=RenderSystem.getDevice().createTexture(id::toString,TextureFormat.RGBA8,size,size,levels);
        //#else
        //$$ TextureUtil.prepareImage(getId(),levels-1,size,size);
        //#endif
        setFilter(true,levels>1);
        Minecraft.getInstance().getTextureManager().register(id,this);
    }
    /** Vanilla text asks for nearest sampling, which removes the smooth edges of reduced glyphs. */
    @Override public void setFilter(boolean blur,boolean mipmap){super.setFilter(true,mipped);}
    //#if MC<1_21_04
    //$$ @Override public void load(ResourceManager resources){}
    //#endif
    void uploadBytes(ByteBuffer bytes,int level,int x,int y,int w,int h){
        //#if MC>=1_21_05
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture,bytes.asIntBuffer(),
            NativeImage.Format.RGBA,level,x,y,w,h);
        //#else
        //$$ bind();
        //$$ glPixelStorei(GL_UNPACK_ROW_LENGTH,0);
        //$$ glPixelStorei(GL_UNPACK_SKIP_ROWS,0);
        //$$ glPixelStorei(GL_UNPACK_SKIP_PIXELS,0);
        //$$ glPixelStorei(GL_UNPACK_ALIGNMENT,4);
        //$$ glTexSubImage2D(GL_TEXTURE_2D,level,x,y,w,h,GL_RGBA,GL_UNSIGNED_BYTE,bytes);
        //#endif
    }
}
