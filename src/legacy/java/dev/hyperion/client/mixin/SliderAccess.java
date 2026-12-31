//#if MC<1_21_11
package dev.hyperion.client.mixin;

import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSliderButton.class)
public interface SliderAccess {
    @Accessor("canChangeValue") boolean hyperion$editing();
}
//#endif
