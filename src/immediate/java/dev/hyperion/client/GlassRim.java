package dev.hyperion.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3x2f;
import static dev.hyperion.client.PanelScreen.*;

record GlassRim(Matrix3x2f pose,float ux,float vy,float strength,int tint){
    private static final int STEPS=24, N=4*(STEPS+1);
    private static final float R=22;
    private static final float[] nx=new float[N],ny=new float[N];
    private static final float[] inset={1.15f,2.25f,3,5,8,12,17,21};
    private static final float[] shift={29,26,20,13,7,3.2f,1,0};
    private static final float[] weight={0,.8f,.98f,.92f,.73f,.45f,.18f,0};
    static {
        for(int i=0;i<N;i++){
            double a=(i/(STEPS+1)-1+i%(STEPS+1)/(double)STEPS)*Math.PI/2;
            nx[i]=(float)Math.cos(a);
            ny[i]=(float)Math.sin(a);
        }
    }
    void draw(VertexConsumer out){
        for(int k=0;k<inset.length-1;k++){
            for(int i=0;i<N;i++){
                int j=(i+1)%N;
                vertex(out,i,k);vertex(out,i,k+1);
                vertex(out,j,k+1);vertex(out,j,k);
            }
        }
    }
    private void vertex(VertexConsumer out,int i,int k){
        int corner=i/(STEPS+1);
        float x=(corner<2?W-R:R)+nx[i]*(R-inset[k]);
        float y=(corner==0||corner==3?R:H-R)+ny[i]*(R-inset[k]);
        float u=(pose.m20()+pose.m00()*(x-nx[i]*shift[k]))*ux;
        float v=(pose.m21()+pose.m11()*(y-ny[i]*shift[k]))*vy;
        //#if MC>=1_21_00
        out.addVertex(pose.m00()*x+pose.m10()*y+pose.m20(),pose.m01()*x+pose.m11()*y+pose.m21(),0).setUv(u,1-v).setColor(tint,tint,tint,Math.round(255*strength*weight[k]));
        //#else
        //$$ out.vertex(pose.m00()*x+pose.m10()*y+pose.m20(),pose.m01()*x+pose.m11()*y+pose.m21(),0).uv(u,1-v).color(tint,tint,tint,Math.round(255*strength*weight[k])).endVertex();
        //#endif
    }
}
