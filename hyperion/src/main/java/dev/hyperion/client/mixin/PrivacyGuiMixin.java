package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hyperion.client.ShotPrivacy;
import dev.hyperion.client.HudPlaces;
import net.minecraft.client.*;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;

/** Wraps the whole method, since mods such as MiniHUD draw at its end. */
@Mixin(Gui.class)
abstract class PrivacyGuiMixin {
    @WrapMethod(method="extractRenderState")
    private void hyperion$mask(DeltaTracker delta,boolean level,boolean loaded,Operation<Void> original){
        HudPlaces.frame(Minecraft.getInstance());
        ShotPrivacy.gui(Minecraft.getInstance(),()->original.call(delta,level,loaded));
    }
}
