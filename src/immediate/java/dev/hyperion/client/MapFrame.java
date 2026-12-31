package dev.hyperion.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.RenderType;
import static dev.hyperion.client.Canvas.*;

public final class MapFrame {
    private static final int SEGMENTS=24, COUNT=4*(SEGMENTS+1);
    private static final float[] DX=new float[COUNT],DY=new float[COUNT];
    private static boolean circle;
    static {
        for(int i=0;i<COUNT;i++){
            double angle=(i/(SEGMENTS+1)-1+i%(SEGMENTS+1)/(double)SEGMENTS)*Math.PI/2;
            DX[i]=(float)Math.cos(angle);DY[i]=(float)Math.sin(angle);
        }
    }
    private MapFrame(){}
    public static void circle(boolean rounded){circle=rounded;}
    public static void frame(GuiGraphics graphics,float x,float y,float size,float unit){
        if(!XaeroHud.mini()||size<12||unit<=0)return;
        float half=size*.5f-8*unit;
        var a=HyperionClient.preferences;
        var surface=new Surface(graphics.pose().last().pose(),x+size*.5f,y+size*.5f,half,
        //#if MC>=1_21_02
            circle?half:Math.clamp(half*.14f,3f*unit,11f*unit),unit,a.hue().rgb,a.enabled("glass"));
        new Outline(surface).buildVertices(((dev.hyperion.client.mixin.Buffers)(Object)graphics).hyperion$buffers().getBuffer(RenderType.gui()));
        //#elseif MC>=1_20_05
            //$$ circle?half:Math.clamp(half*.14f,3f*unit,11f*unit),unit,a.hue().rgb,a.enabled("glass"));
        //$$ new Outline(surface).buildVertices(graphics.bufferSource().getBuffer(RenderType.gui()));
        //#else
            //$$ circle?half:dev.hyperion.client.Java17.clamp(half*.14f,3f*unit,11f*unit),unit,a.hue().rgb,a.enabled("glass"));
        //$$ new Outline(surface).buildVertices(graphics.bufferSource().getBuffer(RenderType.gui()));
        //#endif
        graphics.flush();
    }
    private record Surface(Matrix4f pose,float x,float y,float half,float radius,float unit,int tint,boolean glass){
        float vx(int i,float pad){
            return (i/(SEGMENTS+1)<2?1:-1)*(half-radius)+DX[i]*(radius+pad);
        }
        float vy(int i,float pad){
            int quadrant=i/(SEGMENTS+1);
            return (quadrant==0||quadrant==3?-1:1)*(half-radius)+DY[i]*(radius+pad);
        }
    }
    private record Outline(Surface map) {
        void buildVertices(VertexConsumer out){
            int accent=blend(map.tint,WHITE,map.glass?.38f:.28f);
            band(out,3.5f,1.85f,0x00101010,0x7e101010);
            band(out,1.85f,.97f,0xf3161616,0xe31b1b1b);
            band(out,.97f,.31f,0xea000000|accent,0xdf000000|accent);
            band(out,.31f,-.42f,0xed151515,0xaa151515);
            band(out,-.42f,-.92f,0x78151515,0x00151515);
        }
        private void band(VertexConsumer out,float outer,float inner,int a,int b){
            for(int i=0;i<COUNT;i++){
                int j=(i+1)%COUNT;
                point(out,i,outer,a);point(out,i,inner,b);point(out,j,inner,b);point(out,j,outer,a);
            }
        }
        private void point(VertexConsumer out,int i,float d,int color){
            float pad=d*map.unit;
            //#if MC>=1_21_00
            out.addVertex(map.pose,map.x+map.vx(i,pad),map.y+map.vy(i,pad),0).setColor(color);
            //#else
            //$$ out.vertex(map.pose,map.x+map.vx(i,pad),map.y+map.vy(i,pad),0).color(color).endVertex();
            //#endif
        }
    }
    public static void info(GuiGraphics g,Font font,Component label,int x,int y,int color){
        var a=HyperionClient.preferences;
        var c=new Canvas(g,font);
        int width=font.width(label);
        c.translate(x+width*.5f,y+4f);
        try{
            LegacyPose.of(g).scale(.25f);
            float w=width*3.52f+24;
            c.sliced("mapTile",-w/2,-19,w,38,11,0x131313,a.enabled("glass")?.73f:.85f);
            c.sliced("mapEdge",-w/2,-19,w,38,11,a.hue().rgb,.60f);
            LegacyPose.of(g).scale(3.52f);
            g.drawString(font,label,-width/2,-4,color,false);
        }finally{c.restore();}
    }
}
