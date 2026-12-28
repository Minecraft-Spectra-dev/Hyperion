package dev.hyperion.client.mixin.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.hyperion.client.ShotPrivacy;
import net.fabricmc.fabric.impl.client.rendering.hud.HudLayer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

/** Fabric internals, in an optional config. If they move, ShotPrivacy hides the whole HUD instead. */
@Pseudo
@Mixin(targets="net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl$RootLayer",remap=false)
abstract class ShotElementMixin {
    @Shadow @Final private Identifier id;
    @WrapOperation(method="extractRenderState",require=0,at=@At(value="INVOKE",
        target="Lnet/fabricmc/fabric/impl/client/rendering/hud/HudLayer;isRemoved()Z"))
    private boolean hyperion$keep(HudLayer layer,Operation<Boolean> original){
        return original.call(layer)||ShotPrivacy.blocked(id,layer.id());
    }
}
