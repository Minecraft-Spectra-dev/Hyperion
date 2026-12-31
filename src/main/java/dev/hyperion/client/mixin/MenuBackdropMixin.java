package dev.hyperion.client.mixin;

import dev.hyperion.client.MenuBackdrop;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class MenuBackdropMixin {
    @Unique private boolean hyperion$wallpaper;
    @Unique private boolean hyperion$baseMenu;

    //#if MC>=26_01_00
    @Inject(method="extractBackground",at=@At("HEAD"))
    //#else
    //$$ @Inject(method="renderBackground",at=@At("HEAD"))
    //#endif
    private void hyperion$begin(CallbackInfo ci){
        hyperion$wallpaper=false;
        hyperion$baseMenu=true;
    }
    //#if MC>=26_01_00
    @Inject(method="extractBackground",at=@At("RETURN"))
    //#else
    //$$ @Inject(method="renderBackground",at=@At("RETURN"))
    //#endif
    private void hyperion$end(CallbackInfo ci){
        hyperion$baseMenu=false;
    }
    //#if MC>=26_04_00
    @Inject(method="extractPanorama",at=@At("HEAD"),cancellable=true)
    private void hyperion$panorama(GuiGraphicsExtractor g,CallbackInfo ci){
    //#elseif MC>=26_01_00
    //$$ @Inject(method="extractPanorama",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$panorama(GuiGraphicsExtractor g,float dt,CallbackInfo ci){
    //#else
    //$$ @Inject(method="renderPanorama",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$panorama(GuiGraphics g,float dt,CallbackInfo ci){
    //#endif
        hyperion$wallpaper=MenuBackdrop.menu(g,(Screen)(Object)this);
        if(hyperion$wallpaper)ci.cancel();
    }
    //#if MC>=26_01_00
    @Inject(method={"extractBlurredBackground","extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"},
    //#else
    //$$ @Inject(method={"renderBlurredBackground","renderMenuBackground(Lnet/minecraft/client/gui/GuiGraphics;)V"},
    //#endif
            at=@At("HEAD"),cancellable=true)
    //#if MC>=26_01_00
    private void hyperion$keepBackdrop(GuiGraphicsExtractor g,CallbackInfo ci){
    //#else
    //$$ private void hyperion$keepBackdrop(GuiGraphics g,CallbackInfo ci){
    //#endif
        if(hyperion$baseMenu&&hyperion$wallpaper)ci.cancel();
    }
}
