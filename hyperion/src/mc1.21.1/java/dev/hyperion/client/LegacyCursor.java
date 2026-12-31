package dev.hyperion.client;

import java.util.HashMap;
import net.minecraft.client.Minecraft;
import static org.lwjgl.glfw.GLFW.*;

final class LegacyCursor {
    static final int POINTING_HAND=GLFW_HAND_CURSOR, IBEAM=GLFW_IBEAM_CURSOR,
        CROSSHAIR=GLFW_CROSSHAIR_CURSOR, RESIZE_ALL=GLFW_RESIZE_ALL_CURSOR;
    private static final HashMap<Integer,Long> cursors=new HashMap<>();
    private static int current,requested;
    static void request(int shape){requested=shape;}
    static void apply(){
        if(current!=requested){
            long cursor=requested==0?0:cursors.computeIfAbsent(requested,shape->glfwCreateStandardCursor(shape));
            glfwSetCursor(Minecraft.getInstance().getWindow().getWindow(),cursor);
            current=requested;
        }
        requested=0;
    }
    static void clear(){
        requested=0;
        apply();
        for(var cursor:cursors.values())if(cursor!=0)glfwDestroyCursor(cursor);
        cursors.clear();
    }
    private LegacyCursor(){}
}
