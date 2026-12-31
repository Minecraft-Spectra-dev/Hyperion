package dev.hyperion.client.mixin;

import dev.hyperion.client.Scrolling;
//#if MC>=1_21_04
import net.minecraft.client.gui.components.AbstractScrollArea;
//#else
//$$ import net.minecraft.client.gui.components.AbstractSelectionList;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

//#if MC>=1_21_04
@Mixin(AbstractScrollArea.class)
//#else
//$$ @Mixin(AbstractSelectionList.class)
//#endif
abstract class ScrollMixin {
    //#if MC>=1_21_04
    @Shadow protected abstract double scrollRate();
    //#else
    //$$ @Shadow @Final protected int itemHeight;
    //#endif
    @Inject(method="mouseScrolled",at=@At("HEAD"),cancellable=true)
    //#if MC>=1_21_04
    private void hyperion$wheel(double x,double y,double dx,double dy,CallbackInfoReturnable<Boolean> result){
        if(Scrolling.wheel((AbstractScrollArea)(Object)this,-dy*scrollRate()))result.setReturnValue(true);
    //#elseif MC>=1_20_02
    //$$ private void hyperion$wheel(double x,double y,double dx,double dy,CallbackInfoReturnable<Boolean> result){
        //$$ if(Scrolling.wheel((AbstractSelectionList)(Object)this,-dy*itemHeight*.5))result.setReturnValue(true);
    //#else
    //$$ private void hyperion$wheel(double x,double y,double dy,CallbackInfoReturnable<Boolean> result){
        //$$ if(Scrolling.wheel((AbstractSelectionList)(Object)this,-dy*itemHeight*.5))result.setReturnValue(true);
    //#endif
    }
    @Inject(method="setScrollAmount",at=@At("HEAD"))
    private void hyperion$stop(double amount,CallbackInfo ci){
        //#if MC>=1_21_04
        Scrolling.cancel((AbstractScrollArea)(Object)this);
        //#else
        //$$ Scrolling.cancel((AbstractSelectionList)(Object)this);
        //#endif
    }
}
