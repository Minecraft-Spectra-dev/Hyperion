package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.awt.Color;
import java.nio.ByteOrder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import static dev.hyperion.client.Canvas.*;

/** One static atlas for the color page. The ranges and defaults still come from VoxLumen. */
enum VoxColorTrack {
    TEMPERATURE(0x5f9aff,0xe3e2db,0xffbb53),
    TINT(0x56d396,0xd7d7d6,0xe675c8),
    HUE(0,0,0),
    SATURATION(0x77777c,0xb0958e,0xff7548),
    VIBRANCE(0x78797c,0x89a2ba,0x4acdef),
    RED(0x56383a,0xb65a58,0xff6b62),
    GREEN(0x395442,0x54ad77,0x65e89b),
    BLUE(0x384661,0x537bd0,0x65a5ff);

    private static final Identifier ID=Identifier.fromNamespaceAndPath("hyperion","dynamic/vox_color_tracks");
    private static final int WIDTH=556,HEIGHT=12,STRIDE=HEIGHT+4,ATLAS_HEIGHT=STRIDE*values().length;
    private static boolean loaded;
    private final int from,mid,to;

    VoxColorTrack(int from,int mid,int to){this.from=from;this.mid=mid;this.to=to;}
    static VoxColorTrack forLabel(String label){
        return switch(label){
            case "voxlumen.temperature"->TEMPERATURE;
            case "voxlumen.tint"->TINT;
            case "voxlumen.hue"->HUE;
            case "voxlumen.saturation"->SATURATION;
            case "voxlumen.vibrance"->VIBRANCE;
            case "voxlumen.redGain"->RED;
            case "voxlumen.greenGain"->GREEN;
            case "voxlumen.blueGain"->BLUE;
            default->null;
        };
    }
    int at(float t){
        if(this==HUE)return Color.HSBtoRGB(t+.5f,.69f,.99f)&WHITE;
        return t<.5f?blend(from,mid,t*2):blend(mid,to,t*2-1);
    }
    private static void load(){
        var tex=new ClientTexture("Hyperion VoxLumen tracks",WIDTH,ATLAS_HEIGHT,true);
        tex.sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        var dst=tex.getPixels().getPixelBytes().order(ByteOrder.nativeOrder()).asIntBuffer();
        float r=HEIGHT*.5f;
        for(var track:values())for(int x=0;x<WIDTH;x++){
            float dx=Math.max(0,r-Math.min(x+.5f,WIDTH-x-.5f));
            int color=track.at(x/(WIDTH-1f));
            for(int y=0;y<HEIGHT;y++){
                float a=clamp(.5f+(r-(float)Math.hypot(dx,y+.5f-r))*.5f);
                dst.put((track.ordinal()*STRIDE+y)*WIDTH+x,ARGB.toABGR(Math.round(255*a)<<24|color));
            }
        }
        tex.upload();tex.register(ID);loaded=true;
    }
    void draw(Canvas c,float x,float cy){
        if(!loaded)load();
        c.translate(x,cy-HEIGHT*.25f);
        c.g.pose().scale(.5f);
        c.g.blit(GuiDraw.TEXTURED,ID,0,0,0f,ordinal()*(float)STRIDE,WIDTH,HEIGHT,WIDTH,ATLAS_HEIGHT,
            Math.round(255*clamp(c.alpha))<<24|WHITE);
        c.restore();
    }
}
