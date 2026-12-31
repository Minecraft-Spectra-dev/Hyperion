package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hyperion.client.HudPlaces;
import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Gui.class)
abstract class PrivacyGuiMixin {
    @WrapMethod(method="render")
    private void hyperion$mask(GuiGraphics graphics,DeltaTracker delta,Operation<Void> original){
        HudPlaces.frame(Minecraft.getInstance());
        ShotPrivacy.gui(Minecraft.getInstance(),()->original.call(graphics,delta));
    }
}
