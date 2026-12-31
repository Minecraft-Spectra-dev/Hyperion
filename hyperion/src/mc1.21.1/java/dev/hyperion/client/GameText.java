package dev.hyperion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class GameText {
    private static boolean lastActive;
    private static final ThreadLocal<org.joml.Matrix3x2fc> matrix=new ThreadLocal<>();
    public static org.joml.Matrix3x2fc transform(org.joml.Matrix3x2fc pose){
        var last=matrix.get();if(pose==null)matrix.remove();else matrix.set(pose);return last;
    }
    static int resolution(){
        var m=matrix.get();
        if(m==null)return 48;
        float zoom=(float)Minecraft.getInstance().getWindow().getGuiScale();
        double pixels=Math.hypot(m.m10(),m.m11())*zoom*Detail.SIZE.get();
        return pixels<=13?18:pixels<=19?24:pixels<=32?36:pixels<=45?48:pixels<=70?72:96;
    }
    static float pixel(float value,boolean alongX){
        var m=matrix.get();
        if(!Detail.GRID.on()||m==null||m.m01()!=0||m.m10()!=0)return value;
        float zoom=(float)Minecraft.getInstance().getWindow().getGuiScale();
        float scale=(alongX?m.m00():m.m11())*zoom,offset=(alongX?m.m20():m.m21())*zoom;
        if(scale<.5f)return value;
        return (Math.round(value*scale+offset)-offset)/scale;
    }
    public static boolean shadows(){
        var options=HyperionClient.preferences;
        return options==null||options.enabled("font_shadow");
    }
    public static boolean handles(ResourceLocation font){
        return !ExternalText.ACTIVE&&!Detail.BITMAP.on()&&ModernText.active()&&HyperionClient.preferences.enabled("game_text")&&
            (Style.DEFAULT_FONT.equals(font)||font.getNamespace().equals("minecraft")&&font.getPath().equals("uniform"));
    }
    static void tick(Minecraft mc){
        if(MteBridge.languageChanged()||refresh){
            refresh=false;
            close();ModernText.reset();NativeType.releasePreviousFont();
            if(mc.level!=null)mc.gui.getChat().rescaleChat();
        }else if(TypeAtlas.refusals()>0&&System.nanoTime()-recycled>RECYCLE_INTERVAL){
            // Start over with the glyphs in use now. Between ticks no frame refers to the old pages.
            recycled=System.nanoTime();
            close();ModernText.reset();
        }
        boolean active=handles(Style.DEFAULT_FONT);
        if(active!=lastActive){
            lastActive=active;
            if(mc.level!=null)mc.gui.getChat().rescaleChat();
        }
    }
    private static boolean refresh;
    // If one view alone overflows the atlas, keep the fallback instead of rebuilding every tick.
    private static final long RECYCLE_INTERVAL=30_000_000_000L;
    private static long recycled=System.nanoTime()-RECYCLE_INTERVAL;
    static void invalidate(){refresh=true;}
    /** The game has drawn everything that was collected for this frame. */
    public static void rendered(){ModernText.rendered();}
    public static void close(){TypeAtlas.clear();Typesetter.clear();MteBridge.reset();}
    private GameText(){}
}
