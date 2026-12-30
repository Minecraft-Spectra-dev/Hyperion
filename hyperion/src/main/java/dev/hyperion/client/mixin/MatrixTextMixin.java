package dev.hyperion.client.mixin;

import dev.hyperion.client.GameText;
import dev.hyperion.client.HudSnapshot;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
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
    @Shadow @Final private boolean dropShadow,includeEmpty;
    @Override public GuiTextRenderState hyperion$copy(Matrix3x2fc pose,ScreenRectangle scissor){
        return new GuiTextRenderState(font,text,pose,x,y,color,backgroundColor,dropShadow,includeEmpty,scissor);
    }
    @Override public int hyperion$alpha(){return color>>>24;}
    @Redirect(method="ensurePrepared",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"))
    private Font.PreparedText hyperion$scaled(Font font,FormattedCharSequence text,float x,float y,int color,boolean shadow,boolean empty,int background){
        var previous=GameText.transform(((GuiTextRenderState)(Object)this).pose);
        try{return font.prepareText(text,x,y,color,shadow,empty,background);}
        finally{GameText.transform(previous);}
    }
}
