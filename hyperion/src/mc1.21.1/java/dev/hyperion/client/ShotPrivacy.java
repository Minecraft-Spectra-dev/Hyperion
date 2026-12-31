package dev.hyperion.client;

import java.lang.invoke.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Privacy handling for 1.21.1, which has no Fabric HUD element filter. Render thread only. */
public final class ShotPrivacy {
    private static final MethodHandle FABRISHOT=fabrishot();
    private static boolean shooting,extracting,toggled,masking;
    private static Runnable pending;
    private ShotPrivacy(){}

    static boolean shooting(){return shooting;}
    /** Screenshots temporarily use F1. Continuous mode filters the HUD while keeping gameplay visible. */
    public static boolean hidesHud(){return extracting||masking;}
    static boolean masking(){return masking;}
    /** Always-on privacy, limited to the interface so that the world is drawn as usual. */
    public static void gui(Minecraft mc,Runnable draw){
        if(extracting||masking||mc.level==null||!HyperionClient.hiding()){draw.run();return;}
        masking=true;
        try{draw.run();}finally{
            masking=false;
        }
    }
    /** Toasts stay readable, as one of them explains why F3 is blocked. */
    public static void toasts(Runnable draw){
        if(shooting)return;
        if(!masking){draw.run();return;}
        masking=false;
        try{draw.run();}finally{masking=true;}
    }
    /** Holds a screenshot back until a clean frame has been drawn. */
    public static boolean defer(Minecraft mc,Runnable capture){
        if(shooting||mc.level==null||!HyperionClient.shotOnly())return false;
        pending=capture;
        return true;
    }
    public static void frame(Minecraft mc,Runnable draw){
        if(shooting){draw.run();return;}
        shooting=pending!=null||HyperionClient.shotOnly()&&fabrishotActive();
        if(!shooting){draw.run();return;}
        try{
            // Without the element filter, hide the whole HUD rather than leak part of it.
            if(!mc.options.hideGui){mc.options.hideGui=true;toggled=true;}
            extracting=true;
            draw.run();
        }finally{
            extracted(mc);
            shooting=false;
        }
    }
    /** The frame is collected; restore F1 before anything else looks at it. */
    public static void extracted(Minecraft mc){
        extracting=false;
        if(toggled){toggled=false;mc.options.hideGui=false;}
    }
    public static void rendered(Minecraft mc){
        if(!shooting||pending==null)return;
        var capture=pending;
        pending=null;
        capture.run();
    }
    private static MethodHandle fabrishot(){
        if(!FabricLoader.getInstance().isModLoaded("fabrishot"))return null;
        try{
            return MethodHandles.publicLookup().findStatic(Class.forName("me.ramidzkh.fabrishot.Fabrishot"),
                "isInCapture",MethodType.methodType(boolean.class));
        }catch(ReflectiveOperationException | LinkageError e){HyperionClient.report(e);return null;}
    }
    private static boolean fabrishotActive(){
        if(FABRISHOT==null)return false;
        try{return (boolean)FABRISHOT.invokeExact();}
        catch(Throwable e){return false;}
    }
}
