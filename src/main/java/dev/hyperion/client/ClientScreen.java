package dev.hyperion.client;

//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class ClientScreen extends Screen {
    ClientScreen(Component title){super(title);}
    //#if MC>=26_04_00
    @Override public final void extractRenderState(GuiGraphicsExtractor g){
        drawPage(g,g.mouseX(),g.mouseY());
    //#elseif MC>=26_01_00
    //$$ @Override public final void extractRenderState(GuiGraphicsExtractor g,int x,int y,float delta){
        //$$ drawPage(g,x,y);
    //#else
    //$$ @Override public final void render(GuiGraphics g,int x,int y,float delta){
        //$$ drawPage(g,x,y);
    //#endif
    }
    //#if MC>=26_04_00
    @Override public final void extractBackground(GuiGraphicsExtractor g){
        drawBackground(g,g.mouseX(),g.mouseY(),g.deltaTracker().getGameTimeDeltaPartialTick(false));
    //#elseif MC>=26_01_00
    //$$ @Override public final void extractBackground(GuiGraphicsExtractor g,int x,int y,float delta){
        //$$ drawBackground(g,x,y,delta);
    //#else
    //$$ @Override public final void renderBackground(GuiGraphics g,int x,int y,float delta){
        //$$ drawBackground(g,x,y,delta);
    //#endif
    }
    //#if MC>=26_04_00
    void drawBackground(GuiGraphicsExtractor g,int x,int y,float delta){super.extractBackground(g);}
    void panorama(GuiGraphicsExtractor g,float delta){extractPanorama(g);}
    static boolean visible(AbstractWidget w){return w.isVisible();}
    static void visible(AbstractWidget w,boolean value){w.setVisible(value);}
    static void widget(AbstractWidget w,GuiGraphicsExtractor g,int x,int y,float delta){w.extractRenderState(g);}
    static final int PREVIEW_TITLE=1;
    //#elseif MC>=26_01_00
    //$$ void drawBackground(GuiGraphicsExtractor g,int x,int y,float delta){super.extractBackground(g,x,y,delta);}
    //$$ void panorama(GuiGraphicsExtractor g,float delta){extractPanorama(g,delta);}
    //$$ static boolean visible(AbstractWidget w){return w.visible;}
    //$$ static void visible(AbstractWidget w,boolean value){w.visible=value;}
    //$$ static void widget(AbstractWidget w,GuiGraphicsExtractor g,int x,int y,float delta){w.extractRenderState(g,x,y,delta);}
    //$$ static final boolean PREVIEW_TITLE=true;
    //#else
    //$$ void drawBackground(GuiGraphics g,int x,int y,float delta){super.renderBackground(g,x,y,delta);}
    //$$ void panorama(GuiGraphics g,float delta){renderPanorama(g,delta);}
    //$$ static boolean visible(AbstractWidget w){return w.visible;}
    //$$ static void visible(AbstractWidget w,boolean value){w.visible=value;}
    //$$ static void widget(AbstractWidget w,GuiGraphics g,int x,int y,float delta){w.render(g,x,y,delta);}
    //$$ static final boolean PREVIEW_TITLE=true;
    //#endif
    boolean hidesInfoHud(){return false;}
    //#if MC>=26_01_00
    abstract void drawPage(GuiGraphicsExtractor g,int mx,int my);
    //#else
    //$$ abstract void drawPage(GuiGraphics g,int mx,int my);
    //#endif
}
