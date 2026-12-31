package dev.hyperion.client.mixin;

import dev.hyperion.client.Scrolling;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
abstract class ScrollFrameMixin {
    @Inject(method="render",at=@At("HEAD"))
    private void hyperion$animate(CallbackInfo ci){
        Scrolling.frame((AbstractSelectionList)(Object)this);
    }
}
