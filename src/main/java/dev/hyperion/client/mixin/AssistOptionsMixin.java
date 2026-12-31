package dev.hyperion.client.mixin;

import dev.hyperion.client.GameAssist;
//#if MC>=26_04_00
import net.minecraft.client.Options;
import net.minecraft.client.renderer.state.OptionsRenderState;
import org.spongepowered.asm.mixin.*;
//#elseif MC>=26_01_00
//$$ import net.minecraft.client.renderer.GameRenderer;
//$$ import net.minecraft.client.renderer.state.GameRenderState;
//$$ import org.spongepowered.asm.mixin.*;
//#else
//$$ import net.minecraft.client.renderer.GameRenderer;
//$$ import org.spongepowered.asm.mixin.Mixin;
//#endif
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC>=26_04_00
@Mixin(Options.class)
//#else
//$$ @Mixin(GameRenderer.class)
//#endif
abstract class AssistOptionsMixin {
    //#if MC>=26_04_00
    @Inject(method="extractRenderState",at=@At("TAIL"))
    private void hyperion$assist(OptionsRenderState options,CallbackInfo ci){
        GameAssist.extract(options);
    }
    //#elseif MC>=26_02_00
    //$$ @Shadow public abstract GameRenderState gameRenderState();

    //$$ @Inject(method="extractOptions",at=@At("TAIL"))
    //$$ private void hyperion$assist(CallbackInfo ci){
        //$$ GameAssist.extract(gameRenderState().optionsRenderState);
    //$$ }
    //#elseif MC>=26_01_00
    //$$ @Shadow public abstract GameRenderState getGameRenderState();

    //$$ @Inject(method="extractOptions",at=@At("TAIL"))
    //$$ private void hyperion$assist(CallbackInfo ci){
        //$$ GameAssist.extract(getGameRenderState().optionsRenderState);
    //$$ }
    //#else
    //$$ @Inject(method="bobView",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$walk(CallbackInfo ci){if(GameAssist.enabled("no_view_bob"))ci.cancel();}
    //$$ @Inject(method="bobHurt",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tilt(CallbackInfo ci){if(GameAssist.enabled("no_damage_tilt"))ci.cancel();}
    //#endif
}
