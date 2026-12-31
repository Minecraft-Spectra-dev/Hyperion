package dev.hyperion.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class ClientScreen extends Screen {
    ClientScreen(Component title){super(title);}
    @Override public final void render(GuiGraphics g,int x,int y,float delta){
        //#if MC>=1_21_06
        try{drawPage(g,x,y);}finally{LegacyCursor.apply();}
        //#else
        //$$ try{drawBackground(g,x,y,delta);drawPage(g,x,y);g.flush();}finally{LegacyCursor.apply();}
        //#endif
    }
    //#if MC>=1_20_05
    @Override public void removed(){LegacyCursor.clear();super.removed();}
    //#else
    //$$ @Override public void removed(){ClassicBackground.close();LegacyCursor.clear();super.removed();}
    //#endif
    @Override public final boolean keyPressed(int key,int scan,int mods){return keyPressed(new KeyEvent(key,scan,mods));}
    @Override public final boolean keyReleased(int key,int scan,int mods){return keyReleased(new KeyEvent(key,scan,mods));}
    @Override public final boolean charTyped(char c,int mods){return charTyped(new CharacterEvent(c,mods));}
    @Override public final boolean mouseClicked(double x,double y,int button){
        return mouseClicked(new MouseButtonEvent(x,y,button,LegacyKeys.modifiers()),false);
    }
    @Override public final boolean mouseReleased(double x,double y,int button){
        return mouseReleased(new MouseButtonEvent(x,y,button,LegacyKeys.modifiers()));
    }
    @Override public final boolean mouseDragged(double x,double y,int button,double dx,double dy){
        return mouseDragged(new MouseButtonEvent(x,y,button,LegacyKeys.modifiers()),dx,dy);
    }
    public boolean keyPressed(KeyEvent e){return super.keyPressed(e.key(),e.scancode(),e.modifiers());}
    public boolean keyReleased(KeyEvent e){return super.keyReleased(e.key(),e.scancode(),e.modifiers());}
    public boolean charTyped(CharacterEvent e){return super.charTyped(e.codepoint(),e.modifiers());}
    public boolean mouseClicked(MouseButtonEvent e,boolean twice){return super.mouseClicked(e.x(),e.y(),e.button());}
    public boolean mouseReleased(MouseButtonEvent e){return super.mouseReleased(e.x(),e.y(),e.button());}
    public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        return super.mouseDragged(e.x(),e.y(),e.button(),dx,dy);
    }
    //#if MC>=1_20_02
    @Override public final void renderBackground(GuiGraphics g,int x,int y,float delta){
        drawBackground(g,x,y,delta);
    //#else
    //$$ @Override public final void renderBackground(GuiGraphics g){drawBackground(g,0,0,0);
    //#endif
    }
    //#if MC>=1_20_05
    void drawBackground(GuiGraphics g,int x,int y,float delta){super.renderBackground(g,x,y,delta);}
    void panorama(GuiGraphics g,float delta){renderPanorama(g,delta);}
    //#elseif MC>=1_20_02
    //$$ void drawBackground(GuiGraphics g,int x,int y,float delta){super.renderBackground(g,x,y,delta);}
    //$$ void panorama(GuiGraphics g,float delta){dev.hyperion.client.ClassicBackground.panorama(g,this,delta);}
    //#else
    //$$ void drawBackground(GuiGraphics g,int x,int y,float delta){super.renderBackground(g);}
    //$$ void panorama(GuiGraphics g,float delta){dev.hyperion.client.ClassicBackground.panorama(g,this,delta);}
    //#endif
    static boolean visible(AbstractWidget w){return w.visible;}
    static void visible(AbstractWidget w,boolean value){w.visible=value;}
    static void widget(AbstractWidget w,GuiGraphics g,int x,int y,float delta){w.render(g,x,y,delta);}
    static final boolean PREVIEW_TITLE=true;
    boolean hidesInfoHud(){return false;}
    abstract void drawPage(GuiGraphics g,int mx,int my);
}
