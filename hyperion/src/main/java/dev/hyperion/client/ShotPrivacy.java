package dev.hyperion.client;

import java.lang.invoke.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.resources.Identifier;

/** Keeps everything but the vanilla HUD out of sight, all the time or only in screenshots. Render thread only. */
public final class ShotPrivacy {
    /** Vanilla elements that stay in both modes. Anything else is hidden. */
    static final Set<Identifier> KEPT=Set.of(VanillaHudElements.MISC_OVERLAYS,VanillaHudElements.CROSSHAIR,
        VanillaHudElements.SPECTATOR_MENU,VanillaHudElements.HOTBAR,VanillaHudElements.ARMOR_BAR,
        VanillaHudElements.HEALTH_BAR,VanillaHudElements.FOOD_BAR,VanillaHudElements.AIR_BAR,
        VanillaHudElements.MOUNT_HEALTH,VanillaHudElements.INFO_BAR,VanillaHudElements.EXPERIENCE_LEVEL,
        VanillaHudElements.INFO_BAR_FOREGROUND,VanillaHudElements.HELD_ITEM_TOOLTIP,
        VanillaHudElements.SPECTATOR_TOOLTIP,VanillaHudElements.MOB_EFFECTS,VanillaHudElements.SLEEP,
        VanillaHudElements.DEMO_TIMER,VanillaHudElements.SUBTITLES);
    private static final MethodHandle FABRISHOT=fabrishot();
    static final Identifier OWN=Identifier.fromNamespaceAndPath("hyperion","information");
    private static boolean pending,panorama,shooting,extracting,toggled,gate,missing,masking,covered;
    private ShotPrivacy(){}

    static boolean shooting(){return shooting;}
    /** Reads as F1 to other mods. The vanilla HUD checks its own field instead.
     *  A screenshot also hides toasts, name tags and the block outline; always-on privacy keeps those for play. */
    public static boolean hidesHud(){return extracting||masking;}
    static boolean masking(){return masking;}
    /** Always-on privacy, limited to the interface so that the world is drawn as usual. */
    public static void gui(Minecraft mc,Runnable draw){
        if(extracting||masking||mc.level==null||!HyperionClient.hiding()){draw.run();return;}
        // As with screenshots: no element filter, no HUD.
        covered=missing&&!mc.gui.hud.isHidden();
        if(covered)mc.gui.hud.toggle();
        masking=true;
        try{draw.run();}finally{
            masking=false;
            if(covered){covered=false;mc.gui.hud.toggle();}
        }
    }
    /** Toasts stay readable, as one of them explains why F3 is blocked. */
    public static void toasts(Runnable draw){
        if(!masking){draw.run();return;}
        var hud=Minecraft.getInstance().gui.hud;
        masking=false;
        if(covered)hud.toggle();
        try{draw.run();}finally{
            if(covered)hud.toggle();
            masking=true;
        }
    }
    /** Runs with our own element. The filter sees every element first, so by now it has been called or is not there. */
    static void verify(){
        if(gate||missing)return;
        missing=true;
        System.getLogger("Hyperion").log(System.Logger.Level.WARNING,
            "Fabric's HUD internals have changed. Privacy mode hides the whole HUD instead of other mods' elements only.");
    }

    /** Holds a screenshot back until a clean frame has been drawn. */
    public static boolean defer(Minecraft mc,boolean full){
        if(shooting||mc.level==null||!HyperionClient.shotOnly())return false;
        pending=true;panorama=full;
        return true;
    }
    public static void frame(Minecraft mc,Runnable draw){
        if(shooting){draw.run();return;}
        shooting=pending||HyperionClient.shotOnly()&&fabrishotActive();
        if(!shooting){draw.run();return;}
        try{
            // Without the element filter, hide the whole HUD rather than leak part of it.
            if(!gate&&!mc.gui.hud.isHidden()){mc.gui.hud.toggle();toggled=true;}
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
        if(toggled){toggled=false;mc.gui.hud.toggle();}
    }
    public static void rendered(Minecraft mc){
        if(!shooting||!pending)return;
        pending=false;
        Screenshot.grab(mc,panorama);
    }
    /** Called for every element of every frame, which also proves that the filter is in place. */
    public static boolean blocked(Identifier root,Identifier layer){
        gate=true;
        if(!hidesHud()||masking&&OWN.equals(layer))return false;
        return !(root.equals(layer)&&KEPT.contains(root));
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
