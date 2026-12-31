package dev.hyperion.client;

//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.network.chat.Component;

/** The panel and every page opened from it. They all sit on the backdrop set under "Appearance". */
abstract class PanelPage extends ClientScreen {
    PanelPage(Component title){super(title);}
    //#if MC>=26_01_00
    @Override void drawBackground(GuiGraphicsExtractor g,int mx,int my,float delta){
    //#else
    //$$ @Override void drawBackground(GuiGraphics g,int mx,int my,float delta){
    //#endif
        if(minecraft.level==null)panorama(g,delta);
        //#if MC>=26_01_00
        if(blurred())extractBlurredBackground(g);
        //#elseif MC>=1_21_06
        //$$ if(blurred())renderBlurredBackground(g);
        //#elseif MC>=1_21_02
        //$$ if(blurred())renderBlurredBackground();
        //#elseif MC>=1_20_05
        //$$ if(blurred())renderBlurredBackground(delta);
        //#else
        //$$ if(blurred())ClassicBackground.blur(g,delta);
        //#endif
        int alpha=Math.round(255*backdrop()*dimming()/100f);
        if(alpha>0)g.fill(0,0,width,height,alpha<<24|0x060606);
    }
    boolean blurred(){return HyperionClient.preferences.enabled("blur");}
    /** Percent, as chosen by the player. */
    int dimming(){return HyperionClient.preferences.percent("dimming");}
    /** How far the backdrop has faded in, from 0 to 1. */
    float backdrop(){return 1;}
}
