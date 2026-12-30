package dev.hyperion.client;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.Identifier;
import static dev.hyperion.client.HudLayout.*;

/** Places every element of the HUD, from the game or from a mod, unless it is excluded here. Nobody reports a size,
 *  so it is measured from what an element draws. Without a saved position, nothing is touched. Render thread only. */
public final class HudPlaces {
    /** Full-screen effects, the crosshair, our own widgets, and the chat, whose links are clicked where the game draws them. */
    private static final Set<Identifier> EXCLUDED=Set.of(VanillaHudElements.MISC_OVERLAYS,VanillaHudElements.CROSSHAIR,
        VanillaHudElements.SLEEP,VanillaHudElements.CHAT,ShotPrivacy.OWN,DetailArmor.LAYER);
    static final String BOSS_BAR=VanillaHudElements.BOSS_BAR.toString(),EFFECTS=VanillaHudElements.MOB_EFFECTS.toString();
    /** In GUI pixels, where the element would be without us. */
    record Area(float x,float y,float w,float h){
        boolean near(Area a,float slack){
            return Math.abs(x-a.x)<=slack&&Math.abs(y-a.y)<=slack&&
                Math.abs(x+w-a.x-a.w)<=slack&&Math.abs(y+h-a.y-a.h)<=slack;
        }
        /** Tints and backdrops cover the screen and have no place of their own. */
        boolean covers(int width,int height){return w>=width*.95f&&h>=height*.95f;}
    }
    private static final class Seen{Area area;long time;}
    /** What to undo after an element has been drawn. */
    public record Pass(String key,boolean moved,float x,float y,float zoom){}
    private static final Map<String,Seen> seen=new LinkedHashMap<>();
    private static int screenW,screenH;
    /** Pictures in pictures, such as maps and models, ignore transforms. What draws them would be torn apart. */
    private static final Set<String> fixed=new HashSet<>();
    private static boolean measuring,picture;
    private static float left,top,right,bottom;
    private HudPlaces(){}

    /** Keys of these elements are identifiers, which none of our own keys look like. */
    static boolean external(String key){return key.indexOf(':')>=0;}

    /** Xaero's maps share one element and only part of it follows a transform, so moving it tears the map apart. */
    private static boolean excluded(Identifier layer){
        // Waypoints follow the world.
        return EXCLUDED.contains(layer)||layer.getNamespace().startsWith("xaero")||layer.getPath().contains("waypoint");
    }
    /** Whether a saved place may be used. Those of excluded elements are dropped with the next save. */
    static boolean allowed(String key){
        var id=Identifier.tryParse(key);
        return id!=null&&!excluded(id);
    }
    /** Null when there is nothing to undo. */
    public static Pass begin(Identifier root,Identifier layer,GuiGraphicsExtractor g){
        if(HotbarGroup.owns(root,layer))return HotbarGroup.push(root,g)?new Pass(null,true,0,0,1):null;
        if(measuring||HyperionClient.hud==null||excluded(layer))return null;
        int width=g.guiWidth(),height=g.guiHeight();
        if(width!=screenW||height!=screenH){seen.clear();screenW=width;screenH=height;}
        String key=layer.toString();
        if(fixed.contains(key))return null;
        var editor=HotbarGroup.editor();
        var layout=editor==null?HyperionClient.hud.layout:editor.draft;
        var known=seen.get(key);
        measuring=true;picture=false;
        left=top=Float.MAX_VALUE;right=bottom=-Float.MAX_VALUE;
        // The size is one frame old. An element that has never been drawn starts where the game puts it.
        if(!layout.pins.containsKey(key)||known==null||known.area.covers(width,height))return new Pass(key,false,0,0,1);
        var mc=Minecraft.getInstance();
        float k=scale(mc),pixel=mc.getWindow().getGuiScale();
        var pass=pass(key,box(layout,key,known.area,k,width,height),known.area,k,pixel);
        g.pose().pushMatrix();
        g.pose().translate(pass.x,pass.y);
        g.pose().scale(pass.zoom);
        return pass;
    }
    /** Whole screen pixels keep sprites and text sharp. */
    static Pass pass(String key,Box box,Area area,float k,float pixel){
        return new Pass(key,true,Math.round(box.x()*k*pixel)/pixel-box.zoom()*area.x,
            Math.round(box.y()*k*pixel)/pixel-box.zoom()*area.y,box.zoom());
    }
    public static void end(Pass pass,GuiGraphicsExtractor g){
        if(pass==null)return;
        if(pass.moved)g.pose().popMatrix();
        if(pass.key==null)return;
        measuring=false;
        if(picture){fixed.add(pass.key);seen.remove(pass.key);return;}
        if(right<=left||bottom<=top)return;
        var entry=seen.computeIfAbsent(pass.key,x->new Seen());
        entry.area=settle(entry.area,pass,left,top,right,bottom);
        entry.time=System.nanoTime();
    }
    /** Back to where the element would be without us. Bounds are whole GUI pixels, so ignore what rounding alone can change. */
    static Area settle(Area old,Pass pass,float left,float top,float right,float bottom){
        var area=new Area((left-pass.x)/pass.zoom,(top-pass.y)/pass.zoom,(right-left)/pass.zoom,(bottom-top)/pass.zoom);
        return old!=null&&pass.moved&&area.near(old,1+1/pass.zoom)?old:area;
    }
    public static void picture(){if(measuring)picture=true;}
    /** Called for everything else that is added to the frame. */
    public static void measure(ScreenRectangle area){
        if(!measuring||area==null||area.width()<=0||area.height()<=0)return;
        left=Math.min(left,area.left());top=Math.min(top,area.top());
        right=Math.max(right,area.right());bottom=Math.max(bottom,area.bottom());
    }

    static Box box(HudLayout layout,String key,Area area,float k,int width,int height){
        return layout.place(key,area.w/k,area.h/k,1,width/k,height/k,area.x/k,area.y/k);
    }
    /** What has been on screen since the window got its size. Large elements first, so that small ones stay within reach. */
    static List<Box> boxes(HudLayout layout,float k,int width,int height){
        var list=new ArrayList<Box>();
        if(width!=screenW||height!=screenH)return list;
        seen.forEach((key,entry)->{
            if(!entry.area.covers(width,height))list.add(box(layout,key,entry.area,k,width,height));
        });
        list.sort(Comparator.comparingDouble(b->-b.w()*b.h()));
        return list;
    }
    /** Whether the element itself is on screen now. */
    static boolean live(String key){
        var entry=seen.get(key);
        return entry!=null&&System.nanoTime()-entry.time<250_000_000L;
    }
    static String title(String key){
        var id=Identifier.parse(key);
        String path=id.getPath().replace('_',' ').replace('/',' ');
        if(id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)){
            String name=UiLang.tr("layout.game."+id.getPath());
            return name.startsWith("layout.game.")?path:name;
        }
        return FabricLoader.getInstance().getModContainer(id.getNamespace())
            .map(mod->mod.getMetadata().getName()).orElse(id.getNamespace())+" · "+path;
    }
}
