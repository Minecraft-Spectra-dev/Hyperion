package dev.hyperion.client.mixin;

import net.minecraft.client.gui.screens.Screen;
//#if MC>=1_21_00
import net.minecraft.client.gui.screens.options.OptionsScreen;
//#else
//$$ import net.minecraft.client.gui.screens.OptionsScreen;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OptionsScreen.class)
public interface OptionsParent {
    @Accessor("lastScreen") Screen hyperion$parent();
}
