package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.HyperionClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="xaero.hud.minimap.module.MinimapRenderer",remap=false)
abstract class MapPrivacyMixin {
    //#if MC>=26_01_00
    @Inject(method="render(Lxaero/hud/minimap/module/MinimapSession;Lxaero/hud/render/module/ModuleRenderContext;Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V",at=@At("HEAD"),cancellable=true)
    //#else
    //$$ @Inject(method="render(Lxaero/hud/minimap/module/MinimapSession;Lxaero/hud/render/module/ModuleRenderContext;Lnet/minecraft/client/gui/GuiGraphics;F)V",at=@At("HEAD"),cancellable=true)
    //#endif
    private void hyperion$privacy(CallbackInfo callback){
        if(HyperionClient.hiding())callback.cancel();
    }
}
