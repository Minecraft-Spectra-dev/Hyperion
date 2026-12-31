package dev.hyperion.client.mixin;

import dev.hyperion.client.MenuBackdrop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class MenuBackdropMixin {
    @Inject(method="renderDirtBackground",at=@At("HEAD"),cancellable=true)
    private void hyperion$wallpaper(GuiGraphics g,CallbackInfo ci){
        if(MenuBackdrop.menu(g,(Screen)(Object)this))ci.cancel();
    }
}
