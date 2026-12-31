package dev.hyperion.client;

import java.util.*;
//#if MC>=26_02_00
import net.minecraft.client.gui.Hud;
//#else
//$$ import net.minecraft.client.gui.Gui;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import static dev.hyperion.client.HudLayout.*;
import static dev.hyperion.client.HudPlaces.*;
import static net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.*;

/** Examples for layers which have never rendered. All dimensions here are GUI pixels. */
final class HudPreview {
    enum CaptureState { LIVE, CAPTURED, MEASURED, WAITING }
    private HudPreview(){}
    static CaptureState captureState(String key){
        if(live(key))return CaptureState.LIVE;
        if(HudSnapshot.has(key))return CaptureState.CAPTURED;
        return measured(key)==null?CaptureState.WAITING:CaptureState.MEASURED;
    }
    static String captureLabel(String key){
        return captureLabel(captureState(key));
    }
    static String captureLabel(CaptureState state){
        return UiLang.tr(switch(state){
            case LIVE -> "layout.capture.live";
            case CAPTURED -> "layout.capture.captured";
            case MEASURED -> "layout.capture.measured";
            case WAITING -> "layout.capture.waiting";
        });
    }
    static List<Box> layers(Canvas c,HudLayout draft,float k,int width,int height,String selected){
        var list=new ArrayList<Box>();
        int slot=0;
        for(String key:registered()){
            var area=measured(key);
            if(area==null){
                area=example(key,width,height);
                if(area==null){
                    if(HudPlaces.thirdParty(key))area=new Area(width/2f-112,height/2f-36,224,72);
                    else{
                        int bottom=width<430?85:55,rows=Math.max(1,(height-bottom-36)/27);
                        area=new Area(8+slot/rows*116,Math.max(8,height-bottom-(slot%rows)*27),110,22);
                        slot++;
                    }
                }
            }
            list.add(box(draft,key,area,k,width,height));
        }
        list.sort(Comparator.comparingDouble(b->-b.w()*b.h()));
        for(var b:list)if(!b.key().equals(selected)&&visible(b,draft,selected,width,height))draw(c,b,k,false);
        if(HotbarGroup.available(net.minecraft.client.Minecraft.getInstance())){
            var group=HotbarGroup.box(draft,k,width,height);
            hotbar(c,group,k,draft,selected);
            list.add(group);
            if(DetailArmor.automatic(draft.foreign.get(DetailArmor.ARMOR)))DetailArmor.draw(c,HotbarGroup.armor(group,k));
        }
        return list;
    }
    static boolean visible(Box b,HudLayout draft,String selected,int width,int height){
        String key=b.key();
        if(key.equals(selected)||live(key))return true;
        if(HudPlaces.thirdParty(key))return HudSnapshot.has(key);
        if(draft.pins.containsKey(key))return true;
        return switch(key){
            case "minecraft:spectator_menu","minecraft:spectator_tooltip" -> false;
            case "minecraft:demo_timer" -> measured(key)!=null;
            case "minecraft:player_list" -> height>=300||measured(key)!=null;
            case "minecraft:title_and_subtitle" -> height>=300&&width>=480||measured(key)!=null;
            default -> true;
        };
    }
    static void draw(Canvas c,Box b,float k,boolean selected){
        //#if MC>=26_01_00
        if(live(b.key())||HudSnapshot.draw(b,k))return;
        //#else
        //$$ if(live(b.key())||HudSnapshot.draw(c,b,k))return;
        //#endif
        if(HudPlaces.thirdParty(b.key())){
            if(selected)pending(c,b,k);
            return;
        }
        float w=b.w()*k/b.zoom(),h=b.h()*k/b.zoom();
        var sample=example(b.key(),0,0);
        float sw=sample==null?110:sample.w(),sh=sample==null?22:sample.h();
        c.translate(b.x(),b.y());
        try{
            c.g.pose().scale(b.zoom()/k);
            float fit=Math.min(w/sw,h/sh);
            c.g.pose().translate((w-sw*fit)/2,(h-sh*fit)/2).scale(fit);
            paint(c,b.key(),(int)sw,(int)sh);
        }finally{c.restore();}
    }
    /** An uncaptured mod layer stays selectable without showing a fabricated copy of its UI. */
    private static void pending(Canvas c,Box b,float k){
        float w=b.w()*k/b.zoom(),h=b.h()*k/b.zoom();
        boolean waiting=measured(b.key())==null;
        int accent=waiting?HyperionClient.preferences.hue().rgb:Canvas.WARM;
        c.translate(b.x(),b.y());
        try{
            c.g.pose().scale(b.zoom()/k);
            c.sliced("hudBg",0,0,w,h,10,0x171a1c,.96f);
            c.sliced("hudRim",0,0,w,h,10,accent,.34f);
            c.icon(waiting?"clock":"info",27,h/2,19,accent);
            c.bounded(title(b.key()),45,22,14,true,Canvas.BODY,w-58);
            c.bounded(tr(waiting?"hyperion.layout.capture.waiting_detail":"hyperion.layout.capture.measured_detail"),
                45,43,12,false,waiting?Canvas.SUB:Canvas.WARM,w-58);
            c.bounded(b.key(),45,61,10,false,Canvas.SUB,w-58);
        }finally{c.restore();}
    }
    private static Area example(String key,int w,int h){
        return switch(key){
            case "minecraft:boss_bar" -> new Area(w/2-91,3,182,14);
            //#if MC>=26_01_00
            case "minecraft:mob_effects" -> new Area(w-74,1,73,24);
            //#else
            //$$ case "minecraft:status_effects" -> new Area(w-74,1,73,24);
            //#endif
            case "minecraft:scoreboard" -> new Area(w-88,h/2-20,86,39);
            case "minecraft:subtitles" -> new Area(w-94,h-54,92,22);
            case "minecraft:title_and_subtitle" -> new Area(w/2-96,h/2-37,192,66);
            case "minecraft:overlay_message" -> new Area(w/2-60,h-73,120,11);
            case "minecraft:player_list" -> new Area(w/2-55,21,110,31);
            case "minecraft:spectator_menu" -> new Area(w/2-91,h-23,182,22);
            case "minecraft:spectator_tooltip" -> new Area(w/2-70,h-37,140,11);
            case "minecraft:demo_timer" -> new Area(w-111,30,108,11);
            default -> null;
        };
    }
    private static void sprite(Canvas c,String id,int x,int y,int w,int h){
        //#if MC>=1_21_11
        c.g.blitSprite(GuiDraw.TEXTURED,Identifier.withDefaultNamespace(id),x,y,w,h);
        //#else
        //$$ c.g.blitSprite(GuiDraw.TEXTURED,ResourceLocation.withDefaultNamespace(id),x,y,w,h);
        //#endif
    }
    private static void progress(Canvas c,String bar,int y,int fill){
        sprite(c,bar+"_background",0,y,182,5);
        //#if MC>=1_21_11
        c.g.blitSprite(GuiDraw.TEXTURED,Identifier.withDefaultNamespace(bar+"_progress"),182,5,0,0,0,y,fill,5);
        //#else
        //$$ c.g.blitSprite(GuiDraw.TEXTURED,ResourceLocation.withDefaultNamespace(bar+"_progress"),182,5,0,0,0,y,fill,5);
        //#endif
    }
    private static void center(Canvas c,String s,int mid,int y,int width,float size,int color){
        float scale=Math.min(size,width/(float)Math.max(1,c.fallback.width(s)));
        c.translate(mid,y);
        c.g.pose().scale(scale);
        //#if MC>=26_01_00
        c.g.centeredText(c.fallback,s,0,0,color);
        //#else
        //$$ c.g.drawCenteredString(c.fallback,s,0,0,color);
        //#endif
        c.restore();
    }
    private static String tr(String key){return Component.translatable(key).getString();}
    private static void paint(Canvas c,String key,int w,int h){
        switch(key){
            case "minecraft:boss_bar" -> {
                center(c,tr("entity.minecraft.ender_dragon"),91,0,176,1,-1);
                progress(c,"boss_bar/purple",9,127);
            }
            //#if MC>=26_01_00
            case "minecraft:mob_effects" -> {
            //#else
            //$$ case "minecraft:status_effects" -> {
            //#endif
                int x=0;
                for(var effect:List.of(MobEffects.SPEED,MobEffects.STRENGTH,MobEffects.REGENERATION)){
                    sprite(c,"hud/effect_background",x,0,24,24);
                    //#if MC>=26_02_00
                    c.g.blitSprite(GuiDraw.TEXTURED,Hud.getMobEffectSprite(effect),x+3,3,18,18);
                    //#else
                    //$$ c.g.blitSprite(GuiDraw.TEXTURED,Gui.getMobEffectSprite(effect),x+3,3,18,18);
                    //#endif
                    x+=24;
                }
            }
            case "minecraft:title_and_subtitle" -> {
                center(c,"Hyperion",w/2,0,w-4,4,-1);
                center(c,tr("biome.minecraft.cherry_grove"),w/2,46,w-4,2,0xffffe58a);
            }
            case "minecraft:overlay_message" -> center(c,Component.translatable("record.nowPlaying","C418 - Cat").getString(),w/2,1,w-2,1,0xffa0f2c5);
            case "minecraft:demo_timer" -> center(c,Component.translatable("demo.remainingTime","04:32").getString(),w/2,1,w-2,1,-1);
            case "minecraft:spectator_tooltip" -> center(c,tr("spectatorMenu.teleport"),w/2,1,w-2,1,-1);
            case "minecraft:spectator_menu" -> {
                sprite(c,"hud/hotbar",0,0,w,h);
                sprite(c,"spectator/teleport_to_player",3,3,16,16);
                sprite(c,"spectator/teleport_to_team",23,3,16,16);
                sprite(c,"spectator/close",163,3,16,16);
            }
            case "minecraft:player_list","minecraft:scoreboard" -> {
                boolean board=key.endsWith("scoreboard");
                c.g.fill(0,0,w,h,0x86000000);
                if(board){
                    c.g.fill(0,0,w,10,0x88000000);
                    center(c,title(key),w/2,1,w-6,1,0xffffd66b);
                }
                int n=0;
                for(String name:List.of("Alex","Steve","Ari")){
                    int y=(board?11:2)+9*n;
                    if(!board)c.g.fill(2,y-1,w-2,y+7,0x30ffffff);
                    //#if MC>=26_01_00
                    c.g.text(c.fallback,name,4,y,-1);
                    if(board)c.g.text(c.fallback,Integer.toString(24-n*7),w-16,y,0xffff6868);
                    //#else
                    //$$ c.g.drawString(c.fallback,name,4,y,-1);
                    //$$ if(board)c.g.drawString(c.fallback,Integer.toString(24-n*7),w-16,y,0xffff6868);
                    //#endif
                    else for(int i=0;i<5;i++)c.g.fill(w-13+i*2,y+6-i,w-12+i*2,y+7,i<5-n?0xff82ea72:0xff353535);
                    n++;
                }
            }
            case "minecraft:subtitles" -> {
                c.g.fill(0,0,w,10,0x96000000);
                c.g.fill(0,11,w,h,0x96000000);
                center(c,tr("subtitles.block.water.ambient")+"  >",w/2,1,w-4,1,-1);
                center(c,"<  "+tr("subtitles.block.generic.footsteps"),w/2,12,w-4,1,0xffcccccc);
            }
            default -> sampleMod(c,key);
        }
    }
    private static void sampleMod(Canvas c,String key){
        //#if MC>=1_21_11
        var id=Identifier.parse(key);
        //#else
        //$$ var id=ResourceLocation.parse(key);
        //#endif
        String path=id.getPath();
        int accent=HyperionClient.preferences.hue().rgb;
        boolean time=path.contains("clock")||path.contains("time");
        boolean armor=path.contains("armor")||path.contains("durab");
        boolean fps=path.contains("fps");
        c.g.pose().scale(.5f);
        c.sliced("hudBg",0,0,220,44,9,0x161616,.91f);
        c.icon(time?"clock":armor?"shield":fps?"gauge":"layers",22,21,22,accent);
        c.bounded(path.replace('_',' ').replace('/',' '),42,15,15,true,Canvas.BODY,108);
        c.right(time?"12:30":fps?"120":"72%",208,15,14,true,accent);
        c.rail(42,30,166,4,Canvas.WHITE,.2f);
        c.rail(42,30,120,4,accent,1);
    }
    static void hotbar(Canvas c,Box b,float k,HudLayout draft,String selected){
        if(selected!=null&&selected.startsWith("minecraft:spectator_")&&!draft.pins.containsKey(selected))return;
        c.translate(b.x(),b.y());
        try{
            c.g.pose().scale(b.zoom()/k);
            if(!barVisible(HOTBAR)){
                sprite(c,"hud/hotbar",0,37,182,22);
                sprite(c,"hud/hotbar_selection",-1,36,24,23);
                int x=3;
                for(var item:List.of(Items.DIAMOND_SWORD,Items.DIAMOND_PICKAXE,Items.BOW,Items.GOLDEN_APPLE,Items.TORCH)){
                    // Items have no components until the first world since the game started.
                    //#if MC>=26_01_00
                    if(BuiltInRegistries.ITEM.wrapAsHolder(item).areComponentsBound())c.g.fakeItem(item.getDefaultInstance(),x,40);
                    //#else
                    //$$ c.g.renderItem(item.getDefaultInstance(),x,40);
                    //#endif
                    x+=20;
                }
            }
            if(!barVisible(INFO_BAR))progress(c,"hud/experience_bar",30,83);
            if(!barVisible(EXPERIENCE_LEVEL))center(c,"24",91,24,24,1,0xff80ff20);
            boolean armor=!barVisible(ARMOR_BAR)&&!draft.foreign.containsKey(DetailArmor.ARMOR);
            for(int n=0;n<10;n++){
                int x=n*8;
                if(!barVisible(HEALTH_BAR)){
                    sprite(c,"hud/heart/container",x,20,9,9);
                    if(n<9)sprite(c,n==8?"hud/heart/half":"hud/heart/full",x,20,9,9);
                }
                if(!barVisible(FOOD_BAR)&&!barVisible(MOUNT_HEALTH)){
                    sprite(c,"hud/food_empty",173-x,20,9,9);
                    if(n<8)sprite(c,"hud/food_full",173-x,20,9,9);
                }
                if(armor)sprite(c,n<7?"hud/armor_full":"hud/armor_empty",x,10,9,9);
                if(!barVisible(AIR_BAR)&&!barVisible(MOUNT_HEALTH)&&n<6)sprite(c,"hud/air",173-x,10,9,9);
            }
        }finally{c.restore();}
    }
}
