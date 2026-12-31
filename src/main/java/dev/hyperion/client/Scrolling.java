package dev.hyperion.client;

//#if MC>=1_21_04
import net.minecraft.client.gui.components.AbstractScrollArea;
//#else
//$$ import net.minecraft.client.gui.components.AbstractSelectionList;
//#endif
import java.util.WeakHashMap;

/** Only wheel events animate. Direct positioning by scrollbars, focus or other mods wins. */
public final class Scrolling {
    private record Move(double start,double end,long time){}
    //#if MC>=1_21_04
    private static final WeakHashMap<AbstractScrollArea,Move> moves=new WeakHashMap<>();
    private static AbstractScrollArea advancing;
    //#else
    //$$ private static final WeakHashMap<AbstractSelectionList,Move> moves=new WeakHashMap<>();
    //$$ private static AbstractSelectionList advancing;
    //#endif
    private static boolean enabled(){
        var a=HyperionClient.preferences;
        return a!=null&&a.enabled("smooth_scroll")&&a.enabled("motion");
    }
    //#if MC>=1_21_04
    public static boolean wheel(AbstractScrollArea area,double delta){
        if(!enabled()||!ClientScreen.visible(area)||delta==0||!Double.isFinite(delta))return false;
        int max=area.maxScrollAmount();
    //#elseif MC>=1_20_03
    //$$ public static boolean wheel(AbstractSelectionList area,double delta){
        //$$ if(!enabled()||!ClientScreen.visible(area)||delta==0||!Double.isFinite(delta))return false;
        //$$ int max=area.getMaxScroll();
    //#else
    //$$ public static boolean wheel(AbstractSelectionList area,double delta){
        //$$ if(!enabled()||delta==0||!Double.isFinite(delta))return false;
        //$$ int max=area.getMaxScroll();
    //#endif
        if(max<1)return false;
        //#if MC>=1_21_04
        double now=area.scrollAmount();
        //#else
        //$$ double now=area.getScrollAmount();
        //#endif
        Move previous=moves.get(area);
        double base=previous==null||Math.signum(previous.end-now)!=Math.signum(delta)?now:previous.end;
        //#if MC>=1_20_05
        double end=Math.clamp(base+delta,0d,(double)max);
        //#else
        //$$ double end=dev.hyperion.client.Java17.clamp(base+delta,0d,(double)max);
        //#endif
        if(Math.abs(end-now)<.001)moves.remove(area);
        else moves.put(area,new Move(now,end,System.nanoTime()));
        return true;
    }
    //#if MC>=1_21_04
    public static void cancel(AbstractScrollArea area){
    //#else
    //$$ public static void cancel(AbstractSelectionList area){
    //#endif
        if(advancing!=area&&!moves.isEmpty())moves.remove(area);
    }
    //#if MC>=1_21_04
    public static void frame(AbstractScrollArea area){
    //#else
    //$$ public static void frame(AbstractSelectionList area){
    //#endif
        if(moves.isEmpty())return;
        Move m=moves.get(area);
        if(m==null)return;
        //#if MC>=1_20_05
        double t=enabled()?Math.clamp((System.nanoTime()-m.time)/155_000_000d,0,1):1;
        //#else
        //$$ double t=enabled()?dev.hyperion.client.Java17.clamp((System.nanoTime()-m.time)/155_000_000d,0,1):1;
        //#endif
        double value=m.end+(m.start-m.end)*Math.pow(1-t,3);
        if(t==1||Math.abs(m.end-value)<.02){moves.remove(area);value=m.end;}
        advancing=area;
        try{area.setScrollAmount(value);}finally{advancing=null;}
    }
    private Scrolling(){}
}
