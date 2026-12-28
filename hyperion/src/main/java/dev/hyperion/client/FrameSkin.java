package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.nio.ByteOrder;
import java.util.LinkedHashMap;
import net.minecraft.resources.Identifier;
import static dev.hyperion.client.FrameStyle.Field.*;

/** Nine-slice masks shared by the editor, HUD and Jade. Color and opacity never trigger uploads. */
final class FrameSkin extends ClientTexture {
    private static final int SCALE=3, CAP=15, PAD=7, SIDE=2*CAP+2;
    private static final int TILE=(SIDE+2*PAD)*SCALE;
    private static final LinkedHashMap<Integer,Identifier> masks=new LinkedHashMap<>(12,.75f,true);
    private static int sequence;

    private FrameSkin(int radius,int stroke){
        super("Hyperion HUD frame",TILE,3*TILE,true);
        sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        var pixels=getPixels().getPixelBytes().order(ByteOrder.nativeOrder()).asIntBuffer();
        int layer=TILE*TILE;
        float half=SIDE*.5f,thickness=stroke*.25f;
        for(int y=0;y<TILE;y++)for(int x=0;x<TILE;x++){
            float dx=Math.abs((x+.5f)/SCALE-PAD-half)-half+radius;
            float dy=Math.abs((y+.5f)/SCALE-PAD-half)-half+radius;
            float d=(float)Math.hypot(Math.max(dx,0),Math.max(dy,0))+Math.min(0,Math.max(dx,dy))-radius;
            float outer=Canvas.clamp(.5f-d);
            float rim=outer-Canvas.clamp(.5f-d-thickness);
            float fade=Canvas.clamp(1-d/(PAD-1));
            int i=y*TILE+x;
            pixels.put(i,mask(outer));
            pixels.put(i+layer,mask(rim));
            pixels.put(i+2*layer,mask(fade*fade*(1-outer)));
        }
        upload();
    }
    private static int mask(float opacity){return 0xffffff|Math.round(opacity*255)<<24;}
    private static Identifier texture(int radius,int stroke){
        int key=radius*16+stroke;
        Identifier id=masks.get(key);
        if(id==null){
            if(masks.size()>=8)ClientTexture.release(masks.pollFirstEntry().getValue());
            id=Identifier.fromNamespaceAndPath("hyperion","dynamic/frame_"+(++sequence));
            new FrameSkin(radius,stroke).register(id);
            masks.put(key,id);
        }
        return id;
    }
    static void draw(Canvas c,float x,float y,float w,float h,FrameStyle style,float opacity){
        if(w<=0||h<=0||opacity*c.alpha<=.001f)return;
        int radius=style.get(CORNER),stroke=style.get(STROKE);
        Identifier id=texture(radius,stroke);
        c.translate(x,y);
        try{
            if(style.get(SHADOW)>0)
                layer(c,id,2,w,h,0,opacity*style.get(SHADOW)*.01f);
            layer(c,id,0,w,h,style.get(FILL),opacity);
            if(stroke>0&&style.get(RIM_ALPHA)>0)
                layer(c,id,1,w,h,style.get(RIM),opacity*style.get(RIM_ALPHA)*.01f);
        }finally{c.restore();}
    }
    private static void layer(Canvas c,Identifier id,int index,float w,float h,int rgb,float opacity){
        int tint=rgb|(Math.round(255*Canvas.clamp(opacity*c.alpha))<<24);
        int edge=(CAP+PAD)*SCALE;
        float corner=Math.min(CAP,Math.min(w,h)*.5f);
        float pad=PAD*corner/CAP;
        for(int j=0;j<3;j++){
            float dy=j==0?-pad:j==1?corner:h-corner;
            float dh=j==1?h-2*corner:corner+pad;
            if(dh<=0)continue;
            int sh=j==1?2*SCALE:edge;
            int v=index*TILE+(j==0?0:j==1?edge:TILE-edge);
            for(int i=0;i<3;i++){
                if(i==1&&index!=0&&j==1)continue;
                float dx=i==0?-pad:i==1?corner:w-corner;
                float dw=i==1?w-2*corner:corner+pad;
                if(dw<=0)continue;
                int sw=i==1?2*SCALE:edge;
                int u=i==0?0:i==1?edge:TILE-edge;
                c.translate(dx,dy);
                c.g.pose().scale(dw/sw,dh/sh);
                c.g.blit(GuiDraw.TEXTURED,id,0,0,(float)u,(float)v,sw,sh,TILE,TILE*3,tint);
                c.restore();
            }
        }
    }
}
