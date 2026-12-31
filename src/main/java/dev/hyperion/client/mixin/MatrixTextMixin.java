package dev.hyperion.client.mixin;

import dev.hyperion.client.GameText;
import dev.hyperion.client.HudSnapshot;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.Font;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
//#else
//$$ import net.minecraft.client.gui.render.state.GuiTextRenderState;
//#endif
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(GuiTextRenderState.class)
abstract class MatrixTextMixin implements HudSnapshot.Text {
    @Shadow @Final private Font font;
    @Shadow @Final private FormattedCharSequence text;
    @Shadow @Final private int x,y,color,backgroundColor;
    //#if MC>=1_21_11
    @Shadow @Final private boolean dropShadow,includeEmpty;
    //#else
    //$$ @Shadow @Final private boolean dropShadow;
    //#endif
    @Override public GuiTextRenderState hyperion$copy(Matrix3x2fc pose,ScreenRectangle scissor){
        //#if MC>=1_21_11
        return new GuiTextRenderState(font,text,pose,x,y,color,backgroundColor,dropShadow,includeEmpty,scissor);
        //#else
        //$$ return new GuiTextRenderState(font,text,new org.joml.Matrix3x2f(pose),x,y,color,backgroundColor,dropShadow,scissor);
        //#endif
    }
    @Override public int hyperion$alpha(){return color>>>24;}
    //#if MC>=1_21_11
    @Redirect(method="ensurePrepared",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"))
    private Font.PreparedText hyperion$scaled(Font font,FormattedCharSequence text,float x,float y,int color,boolean shadow,boolean empty,int background){
    //#else
    //$$ @Redirect(method="ensurePrepared",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;"))
    //$$ private Font.PreparedText hyperion$scaled(Font font,FormattedCharSequence text,float x,float y,int color,boolean shadow,int background){
    //#endif
        var previous=GameText.transform(((GuiTextRenderState)(Object)this).pose);
        //#if MC>=1_21_11
        try{return font.prepareText(text,x,y,color,shadow,empty,background);}
        //#else
        //$$ try{return font.prepareText(text,x,y,color,shadow,background);}
        //#endif
        finally{GameText.transform(previous);}
    }
}
