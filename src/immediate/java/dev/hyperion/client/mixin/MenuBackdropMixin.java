package dev.hyperion.client.mixin;

import dev.hyperion.client.MenuBackdrop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
//#if MC>=1_20_05
import org.spongepowered.asm.mixin.Unique;
//#endif
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class MenuBackdropMixin {
    //#if MC>=1_20_05
    @Unique private boolean hyperion$wallpaper;
    @Unique private boolean hyperion$baseMenu;

    @Inject(method="renderBackground",at=@At("HEAD"))
    private void hyperion$begin(CallbackInfo ci){
        hyperion$wallpaper=false;
        hyperion$baseMenu=true;
    }
    @Inject(method="renderBackground",at=@At("RETURN"))
    private void hyperion$end(CallbackInfo ci){
        hyperion$baseMenu=false;
    }
    @Inject(method="renderPanorama",at=@At("HEAD"),cancellable=true)
    private void hyperion$panorama(GuiGraphics g,float dt,CallbackInfo ci){
        hyperion$wallpaper=MenuBackdrop.menu(g,(Screen)(Object)this);
        if(hyperion$wallpaper)ci.cancel();
    }
    @Inject(method={"renderBlurredBackground","renderMenuBackground(Lnet/minecraft/client/gui/GuiGraphics;)V"},
            at=@At("HEAD"),cancellable=true)
    private void hyperion$keepBackdrop(CallbackInfo ci){
        if(hyperion$baseMenu&&hyperion$wallpaper)ci.cancel();
    //#else
    //$$ @Inject(method="renderDirtBackground",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$wallpaper(GuiGraphics g,CallbackInfo ci){
        //$$ if(MenuBackdrop.menu(g,(Screen)(Object)this))ci.cancel();
    //#endif
    }
}
