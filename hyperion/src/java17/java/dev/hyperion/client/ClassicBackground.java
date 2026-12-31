package dev.hyperion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import java.io.IOException;

public final class ClassicBackground {
    private static final PanoramaRenderer SKY=new PanoramaRenderer(
        new CubeMap(new ResourceLocation("textures/gui/title/background/panorama")));
    private static PostChain blur;
    private static int width,height;
    private static boolean failed;
    public static void panorama(GuiGraphics g,Screen screen,float delta){
        if(!MenuBackdrop.menu(g,screen)){
            g.flush();
            SKY.render(delta,1);
        }
    }
    static void blur(GuiGraphics g,float delta){
        if(failed)return;
        var mc=Minecraft.getInstance();
        var target=mc.getMainRenderTarget();
        if(target.width<1||target.height<1)return;
        g.flush();
        try{
            if(blur==null){
                blur=new PostChain(mc.getTextureManager(),mc.getResourceManager(),target,
                    new ResourceLocation("hyperion","shaders/post/menu_blur.json"));
            }
            if(width!=target.width||height!=target.height){
                width=target.width;height=target.height;
                blur.resize(width,height);
            }
            blur.process(delta);
        }catch(IOException|RuntimeException ex){
            failed=true;
            close();
            HyperionClient.report(ex);
        }finally{target.bindWrite(false);}
    }
    static void close(){
        if(blur!=null)blur.close();
        blur=null;width=height=0;
    }
    private ClassicBackground(){}
}
