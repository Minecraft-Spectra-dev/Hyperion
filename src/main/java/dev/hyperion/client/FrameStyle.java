package dev.hyperion.client;

import java.util.*;

/** HUD and Jade share the same fields. An editor always works on detached copies. */
final class FrameStyle {
    enum Field {
        FILL("frame.fill",0x101010), OPACITY("frame.opacity",100,70),
        CORNER("detail.corner",15,7), RIM("frame.rim",0xffffff),
        STROKE("detail.stroke",12,4), RIM_ALPHA("frame.rim_alpha",100,21),
        SHADOW("detail.strength",100,0), INK("frame.ink",Canvas.BODY);

        final String label,hudKey,jadeKey;
        final int max,initial;
        Field(String label,int rgb){this(label,0xffffff,rgb);}
        Field(String label,int max,int initial){
            this.label=label;this.max=max;this.initial=initial;
            String suffix=name().toLowerCase(Locale.ROOT);
            hudKey=suffix.equals("opacity")?"hud_opacity":"frame.hud."+suffix;
            jadeKey="frame.jade."+suffix;
        }
        boolean color(){return max==0xffffff;}
        String key(boolean jade){return jade?jadeKey:hudKey;}
    }
    static final Field[] HUD=Field.values();
    static final Field[] JADE=Arrays.copyOf(HUD,HUD.length-1);
    private static final Map<String,Field> fields=new LinkedHashMap<>();
    static {
        for(Field f:HUD)fields.put(f.hudKey,f);
        for(Field f:JADE)fields.put(f.jadeKey,f);
    }
    static void defaults(Map<String,Object> map){
        fields.forEach((key,f)->map.put(key,f.initial));
        map.put("jade_follow",true);
        map.put("jade_customized",false);
    }
    static int limit(String key){
        var f=fields.get(key);
        return f==null?100:f.max;
    }
    static boolean affects(String key){return key.equals("jade_follow")||fields.containsKey(key);}
    private final int[] values=new int[HUD.length];
    FrameStyle(Appearance a,boolean jade){
        for(Field f:HUD)set(f,jade&&f==Field.INK?f.initial:a.percent(f.key(jade)));
    }
    FrameStyle(FrameStyle other){System.arraycopy(other.values,0,values,0,values.length);}
    int get(Field f){return values[f.ordinal()];}
    //#if MC>=1_20_05
    void set(Field f,int value){values[f.ordinal()]=Math.clamp(value,0,f.max);}
    //#else
    //$$ void set(Field f,int value){values[f.ordinal()]=dev.hyperion.client.Java17.clamp(value,0,f.max);}
    //#endif
    void store(Map<String,Object> result,boolean jade){
        for(Field f:jade?JADE:HUD)result.put(f.key(jade),get(f));
    }
    float opacity(){return get(Field.OPACITY)*.01f;}
    boolean classic(){
        for(Field f:JADE)if(f!=Field.OPACITY&&get(f)!=f.initial)return false;
        return true;
    }
}
