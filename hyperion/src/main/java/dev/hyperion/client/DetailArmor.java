package dev.hyperion.client;

import java.lang.reflect.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import static dev.hyperion.client.HudLayout.*;

/** Detail Armor Bar Reconstructed keeps its own placements. They are edited there, never copied into our settings. */
final class DetailArmor {
    static final String KEY="detail_durability";
    static final Identifier LAYER=Identifier.fromNamespaceAndPath("detailab","durability_hud");
    /** The mod's own editor goes up to 300%. */
    static final int LIMIT=300;
    private static boolean unavailable=!FabricLoader.getInstance().isModLoaded("detailabreconst");
    private static Api api;
    private DetailArmor(){}

    private record Api(Method config,Method options,Method save,Field enabled,Field hud,Field armor,Object standard,
            Method anchor,Method scale,Method at,Method resolve,Method x,Method y,Method width,Method height,
            Method previewWidth,Method previewHeight,Method preview){
        static Api load() throws ReflectiveOperationException {
            var config=type("com.redlimerl.detailab.config.DetailArmorBarConfig");
            var options=type("com.redlimerl.detailab.config.DetailArmorBarConfig$Options");
            var place=type("dev.eclipseui.api.hud.HudPlacement");
            var area=type("dev.eclipseui.util.Dim2i");
            var view=type("com.redlimerl.detailab.render.DurabilityHud");
            var hud=options.getField("durabilityHudPlacement");
            return new Api(type("com.redlimerl.detailab.DetailArmorBar").getMethod("getConfig"),
                config.getMethod("getOptions"),config.getMethod("save"),
                options.getField("toggleDurabilityOverlay"),hud,options.getField("armorBarPlacement"),
                hud.get(options.getField("DEFAULT").get(null)),
                place.getMethod("anchor"),place.getMethod("scale"),
                place.getMethod("at",int.class,int.class,int.class,int.class,int.class,int.class,float.class),
                place.getMethod("resolve",int.class,int.class,int.class,int.class),
                area.getMethod("x"),area.getMethod("y"),area.getMethod("width"),area.getMethod("height"),
                view.getMethod("getPreviewWidth"),view.getMethod("getPreviewHeight"),
                view.getMethod("renderPreview",GuiGraphicsExtractor.class));
        }
        private static Class<?> type(String name) throws ClassNotFoundException {
            return Class.forName(name,true,DetailArmor.class.getClassLoader());
        }
        Object current() throws ReflectiveOperationException {return options.invoke(config.invoke(null));}
    }
    private interface Call<T>{T run(Api api) throws ReflectiveOperationException;}
    private static <T> T call(T fallback,Call<T> action){
        if(unavailable)return fallback;
        try{
            if(api==null)api=Api.load();
            return action.run(api);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){
            unavailable=true;HyperionClient.report(e);
            return fallback;
        }
    }

    /** Null while the durability HUD is off or cannot be read. */
    static Object placement(){
        return call(null,a->{
            var options=a.current();
            return a.enabled.getBoolean(options)?a.hud.get(options):null;
        });
    }
    static Object standard(){return call(null,Api::standard);}
    /** Once the armor bar is anchored to the screen in the mod's own editor, it no longer belongs to the hotbar. */
    static boolean armorPlaced(){
        return call(false,a->!((Enum<?>)a.anchor.invoke(a.armor.get(a.current()))).name().equals("AUTO"));
    }
    static int percent(Object placement){
        return call(100,a->Math.round((float)a.scale.invoke(placement)*100));
    }
    static Box box(Object placement,float k,int width,int height){
        return call(null,a->{
            var area=a.resolve.invoke(placement,width,height,a.previewWidth.invoke(null),a.previewHeight.invoke(null));
            return new Box(KEY,(int)a.x.invoke(area)/k,(int)a.y.invoke(area)/k,
                (int)a.width.invoke(area)/k,(int)a.height.invoke(area)/k,(float)a.scale.invoke(placement)/k);
        });
    }
    static Object move(Object placement,float left,float top,float k,int width,int height,int percent){
        return call(placement,a->{
            float scale=percent(placement)==percent?(float)a.scale.invoke(placement):percent*.01f;
            return a.at.invoke(null,Math.round(left*k),Math.round(top*k),width,height,
                a.previewWidth.invoke(null),a.previewHeight.invoke(null),scale);
        });
    }
    static void draw(Canvas c,Box box){
        c.translate(box.x(),box.y());
        try{
            c.g.pose().scale(box.zoom());
            call(null,a->a.preview.invoke(null,c.g));
        }finally{c.restore();}
    }
    static boolean save(Object placement){
        return call(false,a->{
            a.hud.set(a.current(),placement);
            a.save.invoke(a.config.invoke(null));
            return true;
        });
    }
}
