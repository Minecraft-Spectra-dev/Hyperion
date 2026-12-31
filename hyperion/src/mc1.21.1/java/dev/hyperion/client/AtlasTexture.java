package dev.hyperion.client;

import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.nio.ByteBuffer;
import static org.lwjgl.opengl.GL11.*;

class AtlasTexture extends AbstractTexture {
    private final boolean mipped;
    AtlasTexture(ResourceLocation id,int size,int levels){
        mipped=levels>1;
        TextureUtil.prepareImage(getId(),levels-1,size,size);
        setFilter(true,levels>1);
        Minecraft.getInstance().getTextureManager().register(id,this);
    }
    /** Vanilla text asks for nearest sampling, which removes the smooth edges of reduced glyphs. */
    @Override public void setFilter(boolean blur,boolean mipmap){super.setFilter(true,mipped);}
    @Override public void load(ResourceManager resources){}
    void uploadBytes(ByteBuffer bytes,int level,int x,int y,int w,int h){
        bind();
        glPixelStorei(GL_UNPACK_ROW_LENGTH,0);
        glPixelStorei(GL_UNPACK_SKIP_ROWS,0);
        glPixelStorei(GL_UNPACK_SKIP_PIXELS,0);
        glPixelStorei(GL_UNPACK_ALIGNMENT,4);
        glTexSubImage2D(GL_TEXTURE_2D,level,x,y,w,h,GL_RGBA,GL_UNSIGNED_BYTE,bytes);
    }
}
