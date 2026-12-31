package dev.hyperion.client;

import java.util.*;
import dev.hyperion.client.HudLayout.Box;

/** The immediate renderer only exposes widgets with their own placements. */
final class HudPreview {
    enum CaptureState { LIVE, CAPTURED, SAMPLE, MEASURED, WAITING }
    private HudPreview(){}
    static List<Box> layers(Canvas c,HudLayout draft,float k,int w,int h,String selected){return new ArrayList<>();}
    static boolean visible(Box box,HudLayout draft,String selected,int w,int h){return true;}
    static void draw(Canvas c,Box box,float k,boolean selected){}
    static CaptureState captureState(String key){return CaptureState.LIVE;}
    static String captureLabel(CaptureState state){return "";}
}
