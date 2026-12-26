package dev.hyperion.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The panel and every page opened from it. They all sit on the backdrop set under "Appearance". */
abstract class PanelPage extends ClientScreen {
    PanelPage(Component title){super(title);}
    @Override void drawBackground(GuiGraphicsExtractor g,int mx,int my,float delta){
        if(minecraft.level==null)panorama(g,delta);
        if(blurred())extractBlurredBackground(g);
        int alpha=Math.round(255*backdrop()*dimming()/100f);
        if(alpha>0)g.fill(0,0,width,height,alpha<<24|0x060606);
    }
    boolean blurred(){return HyperionClient.preferences.enabled("blur");}
    /** Percent, as chosen by the player. */
    int dimming(){return HyperionClient.preferences.percent("dimming");}
    /** How far the backdrop has faded in, from 0 to 1. */
    float backdrop(){return 1;}
}
