package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.MapFrame;
import dev.hyperion.client.XaeroHud;
import net.minecraft.client.gui.Font;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Pseudo
@Mixin(targets="xaero.hud.minimap.info.render.InfoDisplayRenderer",remap=false)
abstract class MiniTextMixin {
    //#if MC>=26_01_00
    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private void hyperion$clear(GuiGraphicsExtractor g,int x0,int y0,int x1,int y1,int color){
    //#else
    //$$ @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    //$$ private void hyperion$clear(GuiGraphics g,int x0,int y0,int x1,int y1,int color){
    //#endif
        if(!XaeroHud.mini())g.fill(x0,y0,x1,y1,color);
    }
    //#if MC>=26_01_00
    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private void hyperion$text(GuiGraphicsExtractor g,Font font,Component label,int x,int y,int color,boolean shadow){
    //#else
    //$$ @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    //$$ private void hyperion$text(GuiGraphics g,Font font,Component label,int x,int y,int color,boolean shadow){
    //#endif
        if(XaeroHud.mini())MapFrame.info(g,font,label,x,y,color);
        //#if MC>=26_01_00
        else g.text(font,label,x,y,color,shadow);
        //#else
        //$$ else g.drawString(font,label,x,y,color,shadow);
        //#endif
    }
}
