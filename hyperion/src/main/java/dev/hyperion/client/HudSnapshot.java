package dev.hyperion.client;

import java.util.*;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.*;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** One bounded, in-memory display list per layer. Never invoke a mod's HUD callback a second time. */
public final class HudSnapshot {
    public interface Text {
        GuiTextRenderState hyperion$copy(Matrix3x2fc pose,ScreenRectangle scissor);
        int hyperion$alpha();
    }
    private static final int COMMANDS=192,LAYERS=64;
    private static final LinkedHashMap<String,HudSnapshot> cache=new LinkedHashMap<>();
    private static final ArrayList<ScreenArea> pending=new ArrayList<>();
    private static boolean overflow;
    private static int opacity;
    private final ArrayList<ScreenArea> draws=new ArrayList<>();
    private float x,y,scale;
    private HudSnapshot(){}

    static void clear(){cache.clear();begin();}
    static void begin(){pending.clear();overflow=false;opacity=0;}
    static void record(ScreenArea draw){
        if(overflow)return;
        if(pending.size()>=COMMANDS){overflow=true;return;}
        int alpha=switch(draw){
            case BlitRenderState b -> b.color()>>>24;
            case TiledBlitRenderState b -> b.color()>>>24;
            case ColoredRectangleRenderState r -> Math.max(r.col1()>>>24,r.col2()>>>24);
            case Text t -> t.hyperion$alpha();
            case GuiItemRenderState i -> 255;
            default -> 0;
        };
        if(alpha==0)return;
        opacity=Math.max(opacity,alpha);
        pending.add(draw);
    }
    static void finish(String key,HudPlaces.Pass pass,HudPlaces.Area area){
        // Prefer a readable frame over the last moments of a fade-out.
        if(overflow||pending.isEmpty()||opacity<96&&cache.containsKey(key))return;
        var sample=cache.get(key);
        if(sample==null){
            if(cache.size()>=LAYERS)cache.pollFirstEntry();
            sample=new HudSnapshot();
        }
        sample.draws.clear();
        for(int i=0;i<pending.size();i++)sample.draws.add(pending.get(i));
        sample.x=area.x()*pass.zoom()+pass.x();
        sample.y=area.y()*pass.zoom()+pass.y();
        sample.scale=pass.zoom();
        cache.putLast(key,sample);
    }
    private static boolean expired(GpuTextureView view){
        return view!=null&&(view.isClosed()||view.texture().isClosed());
    }
    private static boolean expired(HudSnapshot sample){
        for(var state:sample.draws){
            var tex=switch(state){
                case BlitRenderState b -> b.textureSetup();
                case TiledBlitRenderState b -> b.textureSetup();
                default -> null;
            };
            if(tex==null)continue;
            if(expired(tex.texure0())||expired(tex.texure1())||expired(tex.texure2()))return true;
        }
        return false;
    }
    static boolean has(String key){return cache.containsKey(key);}
    private static ScreenRectangle clip(ScreenRectangle clip,Matrix3x2f transform){
        return clip==null?null:clip.transformMaxBounds(transform);
    }
    static boolean draw(HudLayout.Box box,float k){
        if(HyperionClient.hiding()||ShotPrivacy.hidesHud())return false;
        var sample=cache.get(box.key());
        if(sample==null)return false;
        if(expired(sample)){cache.remove(box.key());return false;}
        var mc=Minecraft.getInstance();
        var gui=mc.gameRenderer.gameRenderState().guiRenderState;
        float pixel=mc.getWindow().getGuiScale();
        var transform=new Matrix3x2f().translate(Math.round(box.x()*k*pixel)/pixel,Math.round(box.y()*k*pixel)/pixel)
            .scale(box.zoom()/sample.scale).translate(-sample.x,-sample.y);
        for(var state:sample.draws){
            var pose=new Matrix3x2f(transform);
            switch(state){
                case BlitRenderState b -> gui.addGuiElement(new BlitRenderState(b.pipeline(),b.textureSetup(),
                    pose.mul(b.pose()),b.x0(),b.y0(),b.x1(),b.y1(),b.u0(),b.u1(),b.v0(),b.v1(),b.color(),clip(b.scissorArea(),transform)));
                case TiledBlitRenderState b -> gui.addGuiElement(new TiledBlitRenderState(b.pipeline(),b.textureSetup(),
                    pose.mul(b.pose()),b.tileWidth(),b.tileHeight(),b.x0(),b.y0(),b.x1(),b.y1(),b.u0(),b.u1(),b.v0(),b.v1(),b.color(),clip(b.scissorArea(),transform)));
                case ColoredRectangleRenderState r -> gui.addGuiElement(new ColoredRectangleRenderState(r.pipeline(),
                    r.textureSetup(),pose.mul(r.pose()),r.x0(),r.y0(),r.x1(),r.y1(),r.col1(),r.col2(),clip(r.scissorArea(),transform)));
                case GuiTextRenderState t -> gui.addText(((Text)(Object)t).hyperion$copy(pose.mul(t.pose),clip(t.scissor,transform)));
                case GuiItemRenderState i -> gui.addItem(new GuiItemRenderState(pose.mul(i.pose()),i.itemStackRenderState(),
                    i.x(),i.y(),clip(i.scissorArea(),transform)));
                default -> {}
            }
        }
        return true;
    }
}
