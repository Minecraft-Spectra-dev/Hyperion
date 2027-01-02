package dev.hyperion.client.mixin;

import dev.hyperion.client.HyperionClient;
import net.minecraft.client.gui.components.DebugScreenOverlay;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Debug lines are extracted outside Fabric's vanilla HUD element registry.
 *  Applied early, so that other mods do not start drawing first. */
@Mixin(value=DebugScreenOverlay.class,priority=500)
abstract class PrivacyDebugMixin {
    //#if MC>=26_01_00
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void hyperion$privacy(GuiGraphicsExtractor graphics,CallbackInfo ci){
    //#else
    //$$ @Inject(method="render",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$privacy(GuiGraphics graphics,CallbackInfo ci){
    //#endif
        // The home preview stands in for the title screen, so the world's debug lines must not show
        // through it. The player's own F3 state is left alone and comes back when the preview closes.
        if(HyperionClient.hiding()||HyperionClient.previewingMenu())ci.cancel();
    }
}
