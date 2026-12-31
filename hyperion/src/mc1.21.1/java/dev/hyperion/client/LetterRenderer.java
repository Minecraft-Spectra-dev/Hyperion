package dev.hyperion.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.joml.Matrix4f;

abstract class LetterRenderer extends BakedGlyph {
    LetterRenderer(GlyphRenderTypes types){super(types,0,0,0,0,0,0,0,0);}
    abstract void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                       float r,float g,float b,float a,int light,boolean shadow);
    @Override public void render(boolean italic,float x,float y,Matrix4f matrix,VertexConsumer buffer,
                                 float r,float g,float b,float a,int light){
        draw(x,y,0,matrix,buffer,r,g,b,a,light,false);
    }
}
