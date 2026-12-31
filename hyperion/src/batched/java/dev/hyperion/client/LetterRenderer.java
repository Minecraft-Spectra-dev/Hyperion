package dev.hyperion.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.joml.Matrix4f;

abstract class LetterRenderer extends BakedGlyph {
    LetterRenderer(GlyphRenderTypes types){super(types,0,0,0,0,0,0,0,0);}
    abstract void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                       float r,float g,float b,float a,int light,boolean shadow);
    @Override public void renderChar(GlyphInstance glyph,Matrix4f matrix,VertexConsumer buffer,int light){
        boolean shadow=glyph.shadowColor()!=0&&GameText.shadows();
        if(shadow)paint(glyph,glyph.shadowOffset(),0,glyph.shadowColor(),matrix,buffer,light,true);
        paint(glyph,0,shadow?.03f:0,glyph.color(),matrix,buffer,light,false);
    }
    private void paint(GlyphInstance glyph,float offset,float z,int color,Matrix4f matrix,
                       VertexConsumer buffer,int light,boolean shadow){
        draw(glyph.x()+offset,glyph.y()+offset,z,matrix,buffer,((color>>16)&255)/255f,
             ((color>>8)&255)/255f,(color&255)/255f,(color>>>24)/255f,light,shadow);
    }
}
