package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.awt.Color;
import java.nio.ByteOrder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import static dev.hyperion.client.Canvas.*;
import dev.hyperion.client.FrameStyle.Field;

/** Hue and saturation/value controls. All colors use one immutable set of masks. */
final class FramePicker {
    private static final int X=24,Y=274,W=167,H=157,BAR=455,BH=14;
    private static final int SCALE=2,TW=W*SCALE,TH=(H*2+BH+6)*SCALE;
    private static final Identifier ID=Identifier.fromNamespaceAndPath("hyperion","dynamic/frame_picker");
    private static boolean loaded;
    private final float[] hsv=new float[3];
    private int rgb=-1;
    private Field field=Field.FILL;
    private boolean dragging,hue;

    private static void load(){
        if(loaded)return;
        var tex=new ClientTexture("Hyperion frame colors",TW,TH,true){
            {sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);}
        };
        var dst=tex.getPixels().getPixelBytes().order(ByteOrder.nativeOrder()).asIntBuffer();
        for(int i=0;i<3;i++){
            int h=(i==2?BH:H)*SCALE,offset=i*(H+2)*SCALE;
            float r=(i==2?BH*.5f:8)*SCALE;
            for(int y=0;y<h;y++)for(int x=0;x<TW;x++){
                float dx=Math.max(0,r-Math.min(x+.5f,TW-x-.5f));
                float dy=Math.max(0,r-Math.min(y+.5f,h-y-.5f));
                float mask=clamp(.5f+(r-(float)Math.hypot(dx,dy))/SCALE);
                float s=x/(TW-1f),v=1-y/(h-1f);
                // Mix a grey value ramp with a hue-tinted ramp via horizontal alpha.
                int color=i==2?Color.HSBtoRGB(s,1,1)&WHITE:0x010101*Math.round(255*v);
                int alpha=Math.round(255*mask*(i==1?s:1));
                dst.put((offset+y)*TW+x,ARGB.toABGR(alpha<<24|color));
            }
        }
        tex.upload();tex.register(ID);loaded=true;
    }
    private static void layer(Canvas c,int index,int color){
        c.translate(X,index==2?BAR:Y);
        c.g.pose().scale(1f/SCALE);
        c.g.blit(GuiDraw.TEXTURED,ID,0,0,0f,index*(H+2f)*SCALE,TW,(index==2?BH:H)*SCALE,
                TW,TH,0xff000000|color);
        c.restore();
    }
    private static void handle(Canvas c,float x,float y,int color){
        c.icon("circle",x,y,17,0x101010,.8f);
        c.icon("circle",x,y,15,WHITE);
        c.icon("circle",x,y,11,color);
    }
    private void sync(FrameStyle style){
        int next=style.get(field);
        if(rgb==next)return;
        rgb=next;
        float h=hsv[0],s=hsv[1];
        Color.RGBtoHSB(rgb>>16,rgb>>8&255,rgb&255,hsv);
        // Keep the last hue on grey, and keep saturation when dragging through black.
        if(hsv[1]==0)hsv[0]=h;
        if(hsv[2]==0)hsv[1]=s;
    }
    void draw(Canvas c,FrameStyle style){
        load();sync(style);
        c.line(X,225,W,1,WHITE,.1f);
        c.bounded(UiLang.tr(field.label),X,250,15,true,BODY,W-25);
        c.icon("circle",X+W-10,250,18,rgb);
        c.icon("swatchRim",X+W-10,250,18,WHITE);
        int pure=Color.HSBtoRGB(hsv[0],1,1)&WHITE;
        layer(c,0,WHITE);layer(c,1,pure);layer(c,2,WHITE);
        handle(c,X+W*hsv[1],Y+H*(1-hsv[2]),rgb);
        handle(c,X+W*hsv[0],BAR+BH*.5f,pure);
    }
    void target(Field selected){if(selected.color())field=selected;}
    Field field(){return field;}
    boolean hit(float x,float y){
        return x>=X-5&&x<=X+W+5&&(y>=Y-5&&y<=Y+H+5||y>=BAR-6&&y<=BAR+BH+6);
    }
    void start(FrameStyle style,float x,float y){
        sync(style);dragging=true;hue=y>=BAR-6;
        move(style,x,y);
    }
    void move(FrameStyle style,float x,float y){
        if(hue)hsv[0]=clamp((x-X)/W);
        else{hsv[1]=clamp((x-X)/W);hsv[2]=1-clamp((y-Y)/H);}
        rgb=Color.HSBtoRGB(hsv[0],hsv[1],hsv[2])&WHITE;
        style.set(field,rgb);
    }
    boolean dragging(){return dragging;}
    void release(){dragging=false;}
}
