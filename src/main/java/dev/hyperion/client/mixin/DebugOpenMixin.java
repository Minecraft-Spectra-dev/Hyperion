//#if MC>=1_20_02
package dev.hyperion.client.mixin;

import dev.hyperion.client.HyperionClient;
//#if MC>=1_21_09
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
//#else
//$$ import net.minecraft.client.gui.components.DebugScreenOverlay;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every way of opening the debug screen ends here. Other F3 combinations do not pass through it.
 *  Applied early, because other mods replace this method from the same place. */
//#if MC>=1_21_09
@Mixin(value=DebugScreenEntryList.class,priority=500)
//#else
//$$ @Mixin(value=DebugScreenOverlay.class,priority=500)
//#endif
abstract class DebugOpenMixin {
    //#if MC>=1_21_11
    @Inject(method="setOverlayVisible",at=@At("HEAD"),cancellable=true)
    private void hyperion$privacy(boolean visible,CallbackInfo ci){
        if(visible&&HyperionClient.refuseDebug())ci.cancel();
    //#elseif MC>=1_21_09
    //$$ @Inject(method="setF3Visible",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$privacy(boolean visible,CallbackInfo ci){
        //$$ if(visible&&HyperionClient.refuseDebug())ci.cancel();
    //#else
    //$$ @Inject(method="toggleOverlay",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$privacy(CallbackInfo ci){
        //$$ if(!((DebugScreenOverlay)(Object)this).showDebugScreen()&&HyperionClient.refuseDebug())ci.cancel();
    //#endif
    }
}
//#endif
