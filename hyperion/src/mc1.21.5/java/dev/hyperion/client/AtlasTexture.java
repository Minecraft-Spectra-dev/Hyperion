package dev.hyperion.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import java.nio.ByteBuffer;

class AtlasTexture extends AbstractTexture {
    private final boolean mipped;
    AtlasTexture(ResourceLocation id,int size,int levels){
        mipped=levels>1;
        texture=RenderSystem.getDevice().createTexture(id::toString,TextureFormat.RGBA8,size,size,levels);
        setFilter(true,levels>1);
        Minecraft.getInstance().getTextureManager().register(id,this);
    }
    /** Vanilla text asks for nearest sampling, which removes the smooth edges of reduced glyphs. */
    @Override public void setFilter(boolean blur,boolean mipmap){super.setFilter(true,mipped);}
    void uploadBytes(ByteBuffer bytes,int level,int x,int y,int w,int h){
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture,bytes.asIntBuffer(),
            NativeImage.Format.RGBA,level,x,y,w,h);
    }
}
