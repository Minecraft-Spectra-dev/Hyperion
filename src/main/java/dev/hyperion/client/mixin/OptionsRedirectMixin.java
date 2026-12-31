package dev.hyperion.client.mixin;

import dev.hyperion.client.PanelScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every Options button ends here, including those added by other mods. */
//#if MC>=26_02_00
@Mixin(Gui.class)
//#else
//$$ @Mixin(net.minecraft.client.Minecraft.class)
//#endif
abstract class OptionsRedirectMixin {
    @ModifyVariable(method="setScreen",at=@At("HEAD"),argsOnly=true)
    private Screen hyperion$options(Screen requested){
        return PanelScreen.redirect(requested);
    }
}
