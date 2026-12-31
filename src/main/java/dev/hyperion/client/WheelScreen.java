package dev.hyperion.client;

import net.minecraft.client.Minecraft;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.screens.Screen;
//#if MC>=1_21_09
import net.minecraft.client.input.*;
//#endif
import net.minecraft.network.chat.Component;
import java.util.List;
import static com.mojang.blaze3d.platform.InputConstants.*;
import static dev.hyperion.client.Canvas.*;

final class WheelScreen extends ClientScreen {
    final PanelScreen panel;
    final List<PanelScreen.Item> items;
    final int pages;
    private final float[] hot=new float[8];
    private final long start=System.nanoTime();
    private long last=start;
    private int page,hover=-1;
    private boolean finished;
    float scale;
    WheelScreen(Minecraft mc){
        super(Component.literal(UiLang.tr("bind.wheel")));
        panel=new PanelScreen(null,mc);
        items=panel.favoriteItems();
        pages=Math.max(1,(items.size()+7)/8);
    }
    @Override protected void init(){
        scale=Math.min(Math.min(width,height)/512f,HudLayout.scale(minecraft)*1.2f);
    }
    @Override public boolean isPauseScreen(){return false;}
    //#if MC>=26_01_00
    @Override void drawBackground(GuiGraphicsExtractor g,int mx,int my,float delta){
    //#else
    //$$ @Override void drawBackground(GuiGraphics g,int mx,int my,float delta){
    //#endif
        g.fill(0,0,width,height,0x5a000000);
    }
    private int count(){return Math.min(8,items.size()-page*8);}
    int index(double mx,double my){
        double x=(mx-width*.5)/scale,y=(my-height*.5)/scale;
        if(Math.hypot(x,y)<85||count()==0)return -1;
        double angle=Math.atan2(x,-y);
        return Math.floorMod((int)Math.round(angle*count()/(2*Math.PI)),count());
    }
    //#if MC>=26_01_00
    @Override void drawPage(GuiGraphicsExtractor g,int mx,int my){
    //#else
    //$$ @Override void drawPage(GuiGraphics g,int mx,int my){
    //#endif
        long now=System.nanoTime();
        boolean motion=panel.appearance.enabled("motion");
        //#if MC>=1_20_05
        float dt=Math.clamp((now-last)*1e-9f,0,.1f);last=now;
        //#else
        //$$ float dt=dev.hyperion.client.Java17.clamp((now-last)*1e-9f,0,.1f);last=now;
        //#endif
        float ease=motion?PanelScreen.bezier((now-start)/178_000_000f):1;
        var c=new Canvas(g,font);
        c.alpha=ease;
        c.translate(width/2f,height/2f);
        //#if MC>=1_21_06
        c.g.pose().scale(scale*(.91f+.09f*ease));
        //#else
        //$$ LegacyPose.of(c.g).scale(scale*(.91f+.09f*ease));
        //#endif
        int accent=panel.appearance.hue().rgb;
        hover=index(mx,my);
        c.icon("wheelRing",0,0,311,WHITE,.32f);
        c.icon("wheelCore",0,0,176,WHITE);
        var selected=hover>=0?items.get(page*8+hover):null;
        c.icon(selected==null?"wheel":panel.icon(selected),0,-24,27,accent);
        String title=selected!=null?selected.name():UiLang.tr(items.isEmpty()?"panel.empty":"bind.wheel");
        c.centered(title,0,8,16,true,BODY,134);
        c.centered(pages>1?(page+1)+" / "+pages:selected==null?"Hyperion":panel.actionLabel(selected),0,34,13,true,SUB,116);
        for(int i=0;i<count();i++){
            double angle=i*2*Math.PI/count();
            var t=items.get(page*8+i);
            boolean active=hover==i;
            hot[i]+=( (active?1:0)-hot[i])*(motion?1-(float)Math.exp(-24*dt):1);
            float u=hot[i],r=160+u*6;
            c.translate((float)Math.sin(angle)*r,-(float)Math.cos(angle)*r);
            //#if MC>=1_21_06
            c.g.pose().scale(1+u*.055f);
            //#else
            //$$ LegacyPose.of(c.g).scale(1+u*.055f);
            //#endif
            c.draw("slot",-59,-53,118,106);
            c.draw("slotMask",-47,-41,94,82,accent,u*.22f);
            c.draw("slotFocus",-47,-41,94,82,accent,u);
            c.icon(panel.icon(t),0,-16,23,blend(accent,WHITE,u*.65f));
            String name=switch(t.key()){
                case "fps"->UiLang.tr("wheel.fps");
                case "privacy"->UiLang.tr("wheel.privacy");
                case "gear_warn"->UiLang.tr("wheel.gear");
                case "effect_warn"->UiLang.tr("wheel.effects");
                case "modern_text"->UiLang.tr("wheel.text");
                case Catalog.VOX->"VoxLumen";
                default->t.name();
            };
            c.centered(name,0,9,14,true,BODY,82);
            Object v=panel.read(t);
            if(v instanceof Boolean b)c.rail(-9,26,18,4,b?MINT:0x797979,1);
            else c.center(c.fit(panel.shortcut(t)?panel.actionLabel(t):panel.value(t,v),12,true,80),0,28,12,true,SUB);
            c.restore();
        }
        c.restore();ModernText.flush();
    }
    private void commit(){
        //#if MC>=26_02_00
        if(finished||minecraft.gui.screen()!=this)return;
        //#else
        //$$ if(finished||minecraft.screen!=this)return;
        //#endif
        finished=true;
        //#if MC>=26_02_00
        minecraft.gui.setScreen(null);
        //#else
        //$$ minecraft.setScreen(null);
        //#endif
        if(hover>=0&&hover<count()){
            try{panel.wheelAction(items.get(page*8+hover));}
            catch(RuntimeException|LinkageError ex){HyperionClient.report(ex);}
        }
    }
    @Override public boolean keyReleased(KeyEvent e){
        //#if MC>=1_21_09
        if(HyperionClient.wheel.matches(e)){commit();return true;}
        //#else
        //$$ if(HyperionClient.wheel.matches(e.key(),e.scancode())){commit();return true;}
        //#endif
        return super.keyReleased(e);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){
        //#if MC>=1_21_09
        if(HyperionClient.wheel.matchesMouse(e)){hover=index(e.x(),e.y());commit();return true;}
        //#else
        //$$ if(HyperionClient.wheel.matchesMouse(e.button())){hover=index(e.x(),e.y());commit();return true;}
        //#endif
        return super.mouseReleased(e);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean twice){
        if(e.button()==MOUSE_BUTTON_RIGHT)onClose();
        else if(e.button()==MOUSE_BUTTON_LEFT){
            hover=index(e.x(),e.y());
            //#if MC>=26_02_00
            if(items.isEmpty()){finished=true;minecraft.gui.setScreen(panel);panel.select(PanelScreen.SAVED);}
            //#else
            //$$ if(items.isEmpty()){finished=true;minecraft.setScreen(panel);panel.select(PanelScreen.SAVED);}
            //#endif
            else commit();
        }
        return true;
    }
    //#if MC>=1_20_02
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
    //#else
    //$$ @Override public boolean mouseScrolled(double x,double y,double dy){
    //#endif
        if(dy!=0)page=Math.floorMod(page+(dy>0?-1:1),pages);
        hover=-1;return true;
    }
    @Override public void tick(){
        if(!minecraft.isWindowActive()||minecraft.player==null||minecraft.player.isDeadOrDying())onClose();
    }
    @Override public void onClose(){
        finished=true;
        //#if MC>=26_02_00
        if(minecraft.gui.screen()==this)minecraft.gui.setScreen(null);
        //#else
        //$$ if(minecraft.screen==this)minecraft.setScreen(null);
        //#endif
    }
}
