package dev.hyperion.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.joml.Matrix4f;
import static dev.hyperion.client.Detail.*;

/** The GUI orders draw calls using these bounds before it requests any vertices. */
abstract class LetterRenderer extends BakedGlyph {
    LetterRenderer(TypeAtlas.Tile tile,float dx,float dy){
        super(tile==null?null:tile.page().renderTypes,tile==null?null:tile.page().getTextureView(),
            0,0,0,0,
            tile==null?0:dx+tile.left()*SIZE.get()/tile.px()-1,
            tile==null?0:dx+(tile.left()+tile.w())*SIZE.get()/tile.px()+1,
            tile==null?0:dy+BASELINE.get()*.25f+6+tile.top()*SIZE.get()/tile.px(),
            tile==null?0:dy+BASELINE.get()*.25f+8+(tile.top()+tile.h())*SIZE.get()/tile.px());
    }
    abstract void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                       float r,float g,float b,float a,int light,boolean shadow);
    @Override public void renderChar(GlyphInstance glyph,Matrix4f matrix,VertexConsumer buffer,int light,boolean flat){
        boolean shadow=glyph.shadowColor()!=0&&GameText.shadows();
        if(shadow)paint(glyph,glyph.shadowOffset(),0,glyph.shadowColor(),matrix,buffer,light,true);
        paint(glyph,0,shadow&&!flat?.03f:0,glyph.color(),matrix,buffer,light,false);
    }
    private void paint(GlyphInstance glyph,float offset,float z,int color,Matrix4f matrix,
                       VertexConsumer buffer,int light,boolean shadow){
        draw(glyph.x()+offset,glyph.y()+offset,z,matrix,buffer,((color>>16)&255)/255f,
             ((color>>8)&255)/255f,(color&255)/255f,(color>>>24)/255f,light,shadow);
    }
}
