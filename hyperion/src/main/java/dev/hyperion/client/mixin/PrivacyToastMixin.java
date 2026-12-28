package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ToastManager.class)
abstract class PrivacyToastMixin {
    @WrapMethod(method="extractRenderState")
    private void hyperion$show(GuiGraphicsExtractor graphics,Operation<Void> original){
        ShotPrivacy.toasts(()->original.call(graphics));
    }
}
