package dev.hyperion.client.mixin;

import dev.hyperion.client.HudHooks;
import dev.hyperion.client.HyperionClient;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class LegacyHudMixin {
    @Inject(method="renderEffects",at=@At("HEAD"),cancellable=true)
    private void hyperion$effects(CallbackInfo ci){if(HudHooks.suppressEffects())ci.cancel();}
    @Inject(method={"renderOverlayMessage","renderTitle","renderChat","renderScoreboardSidebar","renderTabList"},
        at=@At("HEAD"),cancellable=true)
    private void hyperion$private(CallbackInfo ci){if(HyperionClient.hiding())ci.cancel();}
}
