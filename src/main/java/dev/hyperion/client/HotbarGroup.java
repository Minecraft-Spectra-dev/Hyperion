//#if MC>=1_21_06
package dev.hyperion.client;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.minecraft.client.Minecraft;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//#elseif MC>=1_21_11
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import static dev.hyperion.client.HudLayout.*;

/** Moves the hotbar and everything stacked on it as one piece. Without a saved position, nothing is touched. */
public final class HotbarGroup {
    static final String KEY=HudPlaces.HOTBAR_KEY;
    /** From the bottom of the screen up to the held item's name. Fixed, so extra rows of hearts do not shift the group. */
    private static final int WIDTH=182,HEIGHT=59;
    //#if MC>=1_21_11
    private static final Set<Identifier> ROOTS=Set.of(VanillaHudElements.HOTBAR,VanillaHudElements.ARMOR_BAR,
    //#else
    //$$ private static final Set<ResourceLocation> ROOTS=Set.of(VanillaHudElements.HOTBAR,VanillaHudElements.ARMOR_BAR,
    //#endif
        VanillaHudElements.HEALTH_BAR,VanillaHudElements.FOOD_BAR,VanillaHudElements.AIR_BAR,
        VanillaHudElements.MOUNT_HEALTH,VanillaHudElements.INFO_BAR,VanillaHudElements.EXPERIENCE_LEVEL,
    //#if MC>=26_03_00
        VanillaHudElements.INFO_BAR_FOREGROUND,VanillaHudElements.HELD_ITEM_TOOLTIP);
    private static final Map<Identifier,Boolean> bars=new HashMap<>();
    //#elseif MC>=1_21_11
        //$$ VanillaHudElements.HELD_ITEM_TOOLTIP);
    //$$ private static final Map<Identifier,Boolean> bars=new HashMap<>();
    //#else
        //$$ VanillaHudElements.HELD_ITEM_TOOLTIP);
    //$$ private static final Map<ResourceLocation,Boolean> bars=new HashMap<>();
    //#endif
    private static boolean hooked;
    private HotbarGroup(){}

    /** Fabric's internals may move; then the group cannot be placed and stays out of the editor. */
    static boolean available(Minecraft mc){return hooked||mc.level==null;}
    static Box box(HudLayout layout,float k,int width,int height){
        return layout.place(KEY,WIDTH/k,HEIGHT/k,1,width/k,height/k,(width/2-WIDTH/2)/k,(height-HEIGHT)/k);
    }
    /** Where the armor bar goes inside the group: at its left edge, 49 above the bottom. */
    static Box armor(Box box,float k){
        return new Box(DetailArmor.ARMOR,box.x(),box.y()+(HEIGHT-49)*box.zoom()/k,0,0,box.zoom()/k);
    }
    static LayoutScreen editor(){
        //#if MC>=26_02_00
        return Minecraft.getInstance().gui.screen() instanceof LayoutScreen screen&&!screen.draft.menu?screen:null;
        //#else
        //$$ return Minecraft.getInstance().screen instanceof LayoutScreen screen&&!screen.draft.menu?screen:null;
        //#endif
    }
    /** The editor draws its own preview of these. */
    //#if MC>=1_21_11
    public static boolean hidden(Identifier layer){
    //#else
    //$$ public static boolean hidden(ResourceLocation layer){
    //#endif
        hooked=true;
        var screen=editor();
        if(screen==null)return false;
        if(screen.selected!=null&&screen.selected.startsWith("minecraft:spectator_")&&
                !screen.draft.pins.containsKey(screen.selected)&&ROOTS.contains(layer))return true;
        String key=DetailArmor.key(layer);
        return key!=null&&screen.draft.foreign.containsKey(key);
    }
    //#if MC>=1_21_11
    static boolean owns(Identifier root,Identifier layer){return ROOTS.contains(root)&&(root.equals(layer)||statusBar(layer));}
    //#else
    //$$ static boolean owns(ResourceLocation root,ResourceLocation layer){return ROOTS.contains(root)&&(root.equals(layer)||statusBar(layer));}
    //#endif
    /** For the elements above. Returns whether a matrix was pushed. */
    //#if MC>=26_01_00
    static boolean push(Identifier root,GuiGraphicsExtractor g){
    //#elseif MC>=1_21_11
    //$$ static boolean push(Identifier root,GuiGraphics g){
    //#else
    //$$ static boolean push(ResourceLocation root,GuiGraphics g){
    //#endif
        if(HyperionClient.hud==null)return false;
        var screen=editor();
        var layout=screen==null?HyperionClient.hud.layout:screen.draft;
        if(!layout.pins.containsKey(KEY))return false;
        if(root.equals(VanillaHudElements.ARMOR_BAR)&&DetailArmor.armorPlaced())return false;
        var mc=Minecraft.getInstance();
        int width=g.guiWidth(),height=g.guiHeight();
        float k=scale(mc),pixel=mc.getWindow().getGuiScale();
        var box=box(layout,k,width,height);
        float zoom=box.zoom();
        // Whole screen pixels keep the sprites sharp.
        float x=Math.round(box.x()*k*pixel)/pixel-zoom*(width/2-WIDTH/2);
        float y=Math.round(box.y()*k*pixel)/pixel-zoom*(height-HEIGHT);
        g.pose().pushMatrix();
        g.pose().translate(x,y);
        g.pose().scale(zoom);
        return true;
    }
    /** Mods also attach unrelated elements to the hotbar just for the drawing order. Those that stack on it register a height. */
    //#if MC>=1_21_11
    private static boolean statusBar(Identifier layer){
        var known=bars.get(layer);
        if(known!=null)return known;
        boolean bar;
        try{HudStatusBarHeightRegistry.getHeight(layer);bar=true;}
        catch(IllegalArgumentException e){bar=false;}
        catch(IllegalStateException e){return false;} // no player yet
        bars.put(layer,bar);
        return bar;
    }
    //#elseif MC>=1_21_08
    //$$ private static boolean statusBar(ResourceLocation layer){
        //$$ var known=bars.get(layer);
        //$$ if(known!=null)return known;
        //$$ boolean bar;
        //$$ try{HudStatusBarHeightRegistry.getHeight(layer);bar=true;}
        //$$ catch(IllegalArgumentException e){bar=false;}
        //$$ catch(IllegalStateException e){return false;} // no player yet
        //$$ bars.put(layer,bar);
        //$$ return bar;
    //$$ }
    //#else
    //$$ private static boolean statusBar(ResourceLocation layer){return false;}
    //#endif
}
//#endif
