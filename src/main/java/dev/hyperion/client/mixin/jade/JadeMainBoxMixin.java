package dev.hyperion.client.mixin.jade;

//#if MC<1_20_02
//$$ import dev.hyperion.client.HudPlate;
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Pseudo;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Coerce;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/**
 * Jade 11 draws the main tooltip background here rather than through a BoxStyle, so the style mixin
 * only ever reaches the child boxes. The alpha this is handed is the one Jade itself computed, which
 * carries the fade in and out. Later Jade versions route the main box through BoxStyle instead.
 */
//#if MC<1_20_02
//$$ @Pseudo
//$$ @Mixin(targets="snownee.jade.overlay.OverlayRenderer",remap=false)
//#endif
abstract class JadeMainBoxMixin {
    //#if MC<1_20_02
    //$$ @Inject(method="drawTooltipBox",at=@At("HEAD"),cancellable=true,require=0)
    //$$ private static void hyperion$plate(GuiGraphics graphics,int x,int y,int width,int height,
                                       //$$ float alpha,boolean square,@Coerce Object renderer,CallbackInfo ci){
        //$$ if(HudPlate.jadeMain(graphics,x,y,width,height,alpha))ci.cancel();
    //$$ }
    //#endif
}
