package dev.hyperion.client.mixin;

import dev.hyperion.client.Scrolling;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(AbstractSelectionList.class)
abstract class ScrollMixin {
    @Shadow @Final protected int itemHeight;
    @Inject(method="mouseScrolled",at=@At("HEAD"),cancellable=true)
    private void hyperion$wheel(double x,double y,double dx,double dy,CallbackInfoReturnable<Boolean> result){
        if(Scrolling.wheel((AbstractSelectionList)(Object)this,-dy*itemHeight*.5))result.setReturnValue(true);
    }
    @Inject(method="setScrollAmount",at=@At("HEAD"))
    private void hyperion$stop(double amount,CallbackInfo ci){
        Scrolling.cancel((AbstractSelectionList)(Object)this);
    }
}
