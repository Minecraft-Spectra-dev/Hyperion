package dev.hyperion.client.mixin;

import dev.hyperion.client.HyperionClient;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Debug lines are extracted outside Fabric's vanilla HUD element registry.
 *  Applied early, so that other mods do not start drawing first. */
@Mixin(value=DebugScreenOverlay.class,priority=500)
abstract class PrivacyDebugMixin {
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void hyperion$privacy(GuiGraphicsExtractor graphics,CallbackInfo ci){
        if(HyperionClient.hiding())ci.cancel();
    }
}
