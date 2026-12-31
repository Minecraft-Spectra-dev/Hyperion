//#if MC<1_20_03
package dev.hyperion.client.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractWidget.class)
public interface WidgetHeight {
    @Accessor("height") void hyperion$height(int height);
}
//#endif
