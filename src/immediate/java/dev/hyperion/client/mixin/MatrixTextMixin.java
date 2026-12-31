package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hyperion.client.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.*;
import org.spongepowered.asm.mixin.*;

@Mixin(Font.class)
abstract class MatrixTextMixin {
    @Unique private static Matrix3x2fc hyperion$enter(Matrix4f m){
        return GameText.transform(new Matrix3x2f(m.m00(),m.m01(),m.m10(),m.m11(),m.m30(),m.m31()));
    }
    //#if MC>=1_21_02
    @WrapMethod(method="renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)F")
    private float hyperion$plain(String text,float x,float y,int ink,boolean shadow,Matrix4f m,MultiBufferSource out,Font.DisplayMode mode,int background,int light,boolean inverseDepth,Operation<Float> original){
    //#else
    //$$ @WrapMethod(method="renderText(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F")
    //$$ private float hyperion$plain(String text,float x,float y,int ink,boolean shadow,Matrix4f m,MultiBufferSource out,Font.DisplayMode mode,int background,int light,Operation<Float> original){
    //#endif
        var previous=hyperion$enter(m);
        //#if MC>=1_21_02
        try{return original.call(text,x,y,ink,shadow,m,out,mode,background,light,inverseDepth);}
        //#else
        //$$ try{return original.call(text,x,y,ink,shadow,m,out,mode,background,light);}
        //#endif
        finally{GameText.transform(previous);}
    }
    //#if MC>=1_21_02
    @WrapMethod(method="renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)F")
    private float hyperion$rich(FormattedCharSequence text,float x,float y,int ink,boolean shadow,Matrix4f m,MultiBufferSource out,Font.DisplayMode mode,int background,int light,boolean inverseDepth,Operation<Float> original){
    //#else
    //$$ @WrapMethod(method="renderText(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)F")
    //$$ private float hyperion$rich(FormattedCharSequence text,float x,float y,int ink,boolean shadow,Matrix4f m,MultiBufferSource out,Font.DisplayMode mode,int background,int light,Operation<Float> original){
    //#endif
        var previous=hyperion$enter(m);
        //#if MC>=1_21_02
        try{return original.call(text,x,y,ink,shadow,m,out,mode,background,light,inverseDepth);}
        //#else
        //$$ try{return original.call(text,x,y,ink,shadow,m,out,mode,background,light);}
        //#endif
        finally{GameText.transform(previous);}
    }
}
