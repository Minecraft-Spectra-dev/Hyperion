package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
//#if MC>=26_04_00
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.resources.Identifier;
//#elseif MC>=26_03_00
//$$ import com.mojang.renderpearl.api.GpuFormat;
//$$ import com.mojang.renderpearl.api.textures.*;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.renderer.texture.AbstractTexture;
//$$ import net.minecraft.resources.Identifier;
//#elseif MC>=26_02_00
//$$ import com.mojang.blaze3d.GpuFormat;
//$$ import com.mojang.blaze3d.textures.*;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.renderer.texture.AbstractTexture;
//$$ import net.minecraft.resources.Identifier;
//#elseif MC>=1_21_11
//$$ import com.mojang.blaze3d.textures.TextureFormat;
//$$ import com.mojang.blaze3d.textures.*;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.renderer.texture.AbstractTexture;
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import com.mojang.blaze3d.textures.TextureFormat;
//$$ import com.mojang.blaze3d.textures.*;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.client.renderer.texture.AbstractTexture;
//$$ import net.minecraft.resources.ResourceLocation;
//#endif

//#if MC>=26_04_00
class AtlasTexture extends ClientTexture {
    AtlasTexture(Identifier id,int size,int levels){
        super(id.toString(),size,size,levels);
        sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR,levels>1);
        register(id);
//#elseif MC>=26_02_00
//$$ class AtlasTexture extends AbstractTexture {
    //$$ AtlasTexture(Identifier id,int size,int levels){
        //$$ var device=RenderSystem.getDevice();
        //$$ texture=device.createTexture(id::toString,GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,
            //$$ GpuFormat.RGBA8_UNORM,size,size,1,levels);
        //$$ textureView=device.createTextureView(texture);
        //$$ sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR,levels>1);
        //$$ Minecraft.getInstance().getTextureManager().register(id,this);
//#elseif MC>=1_21_11
//$$ class AtlasTexture extends AbstractTexture {
    //$$ AtlasTexture(Identifier id,int size,int levels){
        //$$ var device=RenderSystem.getDevice();
        //$$ texture=device.createTexture(id::toString,GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,
            //$$ TextureFormat.RGBA8,size,size,1,levels);
        //$$ textureView=device.createTextureView(texture);
        //$$ sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR,levels>1);
        //$$ Minecraft.getInstance().getTextureManager().register(id,this);
//#else
//$$ class AtlasTexture extends AbstractTexture {
    //$$ AtlasTexture(ResourceLocation id,int size,int levels){
        //$$ var device=RenderSystem.getDevice();
        //$$ texture=device.createTexture(id::toString,GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,
            //$$ TextureFormat.RGBA8,size,size,1,levels);
        //$$ textureView=device.createTextureView(texture);
        //$$ setFilter(true,levels>1);
        //$$ Minecraft.getInstance().getTextureManager().register(id,this);
//#endif
    }
}
