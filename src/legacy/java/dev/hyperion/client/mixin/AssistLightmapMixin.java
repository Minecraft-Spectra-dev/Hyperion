package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.hyperion.client.GameAssist;
import net.minecraft.client.renderer.LightTexture;
//#if MC>=1_21_06
import org.joml.Vector3f;
import org.joml.Vector3fc;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
abstract class AssistLightmapMixin {
    @Shadow private boolean updateLightTexture;
    //#if MC>=1_21_02
    @Unique private int hyperion$last=-1;
    //#else
    //$$ @Unique private int hyperion$gamma=-1;
    //#endif
    @Unique private boolean hyperion$steady,hyperion$vision;
    //#if MC<1_21_02
    //$$ @Unique private float hyperion$lift;

    //#endif
    @Inject(method="updateLightTexture",at=@At("HEAD"))
    //#if MC>=1_21_02
    private void hyperion$refresh(float dt,CallbackInfo ci){
        GameAssist.extract();
    //#else
    //$$ private void hyperion$refresh(float delta,CallbackInfo ci){
    //#endif
        int gamma=GameAssist.gamma();
        //#if MC>=1_21_02
        boolean steady=GameAssist.enabled("steady_light"),vision=GameAssist.enabled("steady_vision");
        if(gamma!=hyperion$last||steady!=hyperion$steady||vision!=hyperion$vision)updateLightTexture=true;
        hyperion$last=gamma;hyperion$steady=steady;hyperion$vision=vision;
        //#else
        //$$ boolean light=GameAssist.enabled("steady_light"),vision=GameAssist.enabled("steady_vision");
        //$$ if(gamma!=hyperion$gamma||light!=hyperion$steady||vision!=hyperion$vision)updateLightTexture=true;
        //$$ hyperion$gamma=gamma;
        //$$ hyperion$steady=light;
        //$$ hyperion$vision=vision;
        //$$ int extra=Math.max(0,gamma-100);
        //$$ hyperion$lift=extra/(2000f+extra);
        //#endif
    }
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="FIELD",target="Lnet/minecraft/client/renderer/LightTexture;blockLightRedFlicker:F"))
    //#if MC>=1_21_02
    private float hyperion$flicker(float amount){return hyperion$steady?0:amount;}
    //#else
    //$$ private float hyperion$steady(float value){return hyperion$steady?0:value;}
    //#endif
    @ModifyExpressionValue(method="updateLightTexture",
        slice=@Slice(from=@At(value="INVOKE",target="Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")),
        at=@At(value="INVOKE",target="Ljava/lang/Double;floatValue()F"))
    //#if MC>=1_21_06
    private float hyperion$gamma(float vanilla){return hyperion$last<0?vanilla:Math.min(100,hyperion$last)/100f;}
    @ModifyArg(method="updateLightTexture",at=@At(value="INVOKE",ordinal=0,
        target="Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;"),index=0)
    private Vector3fc hyperion$ambient(Vector3fc color){
        if(hyperion$last<=100)return color;
        float extra=hyperion$last-100,lift=extra/(2000f+extra);
        return new Vector3f(color).mul(1-lift).add(lift,lift,lift);
    //#elseif MC>=1_21_02
    //$$ private float hyperion$gamma(float vanilla){return hyperion$last<0?vanilla:Math.min(100,hyperion$last)/100f;}
    //$$ @ModifyExpressionValue(method="updateLightTexture",at=@At(value="INVOKE",
        //$$ target="Lnet/minecraft/world/level/dimension/DimensionType;ambientLight()F"))
    //$$ private float hyperion$ambient(float ambient){
        //$$ float extra=Math.max(0,hyperion$last-100);
        //$$ return ambient+(1-ambient)*extra/(2000f+extra);
    //#else
    //$$ private float hyperion$brightness(float vanilla){
        //$$ return hyperion$gamma<0?vanilla:Math.min(100,hyperion$gamma)/100f;
    //#endif
    }
    //#if MC<1_21_02
    //$$ @ModifyExpressionValue(method="updateLightTexture",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/LightTexture;notGamma(F)F"))
    //$$ private float hyperion$lift(float value){return value+(1-value)*hyperion$lift;}
    //#endif
}
