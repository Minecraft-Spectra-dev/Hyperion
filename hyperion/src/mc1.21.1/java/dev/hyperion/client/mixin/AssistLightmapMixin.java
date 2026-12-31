package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.hyperion.client.GameAssist;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
abstract class AssistLightmapMixin {
    @Shadow private boolean updateLightTexture;
    @Unique private int hyperion$gamma=-1;
    @Unique private boolean hyperion$steady,hyperion$vision;
    @Unique private float hyperion$lift;

    @Inject(method="updateLightTexture",at=@At("HEAD"))
    private void hyperion$refresh(float delta,CallbackInfo ci){
        int gamma=GameAssist.gamma();
        boolean light=GameAssist.enabled("steady_light"),vision=GameAssist.enabled("steady_vision");
        if(gamma!=hyperion$gamma||light!=hyperion$steady||vision!=hyperion$vision)updateLightTexture=true;
        hyperion$gamma=gamma;
        hyperion$steady=light;
        hyperion$vision=vision;
        int extra=Math.max(0,gamma-100);
        hyperion$lift=extra/(2000f+extra);
    }
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="FIELD",target="Lnet/minecraft/client/renderer/LightTexture;blockLightRedFlicker:F"))
    private float hyperion$steady(float value){return hyperion$steady?0:value;}
    @ModifyExpressionValue(method="updateLightTexture",
        slice=@Slice(from=@At(value="INVOKE",target="Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")),
        at=@At(value="INVOKE",target="Ljava/lang/Double;floatValue()F"))
    private float hyperion$brightness(float vanilla){
        return hyperion$gamma<0?vanilla:Math.min(100,hyperion$gamma)/100f;
    }
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/LightTexture;notGamma(F)F"))
    private float hyperion$lift(float value){return value+(1-value)*hyperion$lift;}
}
