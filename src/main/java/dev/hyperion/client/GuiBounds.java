package dev.hyperion.client;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

/**
 * The game orders overlapping elements by their bounds in whole pixels. It rounds the position down and the
 * size up on its own, so bounds at a fractional position can end a pixel early. An element that only meets
 * another one within that pixel is then drawn below it, which shows as a thin line in rounded boxes.
 */
public final class GuiBounds {
    /** Set while Canvas submits an element. Everything else keeps the bounds of the game. */
    static boolean exact;
    public static ScreenRectangle of(ScreenRectangle area,Matrix3x2fc pose,ScreenRectangle original){
        if(exact)return measure(area,pose);
        // Keep whatever the rest of the chain decided, unless an element with a size lost it:
        // from 1.21.11 the transform takes the interface type and the chain can hand back nothing.
        if(original!=null&&(original.width()>0&&original.height()>0||area.width()<=0||area.height()<=0))return original;
        return measure(area,pose);
    }
    private static ScreenRectangle measure(ScreenRectangle area,Matrix3x2fc pose){
        float left=Float.MAX_VALUE,top=left,right=-left,bottom=-left;
        for(int i=0;i<4;i++){
            var p=pose.transformPosition(i%2==0?area.left():area.right(),i<2?area.top():area.bottom(),new Vector2f());
            left=Math.min(left,p.x);right=Math.max(right,p.x);
            top=Math.min(top,p.y);bottom=Math.max(bottom,p.y);
        }
        int x=(int)Math.floor(left),y=(int)Math.floor(top);
        return new ScreenRectangle(x,y,(int)Math.ceil(right)-x,(int)Math.ceil(bottom)-y);
    }
    private GuiBounds(){}
}
