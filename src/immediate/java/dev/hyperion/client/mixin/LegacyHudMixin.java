package dev.hyperion.client.mixin;

//#if MC<1_20_05
//$$ import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//#endif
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
    //#if MC>=1_20_05
    @Inject(method={"renderOverlayMessage","renderTitle","renderChat","renderScoreboardSidebar","renderTabList"},
        at=@At("HEAD"),cancellable=true)
    private void hyperion$private(CallbackInfo ci){if(HyperionClient.hiding())ci.cancel();}
    //#else

    //$$ // 1.20 through 1.20.4 draw the messages, title, sidebar, chat and tab list in one block.
    //$$ @ModifyExpressionValue(method="render",at=@At(value="FIELD",ordinal=2,
        //$$ target="Lnet/minecraft/client/Options;hideGui:Z"))
    //$$ private boolean hyperion$private(boolean hidden){return hidden||HyperionClient.hiding();}
    //#endif
}
