package dev.hyperion.client.mixin;

import dev.hyperion.client.TitleDelay;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.*;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(SoundOptionsScreen.class)
abstract class SoundOptionsMixin extends OptionsSubScreen {
    private SoundOptionsMixin(Screen parent,Options options,Component title){super(parent,options,title);}
    @Inject(method="addOptions",at=@At("TAIL"))
    private void hyperion$delay(CallbackInfo ci){list.addSmall(List.of(TitleDelay.slider()));}
}
