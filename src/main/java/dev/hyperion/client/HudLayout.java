package dev.hyperion.client;

import java.util.*;
import net.minecraft.client.Minecraft;

/** Locations are fractions of the travel available to a whole widget, including its scale. */
final class HudLayout {
    static final float EDGE=12;
    static final List<String> keys=List.of("fps","coordinates","facing","speed","ping","durability","vitals",
        "clock","sunset","biome","portal_coords","held_count","free_slots","effects",
        "music","health_warn","air_warn","food_warn","gear_warn","effect_warn");
    record Position(float x,float y,int size){
        Position {
            x=Float.isFinite(x)?Canvas.clamp(x):0;
            y=Float.isFinite(y)?Canvas.clamp(y):0;
            //#if MC>=1_20_05
            size=Math.clamp(size,50,200);
            //#else
            //$$ size=dev.hyperion.client.Java17.clamp(size,50,200);
            //#endif
        }
        static Position parse(String raw){
            try {
                var parts=raw.split(",");
                if(parts.length==3)return new Position(Float.parseFloat(parts[0]),Float.parseFloat(parts[1]),Integer.parseInt(parts[2]));
            }catch(IllegalArgumentException ignored){}
            return null;
        }
        String serialize(){return x+","+y+","+size;}
    }
    record Box(String key,float x,float y,float w,float h,float zoom){
        float right(){return x+w;}
        float bottom(){return y+h;}
        float centerX(){return x+w*.5f;}
        float centerY(){return y+h*.5f;}
        boolean hit(float mx,float my){
            return mx>=x-2&&mx<=right()+2&&my>=y-2&&my<=bottom()+2;
        }
        Position move(float left,float top,float width,float height,int percent){
            float edge=edge(key);
            return new Position((left-edge)/Math.max(1,width-2*edge-w),(top-edge)/Math.max(1,height-2*edge-h),percent);
        }
    }
    /** Elements from outside Hyperion may touch the edge of the screen, as they do by default. */
    static float edge(String key){return key.equals(HudPlaces.HOTBAR_KEY)||OwnPlaces.KEYS.contains(key)||HudPlaces.external(key)?0:EDGE;}
    private static final List<String> saved=HudPlaces.savedKeys(keys);
    final LinkedHashMap<String,Position> pins=new LinkedHashMap<>();
    final Set<String> hidden=new LinkedHashSet<>();
    final boolean menu;
    /** Places that other mods keep themselves, only while editing. Holds what there is to edit. */
    final Map<String,Object> foreign=new LinkedHashMap<>();
    String picture="";
    private static final int DEFAULT_SHADE=50;
    int shade=DEFAULT_SHADE;
    HudLayout(Appearance a){
        this(a,false);
    }
    HudLayout(Appearance a,boolean menu){
        this.menu=menu;
        if(menu){
            picture=a.extra("menu.image","");
            shade=shade(a);
        }
        for(String key:elements()){
            var pos=Position.parse(a.extra((menu?"menu.place.":"place.")+key,""));
            if(pos!=null)pins.put(key,pos);
            if(menu&&a.extra("menu.hide."+key,"").equals("true")&&!key.equals("edit"))hidden.add(key);
        }
        if(!menu)for(String key:external(a)){
            var pos=Position.parse(a.extra(PLACE+key,""));
            if(pos!=null&&HudPlaces.allowed(key))pins.put(key,pos);
        }
    }
    private static final String PLACE="place.";
    /** Saved places outside the fixed list, including those of mods that are not installed now. */
    private static List<String> external(Appearance a){
        return a.extras(PLACE).stream().map(key->key.substring(PLACE.length())).filter(HudPlaces::external).toList();
    }
    static int shade(Appearance a){
        //#if MC>=1_20_05
        try{return Math.clamp(Integer.parseInt(a.extra("menu.shade",Integer.toString(DEFAULT_SHADE))),0,95);}
        //#else
        //$$ try{return dev.hyperion.client.Java17.clamp(Integer.parseInt(a.extra("menu.shade",Integer.toString(DEFAULT_SHADE))),0,95);}
        //#endif
        catch(NumberFormatException ignored){return DEFAULT_SHADE;}
    }
    HudLayout(HudLayout other){menu=other.menu;restore(other);}
    void restore(HudLayout other){
        pins.clear();pins.putAll(other.pins);hidden.clear();hidden.addAll(other.hidden);
        picture=other.picture;shade=other.shade;
        foreign.clear();foreign.putAll(other.foreign);
    }
    boolean same(HudLayout other){return pins.equals(other.pins)&&foreign.equals(other.foreign);}
    /** Back to the default place and size. */
    void reset(String key){
        if(OwnPlaces.KEYS.contains(key)){
            var standard=OwnPlaces.standard(key);
            if(standard!=null)foreign.replace(key,standard);
        }else pins.remove(key);
    }
    List<String> elements(){return menu?HomeMenu.KEYS:saved;}
    void save(Appearance a){
        if(menu){
            a.extraValue("menu.image",picture.isEmpty()?null:picture);
            a.extraValue("menu.shade",Integer.toString(shade));
        }
        var all=new LinkedHashSet<>(elements());
        if(!menu){
            all.addAll(external(a));
            for(String key:pins.keySet())if(HudPlaces.external(key))all.add(key);
        }
        for(String key:all){
            Position p=pins.get(key);
            a.extraValue((menu?"menu.place.":"place.")+key,p==null?null:p.serialize());
            if(menu)a.extraValue("menu.hide."+key,hidden.contains(key)?"true":null);
        }
    }
    static int limit(String key){return OwnPlaces.KEYS.contains(key)?OwnPlaces.limit(key):200;}
    static int least(String key){return OwnPlaces.KEYS.contains(key)?OwnPlaces.least(key):50;}
    int percent(String key){
        if(OwnPlaces.KEYS.contains(key))return foreign.containsKey(key)?OwnPlaces.size(foreign.get(key)):100;
        return pins.containsKey(key)?pins.get(key).size():100;
    }
    static float scale(Minecraft mc){
        var win=mc.getWindow();
        //#if MC>=1_21_06
        return Math.clamp(Math.min(win.getHeight()/900f,win.getWidth()/1060f),.60f,3.5f)/win.getGuiScale();
        //#elseif MC>=1_20_05
        //$$ return Math.clamp(Math.min(win.getHeight()/900f,win.getWidth()/1060f),.60f,3.5f)/(float)win.getGuiScale();
        //#else
        //$$ return dev.hyperion.client.Java17.clamp(Math.min(win.getHeight()/900f,win.getWidth()/1060f),.60f,3.5f)/(float)win.getGuiScale();
        //#endif
    }
    Box place(String key,float w,float h,float base,float screenW,float screenH,float left,float top){
        Position pin=pins.get(key);
        float edge=edge(key);
        float k=Math.min(base*percent(key)*.01f,Math.min((screenW-edge*2)/w,(screenH-edge*2)/h));
        w*=k;h*=k;
        float tx=Math.max(0,screenW-2*edge-w);
        float ty=Math.max(0,screenH-2*edge-h);
        //#if MC>=1_20_05
        float x=pin==null?Math.clamp(left,edge,tx+edge):edge+pin.x*tx;
        float y=pin==null?Math.clamp(top,edge,ty+edge):edge+pin.y*ty;
        //#else
        //$$ float x=pin==null?dev.hyperion.client.Java17.clamp(left,edge,tx+edge):edge+pin.x*tx;
        //$$ float y=pin==null?dev.hyperion.client.Java17.clamp(top,edge,ty+edge):edge+pin.y*ty;
        //#endif
        return new Box(key,x,y,w,h,k);
    }
}
