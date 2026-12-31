package dev.hyperion.client;

import net.minecraft.client.Minecraft;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.OptionsRenderState;
//#endif

/** Sample panel drafts on the client thread. The gamma override never changes the player's own setting. */
public final class GameAssist {
    private GameAssist(){}
    private static int gamma=-1;

    public static boolean enabled(String key){
        var a=HyperionClient.preferences;
        return a!=null&&a.enabled(key);
    }
    //#if MC>=26_02_00
    public static void extract(OptionsRenderState options){
        gamma=Minecraft.getInstance().gui.screen() instanceof PanelScreen panel&&panel.adjustingGamma()
    //#elseif MC>=26_01_00
    //$$ public static void extract(OptionsRenderState options){
        //$$ gamma=Minecraft.getInstance().screen instanceof PanelScreen panel&&panel.adjustingGamma()
    //#else
    //$$ public static void extract(){
        //$$ gamma=Minecraft.getInstance().screen instanceof PanelScreen panel&&panel.adjustingGamma()
    //#endif
            ?panel.draft:enabled("gamma_override")?HyperionClient.preferences.percent("gamma_percent"):-1;
    }
    public static int gamma(){return gamma;}
    private static float zoomProgress,zoomScale=1;
    private static long zoomFrame;
    public static float zoomScale(){return zoomScale;}
    public static float updateZoom(boolean panorama){
        var key=HyperionClient.zoom;
        if(key==null||zoomProgress==0&&!key.isDown())return 1;
        var mc=Minecraft.getInstance();
        //#if MC>=26_02_00
        boolean ready=!panorama&&!key.isUnbound()&&mc.player!=null&&mc.level!=null&&mc.gui.screen()==null&&mc.gui.overlay()==null
        //#else
        //$$ boolean ready=!panorama&&!key.isUnbound()&&mc.player!=null&&mc.level!=null&&mc.screen==null&&mc.getOverlay()==null
        //#endif
            &&mc.player.isAlive()&&!mc.player.isScoping()&&mc.getCameraEntity()==mc.player;
        long now=System.nanoTime();
        //#if MC>=1_20_05
        float step=Math.clamp((now-zoomFrame)*1e-9f,0f,.035f)*8;
        //#else
        //$$ float step=dev.hyperion.client.Java17.clamp((now-zoomFrame)*1e-9f,0f,.035f)*8;
        //#endif
        zoomFrame=now;
        if(!ready)zoomProgress=0;
        else if(!enabled("motion"))zoomProgress=key.isDown()?1:0;
        //#if MC>=1_20_05
        else zoomProgress=Math.clamp(zoomProgress+(key.isDown()?step:-step),0f,1f);
        //#else
        //$$ else zoomProgress=dev.hyperion.client.Java17.clamp(zoomProgress+(key.isDown()?step:-step),0f,1f);
        //#endif
        return zoomScale=1-.75f*zoomProgress*zoomProgress*(3-2*zoomProgress);
    }
}
