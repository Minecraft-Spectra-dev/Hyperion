//#if MC>=1_21_06
package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleMusic;
import net.minecraft.client.gui.components.toasts.NowPlayingToast;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NowPlayingToast.class)
abstract class NowPlayingMixin {
    @Inject(method="getNowPlayingString",at=@At("HEAD"),cancellable=true)
    private static void hyperion$name(String key,CallbackInfoReturnable<Component> ci){
        String title=TitleMusic.title(key);
        if(title!=null)ci.setReturnValue(Component.literal(title));
    }
}
//#endif
