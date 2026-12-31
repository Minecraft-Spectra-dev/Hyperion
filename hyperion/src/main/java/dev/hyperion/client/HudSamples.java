package dev.hyperion.client;

import java.util.*;
import dev.hyperion.api.HyperionHud;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import static dev.hyperion.client.HudPlaces.*;

/** Examples that mods provide for their own elements. One that fails is dropped, and the element waits to be captured. */
final class HudSamples {
    private static final int LIMIT=4096;
    private static Map<String,HyperionHud> samples;
    private HudSamples(){}

    private static Map<String,HyperionHud> samples(){
        if(samples!=null)return samples;
        samples=new HashMap<>();
        for(var source:FabricLoader.getInstance().getEntrypointContainers("hyperion:hud",HyperionHud.class)){
            try{
                var hud=source.getEntrypoint();
                String key=hud.id().toString();
                if(!thirdParty(key))throw new IllegalArgumentException("Not an element of a mod: "+key);
                if(samples.putIfAbsent(key,hud)!=null)throw new IllegalArgumentException("Duplicate element: "+key);
            }catch(LinkageError|RuntimeException e){HyperionClient.report(e);}
        }
        return samples;
    }
    private static void drop(String key,Throwable error){
        samples.remove(key);
        HyperionClient.report(error);
    }
    static boolean has(String key){return samples().containsKey(key);}
    /** Null without an example. */
    static String title(String key){
        var hud=samples().get(key);
        if(hud!=null)try{return Objects.requireNonNull(hud.title());}
        catch(LinkageError|RuntimeException e){drop(key,e);}
        return null;
    }
    /** Null without an example. */
    static Area area(String key,int width,int height){
        var hud=samples().get(key);
        if(hud!=null)try{
            int w=hud.width(),h=hud.height();
            if(w<1||h<1||w>LIMIT||h>LIMIT)throw new IllegalArgumentException("Invalid size of "+key+": "+w+" x "+h);
            return new Area(hud.x(width),hud.y(height),w,h);
        }catch(LinkageError|RuntimeException e){drop(key,e);}
        return null;
    }
    static void draw(String key,GuiGraphicsExtractor g){
        var hud=samples().get(key);
        if(hud!=null)try{hud.preview(g);}
        catch(LinkageError|RuntimeException e){drop(key,e);}
    }
}
