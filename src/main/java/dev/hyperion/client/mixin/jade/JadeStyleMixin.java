package dev.hyperion.client.mixin.jade;

import dev.hyperion.client.HudPlate;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leave layout, child boxes, icons, pinning and the break-progress overlay to Jade. */
@Pseudo
@Mixin(targets="snownee.jade.api.ui.BoxStyle",remap=false)
abstract class JadeStyleMixin {
    //#if MC>=26_01_00
    @Inject(method="render(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lsnownee/jade/impl/ui/StyledElement;FFFFF)V",
    //#else
    //$$ @Inject(method="render(Lnet/minecraft/client/gui/GuiGraphics;Lsnownee/jade/impl/ui/StyledElement;FFFFF)V",
    //#endif
            at=@At("HEAD"),cancellable=true,require=0)
    //#if MC>=26_01_00
    private void hyperion$plate(GuiGraphicsExtractor graphics,@Coerce Object element,
    //#else
    //$$ private void hyperion$plate(GuiGraphics graphics,@Coerce Object element,
    //#endif
                                 float x,float y,float width,float height,float alpha,CallbackInfo ci){
        if(element instanceof JadeTagAccess tag&&
           HudPlate.jade(graphics,tag.hyperion$jadeTag(),x,y,width,height,alpha))ci.cancel();
    }
}
