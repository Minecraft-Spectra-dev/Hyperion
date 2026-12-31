package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleDelay;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
//#if MC>=1_21_00
import net.minecraft.client.gui.screens.options.*;
//#else
//$$ import net.minecraft.client.gui.screens.*;
//#endif
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(SoundOptionsScreen.class)
abstract class SoundOptionsMixin extends OptionsSubScreen {
    private SoundOptionsMixin(Screen parent,Options options,Component title){super(parent,options,title);}
    //#if MC>=1_21_00
    @Inject(method="addOptions",at=@At("TAIL"))
    private void hyperion$delay(CallbackInfo ci){list.addSmall(List.of(TitleDelay.slider()));}
    //#elseif MC>=1_20_05
    //$$ @org.spongepowered.asm.mixin.Shadow private net.minecraft.client.gui.components.OptionsList list;
    //$$ @Inject(method="init",at=@At("TAIL"))
    //$$ private void hyperion$delay(CallbackInfo ci){list.addSmall(List.of(TitleDelay.slider()));}
    //#else
    //$$ @org.spongepowered.asm.mixin.Shadow private net.minecraft.client.gui.components.OptionsList list;
    //$$ @Inject(method="init",at=@At("TAIL"))
    //$$ private void hyperion$delay(CallbackInfo ci){list.addBig(TitleDelay.option());}
    //#endif
}
