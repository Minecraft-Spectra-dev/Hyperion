package dev.hyperion.client.mixin;

import dev.hyperion.client.Scrolling;
//#if MC>=1_21_04
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
//#elseif MC>=1_20_03
//$$ import net.minecraft.client.gui.components.AbstractSelectionList;
//$$ import net.minecraft.client.gui.components.AbstractWidget;
//#else
//$$ import net.minecraft.client.gui.components.AbstractSelectionList;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC>=1_20_03
@Mixin(AbstractWidget.class)
//#else
//$$ @Mixin(AbstractSelectionList.class)
//#endif
abstract class ScrollFrameMixin {
    //#if MC>=26_01_00
    @Inject(method="extractRenderState",at=@At("HEAD"))
    //#else
    //$$ @Inject(method="render",at=@At("HEAD"))
    //#endif
    private void hyperion$animate(CallbackInfo ci){
        //#if MC>=1_21_04
        if((Object)this instanceof AbstractScrollArea area)Scrolling.frame(area);
        //#elseif MC>=1_20_03
        //$$ if((Object)this instanceof AbstractSelectionList area)Scrolling.frame(area);
        //#else
        //$$ Scrolling.frame((AbstractSelectionList)(Object)this);
        //#endif
    }
}
