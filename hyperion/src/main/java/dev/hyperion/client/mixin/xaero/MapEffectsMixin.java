package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.HyperionClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Both effect push boxes take their width from here; zero is what Xaero uses without effects. */
@Pseudo
@Mixin(targets="xaero.hud.pushbox.effect.PotionEffectsPushBox",remap=false)
abstract class MapEffectsMixin {
    @Inject(method="calculatePotionDisplayWidth",at=@At("HEAD"),cancellable=true)
    private static void hyperion$width(CallbackInfoReturnable<Integer> callback){
        if(HyperionClient.noEffectIcons())callback.setReturnValue(0);
    }
}
