package dev.hyperion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2f;
import org.joml.Quaternionf;

record LegacyPose(PoseStack stack){
    static LegacyPose of(GuiGraphics graphics){return new LegacyPose(graphics.pose());}
    void pushMatrix(){stack.pushPose();}
    void popMatrix(){stack.popPose();}
    LegacyPose translate(float x,float y){stack.translate(x,y,0);return this;}
    LegacyPose rotate(float angle){stack.mulPose(new Quaternionf().rotationZ(angle));return this;}
    LegacyPose scale(float factor){return scale(factor,factor);}
    LegacyPose scale(float x,float y){stack.scale(x,y,1);return this;}
    float m00(){return stack.last().pose().m00();}
    float m01(){return stack.last().pose().m01();}
    static void clip(GuiGraphics g,int left,int top,int right,int bottom){
        var m=g.pose().last().pose();
        float x0=m.m30()+left*m.m00(),x1=m.m30()+right*m.m00();
        float y0=m.m31()+top*m.m11(),y1=m.m31()+bottom*m.m11();
        g.flush();
        // From 1.21.4 the game applies the pose itself.
        g.pose().pushPose();
        g.pose().setIdentity();
        g.enableScissor((int)Math.floor(Math.min(x0,x1)),(int)Math.floor(Math.min(y0,y1)),
            (int)Math.ceil(Math.max(x0,x1)),(int)Math.ceil(Math.max(y0,y1)));
        g.pose().popPose();
    }
    static void unclip(GuiGraphics g){g.flush();g.disableScissor();}
    Matrix3x2f projected(){
        var m=stack.last().pose();
        return new Matrix3x2f(m.m00(),m.m01(),m.m10(),m.m11(),m.m30(),m.m31());
    }
}
