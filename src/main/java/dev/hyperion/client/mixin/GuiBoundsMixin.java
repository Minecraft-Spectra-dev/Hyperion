//#if MC>=1_21_06
package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.hyperion.client.GuiBounds;
import net.minecraft.client.gui.navigation.ScreenRectangle;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import org.joml.Matrix3x2fc;
//#elseif MC>=1_21_11
//$$ import net.minecraft.client.gui.render.state.BlitRenderState;
//$$ import net.minecraft.client.gui.render.state.ColoredRectangleRenderState;
//$$ import org.joml.Matrix3x2fc;
//#else
//$$ import net.minecraft.client.gui.render.state.BlitRenderState;
//$$ import net.minecraft.client.gui.render.state.ColoredRectangleRenderState;
//$$ import org.joml.Matrix3x2f;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlitRenderState.class,ColoredRectangleRenderState.class})
abstract class GuiBoundsMixin {
    @WrapOperation(method="getBounds",require=0,at=@At(value="INVOKE",
    //#if MC>=1_21_11
        target="Lnet/minecraft/client/gui/navigation/ScreenRectangle;transformMaxBounds(Lorg/joml/Matrix3x2fc;)Lnet/minecraft/client/gui/navigation/ScreenRectangle;"))
    private static ScreenRectangle hyperion$bounds(ScreenRectangle area,Matrix3x2fc pose,Operation<ScreenRectangle> original){
    //#else
        //$$ target="Lnet/minecraft/client/gui/navigation/ScreenRectangle;transformMaxBounds(Lorg/joml/Matrix3x2f;)Lnet/minecraft/client/gui/navigation/ScreenRectangle;"))
    //$$ private static ScreenRectangle hyperion$bounds(ScreenRectangle area,Matrix3x2f pose,Operation<ScreenRectangle> original){
    //#endif
        // Call through, not Operation.call: on 1.21.11 that hands back an empty rectangle and the draw is clipped away.
        return GuiBounds.of(area,pose,area.transformMaxBounds(pose));
    }
}
//#endif
