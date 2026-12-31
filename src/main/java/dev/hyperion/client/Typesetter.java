package dev.hyperion.client;

import com.mojang.blaze3d.font.GlyphInfo;
//#if MC>=1_21_09
import net.minecraft.client.gui.font.TextRenderable;
//#else
//$$ import com.mojang.blaze3d.font.SheetGlyphInfo;
//$$ import org.joml.Matrix4f;
//$$ import com.mojang.blaze3d.vertex.VertexConsumer;
//#endif
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import java.util.*;
import java.util.concurrent.*;
import static dev.hyperion.client.Detail.*;

public final class Typesetter {
    private record FaceKey(int cp,boolean bold,boolean italic,boolean emoji){}
    private record FontRef(NativeType.Face face,int id,boolean embolden,boolean slant,boolean emoji){}
    private static final FontRef NONE=new FontRef(null,0,false,false,false);
    private static final Map<FaceKey,FontRef> fonts=new ConcurrentHashMap<>();
    private static final String BOOK="/assets/hyperion/ui/book.ttf",HEAVY="/assets/hyperion/ui/semibold.ttf";
    static boolean emoji(int cp){return EMOJI.on()&&(cp>=0x1f000&&cp<=0x1faff||cp>=0x2600&&cp<=0x27bf);}
    private static FontRef resolve(FaceKey key){
        int cp=key.cp;
        var files=new ArrayList<String>(7);
        if(key.emoji)files.add("seguiemj.ttf");
        var chosen=FontLibrary.path();
        if(chosen!=null)files.add(chosen.toString());
        if(cp>=0x900&&cp<0xe00)files.add("Nirmala.ttc");
        if(cp>=0xe00&&cp<0xf00)files.add("LeelawUI.ttf");
        if(cp>=0x590&&cp<=0x8ff)files.add(key.bold?"arialbd.ttf":"arial.ttf");
        if(key.italic&&cp<0x530)files.add(key.bold?"segoeuiz.ttf":"segoeuii.ttf");
        files.add(key.bold?HEAVY:BOOK);
        if(cp>=0x2e80)files.add("NotoSansSC-VF.ttf");
        files.add(key.bold?"segoeuib.ttf":"segoeui.ttf");
        files.add("seguisym.ttf");
        for(String file:files){
            var f=NativeType.face(file);
            if(f==null)continue;
            int id=f.index(cp);
            if(id==0)continue;
            boolean bold=key.bold&&!file.equals(HEAVY)&&!file.equals("segoeuib.ttf")&&!file.equals("segoeuiz.ttf")&&!file.equals("arialbd.ttf");
            boolean italic=key.italic&&!file.equals("segoeuii.ttf")&&!file.equals("segoeuiz.ttf");
            return new FontRef(f,id,bold,italic,file.equals("seguiemj.ttf"));
        }
        return NONE;
    }
    private static FontRef select(int cp,Style s,boolean color){
        if(fonts.size()>32768)fonts.clear();
        return fonts.computeIfAbsent(new FaceKey(cp,s.isBold(),s.isItalic(),color),Typesetter::resolve);
    }
    //#if MC>=1_21_09
    static final class Letter implements BakedGlyph,GlyphInfo {
    //#else
    //$$ static final class Letter extends LetterRenderer implements GlyphInfo {
    //#endif
        final TypeAtlas.Tile tile;
        final float advance,dx,dy;
        //#if MC>=1_21_09
        final BakedGlyph glyph;
        //#endif
        Letter(TypeAtlas.Tile t,float width,float x,float y){
            //#if MC>=1_21_06 && MC<1_21_09
            //$$ super(t,x,y);
            //#elseif MC<1_21_09
            //$$ super(t==null?null:t.page().renderTypes);
            //#endif
            tile=t;advance=width;dx=x;dy=y;
            //#if MC>=1_21_09
            glyph=t==null?null:t.bake(this,SIZE.get());
            //#endif
        }
        //#if MC>=1_21_09
        public GlyphInfo info(){return this;}
        //#endif
        public float getAdvance(){return advance;}
        //#if MC<1_21_09
        //$$ public float getAdvance(boolean bold){return advance;}
        //#endif
        public float getBoldOffset(){return 0;}
        public float getShadowOffset(){return .65f;}
        //#if MC>=1_21_11
        public TextRenderable.Styled createGlyph(float x,float y,int color,int shadow,Style style,float weight,float offset){
            return paint(GameText.pixel(x+dx,true),GameText.pixel(y+dy+BASELINE.get()*.25f,false),color,shadow,style,weight,offset);
        }
        TextRenderable.Styled paint(float x,float y,int color,int shadow,Style style,float weight,float offset){
            if(glyph==null)return null;
            if(tile.color()){color|=0xffffff;shadow=0;}
            if(style.isItalic())style=style.withItalic(false);
            if(style.isBold())style=style.withBold(false);
            return glyph.createGlyph(x,y,color,shadow,style,0,offset);
        //#elseif MC>=1_21_09
        //$$ public TextRenderable createGlyph(float x,float y,int color,int shadow,Style style,float weight,float offset){
            //$$ return paint(GameText.pixel(x+dx,true),GameText.pixel(y+dy+BASELINE.get()*.25f,false),color,shadow,style,weight,offset);
        //$$ }
        //$$ TextRenderable paint(float x,float y,int color,int shadow,Style style,float weight,float offset){
            //$$ if(glyph==null)return null;
            //$$ if(tile.color()){color|=0xffffff;shadow=0;}
            //$$ if(style.isItalic())style=style.withItalic(false);
            //$$ if(style.isBold())style=style.withBold(false);
            //$$ return glyph.createGlyph(x,y,color,shadow,style,0,offset);
        //#elseif MC>=1_21_06
        //$$ @Override public BakedGlyph bake(java.util.function.Function<SheetGlyphInfo,BakedGlyph> stitch){return this;}
        //$$ @Override void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                           //$$ float r,float g,float b,float a,int light,boolean shadow){
            //$$ if(tile==null)return;
            //$$ float scale=SIZE.get()/tile.px();
            //$$ float left=GameText.pixel(x+dx,true)+tile.left()*scale;
            //$$ float top=GameText.pixel(y+dy+BASELINE.get()*.25f,false)+7+tile.top()*scale;
            //$$ float right=left+tile.w()*scale,bottom=top+tile.h()*scale;
            //$$ float u=(tile.x()+.01f)/TypeAtlas.SIDE,v=(tile.y()+.01f)/TypeAtlas.SIDE;
            //$$ float u1=(tile.x()+tile.w()-.01f)/TypeAtlas.SIDE,v1=(tile.y()+tile.h()-.01f)/TypeAtlas.SIDE;
            //$$ if(tile.color()&&!shadow)r=g=b=1;
            //$$ buffer.addVertex(matrix,left,top,z).setColor(r,g,b,a).setUv(u,v).setLight(light);
            //$$ buffer.addVertex(matrix,left,bottom,z).setColor(r,g,b,a).setUv(u,v1).setLight(light);
            //$$ buffer.addVertex(matrix,right,bottom,z).setColor(r,g,b,a).setUv(u1,v1).setLight(light);
            //$$ buffer.addVertex(matrix,right,top,z).setColor(r,g,b,a).setUv(u1,v).setLight(light);
        //#elseif MC>=1_21_00
        //$$ @Override public BakedGlyph bake(java.util.function.Function<SheetGlyphInfo,BakedGlyph> stitch){return this;}
        //$$ @Override public net.minecraft.client.renderer.RenderType renderType(net.minecraft.client.gui.Font.DisplayMode mode){
            //$$ return tile==null?net.minecraft.client.renderer.RenderType.gui():super.renderType(mode);
        //$$ }
        //$$ @Override void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                           //$$ float r,float g,float b,float a,int light,boolean shadow){
            //$$ if(tile==null)return;
            //$$ float scale=SIZE.get()/tile.px();
            //$$ float left=GameText.pixel(x+dx,true)+tile.left()*scale;
            //$$ float top=GameText.pixel(y+dy+BASELINE.get()*.25f,false)+7+tile.top()*scale;
            //$$ float right=left+tile.w()*scale,bottom=top+tile.h()*scale;
            //$$ float u=(tile.x()+.01f)/TypeAtlas.SIDE,v=(tile.y()+.01f)/TypeAtlas.SIDE;
            //$$ float u1=(tile.x()+tile.w()-.01f)/TypeAtlas.SIDE,v1=(tile.y()+tile.h()-.01f)/TypeAtlas.SIDE;
            //$$ if(tile.color()&&!shadow)r=g=b=1;
            //$$ buffer.addVertex(matrix,left,top,z).setColor(r,g,b,a).setUv(u,v).setLight(light);
            //$$ buffer.addVertex(matrix,left,bottom,z).setColor(r,g,b,a).setUv(u,v1).setLight(light);
            //$$ buffer.addVertex(matrix,right,bottom,z).setColor(r,g,b,a).setUv(u1,v1).setLight(light);
            //$$ buffer.addVertex(matrix,right,top,z).setColor(r,g,b,a).setUv(u1,v).setLight(light);
        //#else
        //$$ @Override public BakedGlyph bake(java.util.function.Function<SheetGlyphInfo,BakedGlyph> stitch){return this;}
        //$$ @Override public net.minecraft.client.renderer.RenderType renderType(net.minecraft.client.gui.Font.DisplayMode mode){
            //$$ return tile==null?net.minecraft.client.renderer.RenderType.gui():super.renderType(mode);
        //$$ }
        //$$ @Override void draw(float x,float y,float z,Matrix4f matrix,VertexConsumer buffer,
                           //$$ float r,float g,float b,float a,int light,boolean shadow){
            //$$ if(tile==null)return;
            //$$ float scale=SIZE.get()/tile.px();
            //$$ float left=GameText.pixel(x+dx,true)+tile.left()*scale;
            //$$ float top=GameText.pixel(y+dy+BASELINE.get()*.25f,false)+7+tile.top()*scale;
            //$$ float right=left+tile.w()*scale,bottom=top+tile.h()*scale;
            //$$ float u=(tile.x()+.01f)/TypeAtlas.SIDE,v=(tile.y()+.01f)/TypeAtlas.SIDE;
            //$$ float u1=(tile.x()+tile.w()-.01f)/TypeAtlas.SIDE,v1=(tile.y()+tile.h()-.01f)/TypeAtlas.SIDE;
            //$$ if(tile.color()&&!shadow)r=g=b=1;
            //$$ buffer.vertex(matrix,left,top,z).color(r,g,b,a).uv(u,v).uv2(light).endVertex();
            //$$ buffer.vertex(matrix,left,bottom,z).color(r,g,b,a).uv(u,v1).uv2(light).endVertex();
            //$$ buffer.vertex(matrix,right,bottom,z).color(r,g,b,a).uv(u1,v1).uv2(light).endVertex();
            //$$ buffer.vertex(matrix,right,top,z).color(r,g,b,a).uv(u1,v).uv2(light).endVertex();
        //#endif
        }
    }
    private static TypeAtlas.Tile tile(FontRef ref,int id){
        return TypeAtlas.get(ref.face,id,GameText.resolution(),ref.embolden,ref.slant,ref.emoji);
    }
    private record DirectKey(FontRef ref,int resolution){}
    private static final Map<DirectKey,Letter> direct=new HashMap<>();
    static Letter direct(int cp,Style style,float width){
        var f=select(cp,style,emoji(cp));
        if(f==NONE)return null;
        return direct.computeIfAbsent(new DirectKey(f,GameText.resolution()),k->{
            var t=tile(f,f.id);return t==null?null:new Letter(t,width,0,0);
        });
    }
    static void clear(){fonts.clear();direct.clear();}
    private Typesetter(){}
}
