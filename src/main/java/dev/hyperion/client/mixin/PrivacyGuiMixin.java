package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//#if MC<26_02_00
//$$ import dev.hyperion.client.HudPlaces;
//#endif
import dev.hyperion.client.ShotPrivacy;
//#if MC>=26_02_00
import dev.hyperion.client.HudPlaces;
//#endif
import net.minecraft.client.*;
//#if MC>=26_02_00
import net.minecraft.client.gui.Gui;
//#elseif MC>=26_01_00
//$$ import net.minecraft.client.renderer.GameRenderer;
//#else
//$$ import net.minecraft.client.gui.*;
//#endif
import org.spongepowered.asm.mixin.Mixin;

//#if MC>=26_02_00
/** Wraps the whole method, since mods such as MiniHUD draw at its end. */
@Mixin(Gui.class)
//#elseif MC>=26_01_00
//$$ @Mixin(GameRenderer.class)
//#else
//$$ @Mixin(Gui.class)
//#endif
abstract class PrivacyGuiMixin {
    //#if MC>=26_02_00
    @WrapMethod(method="extractRenderState")
    private void hyperion$mask(DeltaTracker delta,boolean level,boolean loaded,Operation<Void> original){
    //#elseif MC>=26_01_00
    //$$ @WrapMethod(method="extractGui")
    //$$ private void hyperion$mask(DeltaTracker delta,boolean level,boolean loaded,Operation<Void> original){
    //#elseif MC>=1_21_00
    //$$ @WrapMethod(method="render")
    //$$ private void hyperion$mask(GuiGraphics graphics,DeltaTracker delta,Operation<Void> original){
    //#else
    //$$ @WrapMethod(method="render")
    //$$ private void hyperion$mask(GuiGraphics graphics,float delta,Operation<Void> original){
    //#endif
        HudPlaces.frame(Minecraft.getInstance());
        //#if MC>=26_01_00
        ShotPrivacy.gui(Minecraft.getInstance(),()->original.call(delta,level,loaded));
        //#else
        //$$ ShotPrivacy.gui(Minecraft.getInstance(),()->original.call(graphics,delta));
        //#endif
    }
}
