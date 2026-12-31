package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.hyperion.client.GameAssist;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
abstract class AssistLightmapMixin {
    @Shadow private boolean updateLightTexture;
    @Unique private int hyperion$last=-1;
    @Unique private boolean hyperion$steady,hyperion$vision;
    @Inject(method="updateLightTexture",at=@At("HEAD"))
    private void hyperion$refresh(float dt,CallbackInfo ci){
        GameAssist.extract();
        int gamma=GameAssist.gamma();
        boolean steady=GameAssist.enabled("steady_light"),vision=GameAssist.enabled("steady_vision");
        if(gamma!=hyperion$last||steady!=hyperion$steady||vision!=hyperion$vision)updateLightTexture=true;
        hyperion$last=gamma;hyperion$steady=steady;hyperion$vision=vision;
    }
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="FIELD",target="Lnet/minecraft/client/renderer/LightTexture;blockLightRedFlicker:F"))
    private float hyperion$flicker(float amount){return hyperion$steady?0:amount;}
    @ModifyExpressionValue(method="updateLightTexture",
        slice=@Slice(from=@At(value="INVOKE",target="Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")),
        at=@At(value="INVOKE",target="Ljava/lang/Double;floatValue()F"))
    private float hyperion$gamma(float vanilla){return hyperion$last<0?vanilla:Math.min(100,hyperion$last)/100f;}
    @ModifyArg(method="updateLightTexture",at=@At(value="INVOKE",ordinal=0,
        target="Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;"),index=0)
    private Vector3fc hyperion$ambient(Vector3fc color){
        if(hyperion$last<=100)return color;
        float extra=hyperion$last-100,lift=extra/(2000f+extra);
        return new Vector3f(color).mul(1-lift).add(lift,lift,lift);
    }
}
