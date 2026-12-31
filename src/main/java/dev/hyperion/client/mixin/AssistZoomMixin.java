package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.hyperion.client.GameAssist;
//#if MC>=26_01_00
import net.minecraft.client.Camera;
//#else
//$$ import net.minecraft.client.renderer.GameRenderer;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

//#if MC>=26_01_00
@Mixin(Camera.class)
//#else
//$$ @Mixin(GameRenderer.class)
//#endif
abstract class AssistZoomMixin {
    @Shadow public abstract boolean isPanoramicMode();

    //#if MC>=26_01_00
    @ModifyReturnValue(method="calculateFov",at=@At("RETURN"))
    private float hyperion$zoom(float degrees){
    //#elseif MC>=1_21_02
    //$$ @ModifyReturnValue(method="getFov",at=@At("RETURN"))
    //$$ private float hyperion$zoom(float degrees){
    //#else
    //$$ @ModifyReturnValue(method="getFov",at=@At("RETURN"))
    //$$ private double hyperion$zoom(double degrees){
    //#endif
        float scale=GameAssist.updateZoom(isPanoramicMode());
        if(scale==1)return degrees;
        // Scale the projected image by four, independent of the configured FOV.
        return (float)Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(degrees)*.5)*scale));
    }
}
