package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hyperion.client.HudPlaces;
import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.*;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GameRenderer.class)
abstract class PrivacyGuiMixin {
    @WrapMethod(method="extractGui")
    private void hyperion$mask(DeltaTracker delta,boolean level,boolean loaded,Operation<Void> original){
        HudPlaces.frame(Minecraft.getInstance());
        ShotPrivacy.gui(Minecraft.getInstance(),()->original.call(delta,level,loaded));
    }
}
